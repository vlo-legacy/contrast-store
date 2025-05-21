package vn.f19.contrast.controller.cms;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.f19.contrast.dto.req.CategoryReqDto;
import vn.f19.contrast.dto.req.ProductReqDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CategoryService;
import vn.f19.contrast.service.ProductService;

@RestController
@RequestMapping("/v1/cms/products")
@RequiredArgsConstructor
@Tag(name = "Quản trị sản phẩm", description = "API quản trị sản phẩm")
public class CmsProductController {
    private final ProductService productService;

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
}
