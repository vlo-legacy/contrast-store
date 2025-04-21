package vn.f19.contrast.service;

import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.req.ProductSearchReqDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.Category;
import vn.f19.contrast.entity.Store;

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
    ResponseDto getProductsByStore(Store store, int page, int size);
    ResponseDto getProductsByStoreId(Long storeId, int page, int size);
    ResponseDto getProductsByCategoryAndStore(Category category, Store store, int page, int size);
    ResponseDto getProductsByCategoryCodeAndStoreId(String categoryCode, Long storeId, int page, int size);
    ResponseDto getDiscountedProducts(int page, int size);
    ResponseDto getDiscountedProductsByStore(Store store, int page, int size);
    ResponseDto getDiscountedProductsByStoreId(Long storeId, int page, int size);
    ResponseDto getNewArrivals();
    ResponseDto getNewArrivalsByStore(Store store);
    ResponseDto getNewArrivalsByStoreId(Long storeId);
    ResponseDto searchProducts(String keyword, int page, int size);
    ResponseDto searchProductsByStore(String keyword, Store store, int page, int size);
    ResponseDto searchProductsByStoreId(String keyword, Long storeId, int page, int size);
    ResponseDto searchProductsWithCriteria(ProductSearchReqDto searchReqDto);
    ResponseDto getProductsGroupedByCategory(Long storeId, String keyword, Integer productsPerCategory);
    ResponseDto deleteProduct(Long id);
    ResponseDto updateProductAvailability(Long id, boolean isAvailable);
    ResponseDto updateProductDiscount(Long id, boolean isDiscounted, int discountPercentage);
} 