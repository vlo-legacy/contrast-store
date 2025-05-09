package vn.f19.contrast.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.ProductResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CategoryService;
import vn.f19.contrast.service.ProductService;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/v1/products")
@CrossOrigin(origins = "*")
@Tag(name = "Sản phẩm", description = "API quản lý sản phẩm")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Tạo sản phẩm mới", description = "Tạo một sản phẩm mới với thông tin chi tiết")
    public ResponseEntity<ResponseDto> createProduct(@RequestBody @Valid ProductReqDto productReqDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProduct(productReqDto));
    }
    
    @PostMapping(value = "/with-image", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @Operation(summary = "Tạo sản phẩm mới kèm hình ảnh", description = "Tạo một sản phẩm mới với thông tin chi tiết và hình ảnh")
    public ResponseEntity<ResponseDto> createProductWithImage(
            @RequestParam("productData") String productData,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.createProductWithImage(productData, image));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật sản phẩm", description = "Cập nhật thông tin sản phẩm hiện có")
    public ResponseEntity<ResponseDto> updateProduct(
            @PathVariable Long id,
            @RequestBody @Valid ProductReqDto productReqDto) {
        return ResponseEntity.ok(productService.updateProduct(id, productReqDto));
    }
    
    @PutMapping(value = "/{id}/with-image", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    @Operation(summary = "Cập nhật sản phẩm kèm hình ảnh", description = "Cập nhật thông tin sản phẩm hiện có kèm hình ảnh")
    public ResponseEntity<ResponseDto> updateProductWithImage(
            @PathVariable Long id,
            @RequestParam("productData") String productData,
            @RequestParam(value = "image", required = false) MultipartFile image) {
        return ResponseEntity.ok(productService.updateProductWithImage(id, productData, image));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin sản phẩm", description = "Lấy thông tin chi tiết sản phẩm theo ID")
    public ResponseEntity<ResponseDto> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    @Operation(summary = "Lấy danh sách sản phẩm", description = "Lấy danh sách tất cả sản phẩm có phân trang")
    public ResponseEntity<ResponseDto> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getAllProducts(page, size));
    }

    @GetMapping("/category/{categoryCode}")
    @Operation(summary = "Lấy sản phẩm theo danh mục", description = "Lấy danh sách sản phẩm theo mã danh mục có phân trang")
    public ResponseEntity<ResponseDto> getProductsByCategory(
            @PathVariable String categoryCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getProductsByCategoryCode(categoryCode, page, size));
    }
    
    @GetMapping("/store/{storeId}")
    @Operation(summary = "Lấy sản phẩm theo cửa hàng", description = "Lấy danh sách sản phẩm theo mã cửa hàng có phân trang")
    public ResponseEntity<ResponseDto> getProductsByStore(
            @PathVariable Long storeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getProductsByStoreId(storeId, page, size));
    }
    
    @GetMapping("/store/{storeId}/category/{categoryCode}")
    @Operation(summary = "Lấy sản phẩm theo cửa hàng và danh mục", description = "Lấy danh sách sản phẩm theo mã cửa hàng và mã danh mục có phân trang")
    public ResponseEntity<ResponseDto> getProductsByStoreAndCategory(
            @PathVariable Long storeId,
            @PathVariable String categoryCode,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getProductsByCategoryCodeAndStoreId(categoryCode, storeId, page, size));
    }

    @GetMapping("/discounted")
    @Operation(summary = "Lấy sản phẩm đang giảm giá", description = "Lấy danh sách sản phẩm đang có khuyến mãi giảm giá có phân trang")
    public ResponseEntity<ResponseDto> getDiscountedProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getDiscountedProducts(page, size));
    }
    
    @GetMapping("/store/{storeId}/discounted")
    @Operation(summary = "Lấy sản phẩm đang giảm giá theo cửa hàng", description = "Lấy danh sách sản phẩm đang có khuyến mãi giảm giá theo mã cửa hàng có phân trang")
    public ResponseEntity<ResponseDto> getDiscountedProductsByStore(
            @PathVariable Long storeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.getDiscountedProductsByStoreId(storeId, page, size));
    }

    @GetMapping("/new-arrivals")
    @Operation(summary = "Lấy sản phẩm mới", description = "Lấy danh sách sản phẩm mới nhất")
    public ResponseEntity<ResponseDto> getNewArrivals() {
        return ResponseEntity.ok(productService.getNewArrivals());
    }
    
    @GetMapping("/store/{storeId}/new-arrivals")
    @Operation(summary = "Lấy sản phẩm mới theo cửa hàng", description = "Lấy danh sách sản phẩm mới nhất theo mã cửa hàng")
    public ResponseEntity<ResponseDto> getNewArrivalsByStore(@PathVariable Long storeId) {
        return ResponseEntity.ok(productService.getNewArrivalsByStoreId(storeId));
    }

    @GetMapping("/search")
    @Operation(summary = "Tìm kiếm sản phẩm", description = "Tìm kiếm sản phẩm theo từ khóa")
    public ResponseEntity<ResponseDto> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.searchProducts(keyword, page, size));
    }
    
    @GetMapping("/store/{storeId}/search")
    @Operation(summary = "Tìm kiếm sản phẩm theo cửa hàng", description = "Tìm kiếm sản phẩm theo từ khóa trong một cửa hàng cụ thể")
    public ResponseEntity<ResponseDto> searchProductsByStore(
            @PathVariable Long storeId,
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productService.searchProductsByStoreId(keyword, storeId, page, size));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa sản phẩm", description = "Xóa sản phẩm theo ID")
    public ResponseEntity<ResponseDto> deleteProduct(@PathVariable Long id) {
        return ResponseEntity.ok(productService.deleteProduct(id));
    }

    @PatchMapping("/{id}/availability")
    @Operation(summary = "Cập nhật trạng thái sản phẩm", description = "Cập nhật trạng thái có sẵn của sản phẩm")
    public ResponseEntity<ResponseDto> updateProductAvailability(
            @PathVariable Long id,
            @RequestParam boolean isAvailable) {
        return ResponseEntity.ok(productService.updateProductAvailability(id, isAvailable));
    }

    @PatchMapping("/{id}/discount")
    @Operation(summary = "Cập nhật giảm giá sản phẩm", description = "Cập nhật trạng thái giảm giá và phần trăm giảm giá của sản phẩm")
    public ResponseEntity<ResponseDto> updateProductDiscount(
            @PathVariable Long id,
            @RequestParam boolean isDiscounted,
            @RequestParam(required = false, defaultValue = "0") int discountPercentage) {
        return ResponseEntity.ok(productService.updateProductDiscount(id, isDiscounted, discountPercentage));
    }
    
    @PostMapping("/search")
    @Operation(summary = "Tìm kiếm sản phẩm nâng cao", 
            description = "Tìm kiếm sản phẩm theo nhiều tiêu chí: danh mục (hỗ trợ nhiều danh mục), cửa hàng, từ khóa. Hỗ trợ nhóm theo danh mục với số lượng sản phẩm giới hạn cho mỗi danh mục.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tìm kiếm sản phẩm thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy cửa hàng hoặc danh mục"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> searchProductsWithCriteria(
            @Parameter(description = "Thông tin tìm kiếm sản phẩm", required = true)
            @RequestBody vn.f19.contrast.dto.req.ProductSearchReqDto searchReqDto) {
        return ResponseEntity.ok(productService.searchProductsWithCriteria(searchReqDto));
    }
} 