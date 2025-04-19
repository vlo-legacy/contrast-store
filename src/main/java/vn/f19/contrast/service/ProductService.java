package vn.f19.contrast.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;

import java.util.List;

public interface ProductService {
    ResponseDto createProduct(ProductReqDto productReqDto);
    ResponseDto updateProduct(Long id, ProductReqDto productReqDto);
    
    // Methods for handling multipart requests
    ResponseDto createProductWithImage(String productData, MultipartFile image);
    ResponseDto updateProductWithImage(Long id, String productData, MultipartFile image);
    
    ResponseDto getProductById(Long id);
    ResponseDto getAllProducts(int page, int size);
    ResponseDto getProductsByCategory(Category category, int page, int size);
    ResponseDto getProductsByCategoryCode(String categoryCode, int page, int size);
    ResponseDto getDiscountedProducts(int page, int size);
    ResponseDto getNewArrivals();
    ResponseDto searchProducts(String keyword, int page, int size);
    ResponseDto deleteProduct(Long id);
    ResponseDto updateProductAvailability(Long id, boolean isAvailable);
    ResponseDto updateProductDiscount(Long id, boolean isDiscounted, int discountPercentage);
} 