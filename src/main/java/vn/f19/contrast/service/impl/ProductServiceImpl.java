package vn.f19.contrast.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.exception.BadRequestException;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.ProductMapper;
import vn.f19.contrast.repository.ProductRepository;
import vn.f19.contrast.service.AuditService;
import vn.f19.contrast.service.CategoryService;
import vn.f19.contrast.service.ProductService;
import vn.f19.contrast.util.MinioUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final AuditService auditService;
    private final ProductMapper productMapper;
    private final MinioUtils minioUtils;
    
    @Value("${minio.bucketName}")
    private String bucketName;

    @Override
    @Transactional
    public ResponseDto createProduct(ProductReqDto productReqDto) {
        // Find category by code
        Category category = categoryService.findCategoryByCode(productReqDto.getCategory());

        // Create product entity using mapper
        Product product = productMapper.createEntityFromDto(productReqDto, category);
        
        // Set audit information
        auditService.setCreationAudit(product);
        
        Product savedProduct = productRepository.save(product);
        return new ResponseDto(productMapper.toDto(savedProduct));
    }
    
    @Override
    @Transactional
    public ResponseDto createProductWithImage(String productData, MultipartFile image) {
        try {
            // Parse JSON data into ProductReqDto
            ProductReqDto productReqDto = parseProductData(productData);
            
            // Handle image upload if present
            if (image != null && !image.isEmpty()) {
                String imageUrl = uploadProductImage(image);
                productReqDto.setImageUrl(imageUrl);
            }
            
            // Create the product using the existing method
            return createProduct(productReqDto);
        } catch (Exception e) {
            log.error("Error creating product with image: ", e);
            throw new BadRequestException("Không thể tạo sản phẩm: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseDto updateProduct(Long id, ProductReqDto productReqDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        // Find category by code
        Category category = categoryService.findCategoryByCode(productReqDto.getCategory());
        
        // Update product fields using mapper
        productMapper.updateEntityFromDto(productReqDto, product, category);
        
        // Set audit information
        auditService.setUpdateAudit(product);
        
        Product updatedProduct = productRepository.save(product);
        return new ResponseDto(productMapper.toDto(updatedProduct));
    }
    
    @Override
    @Transactional
    public ResponseDto updateProductWithImage(Long id, String productData, MultipartFile image) {
        try {
            // Get current product to check for existing image
            ProductResDto currentProduct = getProductByIdInternal(id);
            
            // Parse JSON data into ProductReqDto
            ProductReqDto productReqDto = parseProductData(productData);
            
            // Handle image upload if present
            String imageUrl = currentProduct.getImageUrl();
            if (image != null && !image.isEmpty()) {
                // Delete old image if exists
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    try {
                        minioUtils.removeFile(bucketName, imageUrl);
                    } catch (Exception e) {
                        log.error("Error deleting old image: {}", e.getMessage());
                    }
                }
                
                // Upload new image
                imageUrl = uploadProductImage(image);
            }
            
            // Set the image URL in the DTO
            productReqDto.setImageUrl(imageUrl);
            
            // Update the product using the existing method
            return updateProduct(id, productReqDto);
        } catch (Exception e) {
            log.error("Error updating product with image: ", e);
            throw new BadRequestException("Không thể cập nhật sản phẩm: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductById(Long id) {
        return new ResponseDto(getProductByIdInternal(id));
    }
    
    private ProductResDto getProductByIdInternal(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return productMapper.toDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getAllProducts(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findAll(pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsByCategory(Category category, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByCategory(category, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsByCategoryCode(String categoryCode, int page, int size) {
        Category category = categoryService.findCategoryByCode(categoryCode);
        return getProductsByCategory(category, page, size);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getDiscountedProducts(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByIsDiscounted(true, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getNewArrivals() {
        List<Product> products = productRepository.findTop10ByOrderByCreatedDateDesc();
        List<ProductResDto> productResDtos = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
                
        return new ResponseDto(new GridResDto(productResDtos.size(), productResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto searchProducts(String keyword, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByNameContainingIgnoreCase(keyword, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }

    @Override
    @Transactional
    public ResponseDto deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
                
        // Delete product image if exists
        String imageUrl = product.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                minioUtils.removeFile(bucketName, imageUrl);
            } catch (Exception e) {
                log.error("Error deleting product image: {}", e.getMessage());
            }
        }
        
        productRepository.deleteById(id);
        return new ResponseDto("Xóa sản phẩm thành công");
    }

    @Override
    @Transactional
    public ResponseDto updateProductAvailability(Long id, boolean isAvailable) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setIsAvailable(isAvailable);
        
        // Set audit information
        auditService.setUpdateAudit(product);
        
        productRepository.save(product);
        return new ResponseDto("Cập nhật trạng thái sản phẩm thành công");
    }

    @Override
    @Transactional
    public ResponseDto updateProductDiscount(Long id, boolean isDiscounted, int discountPercentage) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        product.setIsDiscounted(isDiscounted);
        product.setDiscountPercentage(discountPercentage);
        
        // Calculate discounted price if applicable
        if (isDiscounted && discountPercentage > 0) {
            productMapper.calculateDiscountedPrice(product);
        } else {
            product.setDiscountedPrice(null);
        }
        
        // Set audit information
        auditService.setUpdateAudit(product);
        
        productRepository.save(product);
        return new ResponseDto("Cập nhật giảm giá sản phẩm thành công");
    }
    
    // Helper methods
    
    /**
     * Parse JSON string into ProductReqDto
     */
    private ProductReqDto parseProductData(String productData) {
        JSONObject jsonObject = new JSONObject(productData);
        ProductReqDto productReqDto = new ProductReqDto();
        
        productReqDto.setName(jsonObject.getString("name"));
        productReqDto.setDescription(jsonObject.optString("description", null));
        productReqDto.setPrice(jsonObject.getBigDecimal("price"));
        productReqDto.setCategory(jsonObject.getString("category"));
        
        if (jsonObject.has("isDiscounted")) {
            productReqDto.setIsDiscounted(jsonObject.getBoolean("isDiscounted"));
        }
        
        if (jsonObject.has("discountPercentage")) {
            productReqDto.setDiscountPercentage(jsonObject.getInt("discountPercentage"));
        }
        
        if (jsonObject.has("isAvailable")) {
            productReqDto.setIsAvailable(jsonObject.getBoolean("isAvailable"));
        }
        
        if (jsonObject.has("quantity")) {
            productReqDto.setQuantity(jsonObject.getInt("quantity"));
        }
        
        return productReqDto;
    }
    
    /**
     * Upload product image to MinIO and return the image path
     */
    private String uploadProductImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return null;
        }
        
        String filename = UUID.randomUUID().toString() + "_" + image.getOriginalFilename();
        String imagePath = "products/" + filename;
        
        minioUtils.uploadFile(bucketName, image, imagePath, image.getContentType());
        return imagePath;
    }
} 