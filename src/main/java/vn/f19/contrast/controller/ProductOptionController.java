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
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.dto.filter.ProductOptionsFilter;
import vn.f19.contrast.dto.req.ProductOptionReqDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.ProductOptionService;

import java.util.List;

@RestController
@RequestMapping("/v1/product-options")
@RequiredArgsConstructor
@Tag(name = "Tùy chọn sản phẩm", description = "API quản lý các tùy chọn của sản phẩm (kích thước, đường, đá, topping)")
public class ProductOptionController {

    private final ProductOptionService productOptionService;

    @PostMapping
    @Operation(summary = "Tạo tùy chọn mới", description = "Tạo một tùy chọn mới cho sản phẩm")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo tùy chọn thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> createProductOption(
            @Parameter(description = "Thông tin tùy chọn cần tạo", required = true)
            @Valid @RequestBody ProductOptionReqDto productOptionReqDto) {
        return ResponseEntity.ok(productOptionService.createProductOption(productOptionReqDto));
    }

    @GetMapping
    @Operation(summary = "Danh sách tùy chọn", description = "Danh sách tùy chọn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> productOptionList(@ModelAttribute ProductOptionsFilter productOptionsFilter, Pageable pageable) {
        return ResponseEntity.ok(productOptionService.getProductOptions(productOptionsFilter, pageable));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật tùy chọn", description = "Cập nhật thông tin tùy chọn hiện có theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật tùy chọn thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy tùy chọn hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updateProductOption(
            @Parameter(description = "ID của tùy chọn cần cập nhật", required = true)
            @PathVariable Long id,
            @Parameter(description = "Thông tin mới của tùy chọn", required = true)
            @Valid @RequestBody ProductOptionReqDto productOptionReqDto) {
        return ResponseEntity.ok(productOptionService.updateProductOption(id, productOptionReqDto));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin tùy chọn", description = "Lấy thông tin chi tiết tùy chọn theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin tùy chọn thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy tùy chọn"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getProductOptionById(
            @Parameter(description = "ID của tùy chọn cần lấy thông tin", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(productOptionService.getProductOptionById(id));
    }

    @GetMapping("/product/{productId}")
    @Operation(summary = "Lấy tùy chọn theo sản phẩm", description = "Lấy danh sách tất cả tùy chọn của một sản phẩm")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách tùy chọn thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getProductOptionsByProductId(
            @Parameter(description = "ID của sản phẩm cần lấy tùy chọn", required = true)
            @PathVariable Long productId) {
        return ResponseEntity.ok(productOptionService.getProductOptionsByProductId(productId));
    }

    @GetMapping("/product/{productId}/type/{optionType}")
    @Operation(summary = "Lấy tùy chọn theo loại", description = "Lấy danh sách tùy chọn của một sản phẩm theo loại tùy chọn")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách tùy chọn thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getProductOptionsByProductIdAndType(
            @Parameter(description = "ID của sản phẩm", required = true)
            @PathVariable Long productId,
            @Parameter(description = "Loại tùy chọn (SIZE, SUGAR_LEVEL, ICE_LEVEL, TOPPING)", required = true)
            @PathVariable String optionType) {
        return ResponseEntity.ok(productOptionService.getProductOptionsByProductIdAndType(productId, optionType));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa tùy chọn", description = "Xóa tùy chọn sản phẩm theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa tùy chọn thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy tùy chọn"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<Void> deleteProductOption(
            @Parameter(description = "ID của tùy chọn cần xóa", required = true)
            @PathVariable Long id) {
        productOptionService.deleteProductOption(id);
        return ResponseEntity.noContent().build();
    }
} 