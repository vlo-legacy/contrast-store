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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.dto.req.CartItemReqDto;
import vn.f19.contrast.dto.res.CartResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CartService;

@RestController
@RequestMapping("/v1/carts")
@RequiredArgsConstructor
@Tag(name = "Giỏ hàng", description = "API quản lý giỏ hàng của khách hàng")
public class CartController {

    private final CartService cartService;

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Lấy giỏ hàng của thành viên", description = "Lấy thông tin giỏ hàng của một thành viên")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getCartByMemberId(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId) {
        return ResponseEntity.ok(new ResponseDto(cartService.getCartByMemberId(memberId)));
    }

    @PostMapping("/member/{memberId}/items")
    @Operation(summary = "Thêm sản phẩm vào giỏ hàng", description = "Thêm một sản phẩm mới vào giỏ hàng của thành viên")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Thêm sản phẩm vào giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> addItemToCart(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId,
            @Parameter(description = "Thông tin sản phẩm cần thêm vào giỏ hàng", required = true)
            @Valid @RequestBody CartItemReqDto cartItemReqDto) {
        return ResponseEntity.ok(new ResponseDto(cartService.addItemToCart(memberId, cartItemReqDto)));
    }

    @PutMapping("/member/{memberId}/items/{itemId}")
    @Operation(summary = "Cập nhật sản phẩm trong giỏ hàng", description = "Cập nhật thông tin một sản phẩm trong giỏ hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật sản phẩm trong giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên, giỏ hàng hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updateCartItem(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId,
            @Parameter(description = "ID của sản phẩm trong giỏ hàng cần cập nhật", required = true)
            @PathVariable Long itemId,
            @Parameter(description = "Thông tin mới của sản phẩm trong giỏ hàng", required = true)
            @Valid @RequestBody CartItemReqDto cartItemReqDto) {
        return ResponseEntity.ok(new ResponseDto(cartService.updateCartItem(memberId, itemId, cartItemReqDto)));
    }

    @DeleteMapping("/member/{memberId}/items/{itemId}")
    @Operation(summary = "Xóa sản phẩm khỏi giỏ hàng", description = "Xóa một sản phẩm khỏi giỏ hàng của thành viên")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Xóa sản phẩm khỏi giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên, giỏ hàng hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> removeItemFromCart(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId,
            @Parameter(description = "ID của sản phẩm trong giỏ hàng cần xóa", required = true)
            @PathVariable Long itemId) {
        return ResponseEntity.ok(new ResponseDto(cartService.removeItemFromCart(memberId, itemId)));
    }

    @DeleteMapping("/member/{memberId}/clear")
    @Operation(summary = "Xóa tất cả sản phẩm trong giỏ hàng", description = "Xóa tất cả sản phẩm trong giỏ hàng của thành viên")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa tất cả sản phẩm trong giỏ hàng thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc giỏ hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<Void> clearCart(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId) {
        cartService.clearCart(memberId);
        return ResponseEntity.noContent().build();
    }
} 