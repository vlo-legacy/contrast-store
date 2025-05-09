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
import vn.f19.contrast.dto.req.ProductSearchReqDto;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.entity.Product;
import vn.f19.contrast.entity.Store;
import vn.f19.contrast.exception.BadRequestException;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.ProductMapper;
import vn.f19.contrast.repository.ProductRepository;
import vn.f19.contrast.repository.StoreRepository;
import vn.f19.contrast.service.AuditService;
import vn.f19.contrast.service.CategoryService;
import vn.f19.contrast.service.ProductService;
import vn.f19.contrast.util.MinioUtils;
import vn.f19.contrast.dto.res.CategoryProductsResDto;
import vn.f19.contrast.repository.CategoryRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryService categoryService;
    private final StoreRepository storeRepository;
    private final AuditService auditService;
    private final ProductMapper productMapper;
    private final MinioUtils minioUtils;
    private final CategoryRepository categoryRepository;
    
    @Value("${minio.bucketName}")
    private String bucketName;

    @Override
    @Transactional
    public ResponseDto createProduct(ProductReqDto productReqDto) {
        // Find category by code
        Category category = categoryService.findCategoryByCode(productReqDto.getCategory());
        
        // Find store by ID
        Store store = null;
        if (productReqDto.getStoreId() != null) {
            store = storeRepository.findById(productReqDto.getStoreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + productReqDto.getStoreId()));
        }

        // Create product entity using mapper
        Product product = productMapper.createEntityFromDto(productReqDto, category, store);
        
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
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + id));
        
        // Find category by code
        Category category = categoryService.findCategoryByCode(productReqDto.getCategory());
        
        // Find store by ID
        Store store = null;
        if (productReqDto.getStoreId() != null) {
            store = storeRepository.findById(productReqDto.getStoreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + productReqDto.getStoreId()));
        } else if (product.getStore() != null) {
            store = product.getStore();
        }
        
        // Update product fields using mapper
        productMapper.updateEntityFromDto(productReqDto, product, category, store);
        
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
                        log.error("Lỗi khi xóa ảnh cũ: {}", e.getMessage());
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
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + id));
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
    public ResponseDto getProductsByStore(Store store, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByStore(store, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsByStoreId(Long storeId, int page, int size) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
        return getProductsByStore(store, page, size);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsByCategoryAndStore(Category category, Store store, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByCategoryAndStore(category, store, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsByCategoryCodeAndStoreId(String categoryCode, Long storeId, int page, int size) {
        Category category = categoryService.findCategoryByCode(categoryCode);
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
        return getProductsByCategoryAndStore(category, store, page, size);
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
    public ResponseDto getDiscountedProductsByStore(Store store, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByIsDiscountedAndStore(true, store, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getDiscountedProductsByStoreId(Long storeId, int page, int size) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
        return getDiscountedProductsByStore(store, page, size);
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
    public ResponseDto getNewArrivalsByStore(Store store) {
        List<Product> products = productRepository.findTop10ByStoreOrderByCreatedDateDesc(store);
        
        List<ProductResDto> productResDtos = products.stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
                
        return new ResponseDto(new GridResDto(productResDtos.size(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getNewArrivalsByStoreId(Long storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
        return getNewArrivalsByStore(store);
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
    @Transactional(readOnly = true)
    public ResponseDto searchProductsByStore(String keyword, Store store, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Product> productPage = productRepository.findByNameContainingIgnoreCaseAndStore(keyword, store, pageRequest);
        
        List<ProductResDto> productResDtos = productPage.getContent().stream()
                .map(productMapper::toDto)
                .collect(Collectors.toList());
        
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto searchProductsByStoreId(String keyword, Long storeId, int page, int size) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
        return searchProductsByStore(keyword, store, page, size);
    }

    @Override
    @Transactional
    public ResponseDto deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + id));
                
        try {
            // Try to delete the product image if exists
            if (product.getImageUrl() != null && !product.getImageUrl().isEmpty()) {
            try {
                    minioUtils.removeFile(bucketName, product.getImageUrl());
            } catch (Exception e) {
                log.error("Lỗi khi xóa hình ảnh sản phẩm: {}", e.getMessage());
            }
        }
        
            productRepository.delete(product);
        return new ResponseDto("Xóa sản phẩm thành công");
        } catch (Exception e) {
            throw new BadRequestException("Không thể xóa sản phẩm: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ResponseDto updateProductAvailability(Long id, boolean isAvailable) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + id));
        
        product.setIsAvailable(isAvailable);
        
        // Set audit information
        auditService.setUpdateAudit(product);
        
        Product updatedProduct = productRepository.save(product);
        return new ResponseDto(productMapper.toDto(updatedProduct));
    }

    @Override
    @Transactional
    public ResponseDto updateProductDiscount(Long id, boolean isDiscounted, int discountPercentage) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        
        // Validate discount percentage
        if (isDiscounted && (discountPercentage <= 0 || discountPercentage > 100)) {
            throw new BadRequestException("Phần trăm giảm giá phải nằm trong khoảng từ 1 đến 100");
        }
        
        product.setIsDiscounted(isDiscounted);
        
        if (isDiscounted) {
        product.setDiscountPercentage(discountPercentage);
        
            // Calculate discounted price
            BigDecimal discountAmount = product.getPrice()
                    .multiply(BigDecimal.valueOf(discountPercentage))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            product.setDiscountedPrice(product.getPrice().subtract(discountAmount));
        } else {
            product.setDiscountPercentage(0);
            product.setDiscountedPrice(null);
        }
        
        // Set audit information
        auditService.setUpdateAudit(product);
        
        Product updatedProduct = productRepository.save(product);
        return new ResponseDto(productMapper.toDto(updatedProduct));
    }
    
    private ProductReqDto parseProductData(String productData) {
        try {
        JSONObject jsonObject = new JSONObject(productData);
            
        ProductReqDto productReqDto = new ProductReqDto();
            if (jsonObject.has("name")) productReqDto.setName(jsonObject.getString("name"));
            if (jsonObject.has("description")) productReqDto.setDescription(jsonObject.getString("description"));
            if (jsonObject.has("price")) productReqDto.setPrice(new BigDecimal(jsonObject.getString("price")));
            if (jsonObject.has("category")) productReqDto.setCategory(jsonObject.getString("category"));
            if (jsonObject.has("storeId")) productReqDto.setStoreId(jsonObject.getLong("storeId"));
            if (jsonObject.has("isDiscounted")) productReqDto.setIsDiscounted(jsonObject.getBoolean("isDiscounted"));
            if (jsonObject.has("discountPercentage")) productReqDto.setDiscountPercentage(jsonObject.getInt("discountPercentage"));
            if (jsonObject.has("isAvailable")) productReqDto.setIsAvailable(jsonObject.getBoolean("isAvailable"));
            if (jsonObject.has("quantity")) productReqDto.setQuantity(jsonObject.getInt("quantity"));
            if (jsonObject.has("imageUrl")) productReqDto.setImageUrl(jsonObject.getString("imageUrl"));
        
        return productReqDto;
        } catch (Exception e) {
            log.error("Error parsing product data: ", e);
            throw new BadRequestException("Dữ liệu không hợp lệ: " + e.getMessage());
        }
    }
    
    private String uploadProductImage(MultipartFile image) {
        try {
            // Generate unique filename
            String originalFilename = image.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = "products/" + UUID.randomUUID().toString() + extension;
        
            // Upload file to Minio
            minioUtils.uploadFile(bucketName, image, filename, image.getContentType());
            
            return filename;
        } catch (Exception e) {
            log.error("Error uploading product image: ", e);
            throw new BadRequestException("Không thể tải lên hình ảnh: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto searchProductsWithCriteria(ProductSearchReqDto searchReqDto) {
        // If grouping by category is requested
        if (Boolean.TRUE.equals(searchReqDto.getGroupByCategory())) {
            return getProductsGroupedByCategories(
                searchReqDto.getCategoryCodes(),
                searchReqDto.getStoreId(), 
                searchReqDto.getKeyword(), 
                searchReqDto.getProductsPerCategory());
        }
        
        // Default pagination if not provided
        int page = searchReqDto.getPage() != null ? searchReqDto.getPage() : 0;
        int size = searchReqDto.getSize() != null ? searchReqDto.getSize() : 10;
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Product> productPage;
        List<Product> productList = new ArrayList<>();
        
        boolean hasMultipleCategories = searchReqDto.getCategoryCodes() != null && !searchReqDto.getCategoryCodes().isEmpty() && searchReqDto.getCategoryCodes().size() > 1;
        
        // Case for multiple categories
        if (hasMultipleCategories) {
            // For multiple categories, we need to combine results
            List<Category> categories = new ArrayList<>();
            for (String code : searchReqDto.getCategoryCodes()) {
                try {
                    Category category = categoryService.findCategoryByCode(code);
                    categories.add(category);
                } catch (ResourceNotFoundException e) {
                    log.warn("Không tìm thấy danh mục với mã: {}", code);
                    // Continue with the next category if one is not found
                }
            }
            
            if (categories.isEmpty()) {
                throw new ResourceNotFoundException("Không tìm thấy danh mục nào hợp lệ");
            }
            
            if (searchReqDto.getStoreId() != null && searchReqDto.getKeyword() != null) {
                Store store = storeRepository.findById(searchReqDto.getStoreId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + searchReqDto.getStoreId()));
                
                for (Category category : categories) {
                    Page<Product> tempPage = productRepository.findByCategoryAndStoreAndNameContainingIgnoreCase(
                            category, store, searchReqDto.getKeyword(), PageRequest.of(0, Integer.MAX_VALUE));
                    productList.addAll(tempPage.getContent());
                }
            } else if (searchReqDto.getStoreId() != null) {
                Store store = storeRepository.findById(searchReqDto.getStoreId())
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + searchReqDto.getStoreId()));
                
                for (Category category : categories) {
                    Page<Product> tempPage = productRepository.findByCategoryAndStore(
                            category, store, PageRequest.of(0, Integer.MAX_VALUE));
                    productList.addAll(tempPage.getContent());
                }
            } else if (searchReqDto.getKeyword() != null) {
                for (Category category : categories) {
                    Page<Product> tempPage = productRepository.findByCategoryAndNameContainingIgnoreCase(
                            category, searchReqDto.getKeyword(), PageRequest.of(0, Integer.MAX_VALUE));
                    productList.addAll(tempPage.getContent());
                }
            } else {
                for (Category category : categories) {
                    Page<Product> tempPage = productRepository.findByCategory(
                            category, PageRequest.of(0, Integer.MAX_VALUE));
                    productList.addAll(tempPage.getContent());
                }
            }
            
            // Manual pagination for combined results
            int totalSize = productList.size();
            int fromIndex = page * size;
            int toIndex = Math.min(fromIndex + size, totalSize);
            
            List<Product> pagedProducts = fromIndex < totalSize 
                    ? productList.subList(fromIndex, toIndex) 
                    : new ArrayList<>();
            
            List<ProductResDto> productResDtos = productMapper.toDtoList(pagedProducts);
            return new ResponseDto(new GridResDto(totalSize, productResDtos));
        }
        
        // Single category or other cases
        // Check if a single category is provided
        String singleCategoryCode = searchReqDto.getCategoryCodes() != null && !searchReqDto.getCategoryCodes().isEmpty() 
                ? searchReqDto.getCategoryCodes().get(0) 
                : null;
        
        // Case 1: Single category, store, and keyword provided
        if (singleCategoryCode != null && searchReqDto.getStoreId() != null && searchReqDto.getKeyword() != null) {
            Category category = categoryService.findCategoryByCode(singleCategoryCode);
            Store store = storeRepository.findById(searchReqDto.getStoreId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + searchReqDto.getStoreId()));
            
            productPage = productRepository.findByCategoryAndStoreAndNameContainingIgnoreCase(
                    category, store, searchReqDto.getKeyword(), pageRequest);
        }
        // Case 2: Single category and store provided
        else if (singleCategoryCode != null && searchReqDto.getStoreId() != null) {
            return getProductsByCategoryCodeAndStoreId(singleCategoryCode, searchReqDto.getStoreId(), page, size);
        }
        // Case 3: Single category and keyword provided
        else if (singleCategoryCode != null && searchReqDto.getKeyword() != null) {
            Category category = categoryService.findCategoryByCode(singleCategoryCode);
            productPage = productRepository.findByCategoryAndNameContainingIgnoreCase(
                    category, searchReqDto.getKeyword(), pageRequest);
        }
        // Case 4: Store and keyword provided
        else if (searchReqDto.getStoreId() != null && searchReqDto.getKeyword() != null) {
            return searchProductsByStoreId(searchReqDto.getKeyword(), searchReqDto.getStoreId(), page, size);
        }
        // Case 5: Only single category provided
        else if (singleCategoryCode != null) {
            return getProductsByCategoryCode(singleCategoryCode, page, size);
        }
        // Case 6: Only store provided
        else if (searchReqDto.getStoreId() != null) {
            return getProductsByStoreId(searchReqDto.getStoreId(), page, size);
        }
        // Case 7: Only keyword provided
        else if (searchReqDto.getKeyword() != null) {
            return searchProducts(searchReqDto.getKeyword(), page, size);
        }
        // Case 8: No criteria provided, return all products
        else {
            return getAllProducts(page, size);
        }
        
        List<ProductResDto> productResDtos = productMapper.toDtoList(productPage.getContent());
        return new ResponseDto(new GridResDto(productPage.getTotalElements(), productResDtos));
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getProductsGroupedByCategory(Long storeId, String keyword, Integer productsPerCategory) {
        return getProductsGroupedByCategories(null, storeId, keyword, productsPerCategory);
    }
    
    @Transactional(readOnly = true)
    public ResponseDto getProductsGroupedByCategories(List<String> categoryCodes, Long storeId, String keyword, Integer productsPerCategory) {
        // Default limit if not provided
        int limit = productsPerCategory != null ? productsPerCategory : 5;
        
        // Get categories based on input
        List<Category> categories;
        if (categoryCodes != null && !categoryCodes.isEmpty()) {
            categories = new ArrayList<>();
            for (String code : categoryCodes) {
                try {
                    Category category = categoryService.findCategoryByCode(code);
                    categories.add(category);
                } catch (ResourceNotFoundException e) {
                    log.warn("Không tìm thấy danh mục với mã: {}", code);
                    // Continue with the next category if one is not found
                }
            }
            
            if (categories.isEmpty()) {
                throw new ResourceNotFoundException("Không tìm thấy danh mục nào hợp lệ");
            }
        } else {
            // Get all active categories if no specific codes provided
            categories = categoryRepository.findAllByIsActiveTrue();
        }
        
        List<CategoryProductsResDto> result = new ArrayList<>();
        
        for (Category category : categories) {
            PageRequest pageRequest = PageRequest.of(0, limit, Sort.by("createdDate").descending());
            Page<Product> productPage;
            
            // Filter products based on parameters
            if (storeId != null && keyword != null) {
                Store store = storeRepository.findById(storeId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
                productPage = productRepository.findByCategoryAndStoreAndNameContainingIgnoreCase(
                        category, store, keyword, pageRequest);
            } else if (storeId != null) {
                Store store = storeRepository.findById(storeId)
                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
                productPage = productRepository.findByCategoryAndStore(category, store, pageRequest);
            } else if (keyword != null) {
                productPage = productRepository.findByCategoryAndNameContainingIgnoreCase(
                        category, keyword, pageRequest);
            } else {
                productPage = productRepository.findByCategory(category, pageRequest);
            }
            
            // Only include categories with products
            if (productPage.getTotalElements() > 0) {
                List<ProductResDto> productResDtos = productMapper.toDtoList(productPage.getContent());
                
                CategoryProductsResDto categoryProducts = new CategoryProductsResDto();
                categoryProducts.setCategoryCode(category.getCode());
                categoryProducts.setCategoryName(category.getName());
                categoryProducts.setProducts(productResDtos);
                categoryProducts.setTotalProducts(productPage.getTotalElements());
                
                result.add(categoryProducts);
            }
        }
        
        return new ResponseDto(result);
    }
} 