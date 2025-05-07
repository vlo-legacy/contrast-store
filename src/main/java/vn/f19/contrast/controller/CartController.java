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
import vn.f19.contrast.dto.req.CartCheckoutReqDto;
import vn.f19.contrast.dto.req.ProductOptionCartReqDto;
import vn.f19.contrast.dto.res.CartResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.CartService;

@RestController
@RequestMapping("/v1/carts")
@RequiredArgsConstructor
@Tag(name = "Giỏ hàng", description = "API quản lý giỏ hàng của khách hàng")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Lấy giỏ hàng của người dùng hiện tại", description = "Lấy thông tin giỏ hàng của người dùng đã đăng nhập")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getCart() {
        return ResponseEntity.ok(cartService.getCart());
    }

    @PostMapping("/items")
    @Operation(summary = "Thêm sản phẩm vào giỏ hàng", description = "Thêm một sản phẩm mới vào giỏ hàng của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Thêm sản phẩm vào giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> addItemToCart(
            @Parameter(description = "Thông tin sản phẩm cần thêm vào giỏ hàng", required = true)
            @Valid @RequestBody CartItemReqDto cartItemReqDto) {
        return ResponseEntity.ok(cartService.addItemToCart(cartItemReqDto));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Cập nhật sản phẩm trong giỏ hàng", description = "Cập nhật thông tin một sản phẩm trong giỏ hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật sản phẩm trong giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng, giỏ hàng hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updateCartItem(
            @Parameter(description = "ID của sản phẩm trong giỏ hàng cần cập nhật", required = true)
            @PathVariable Long itemId,
            @Parameter(description = "Thông tin mới của sản phẩm trong giỏ hàng", required = true)
            @Valid @RequestBody CartItemReqDto cartItemReqDto) {
        return ResponseEntity.ok(cartService.updateCartItem(itemId, cartItemReqDto));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Xóa sản phẩm khỏi giỏ hàng", description = "Xóa một sản phẩm khỏi giỏ hàng của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Xóa sản phẩm khỏi giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng, giỏ hàng hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> removeItemFromCart(
            @Parameter(description = "ID của sản phẩm trong giỏ hàng cần xóa", required = true)
            @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItemFromCart(itemId));
    }

    @DeleteMapping("/clear")
    @Operation(summary = "Xóa tất cả sản phẩm trong giỏ hàng", description = "Xóa tất cả sản phẩm trong giỏ hàng của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Xóa tất cả sản phẩm trong giỏ hàng thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng hoặc giỏ hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> clearCart() {
        return ResponseEntity.ok(cartService.clearCart());
    }

    @PostMapping("/checkout")
    @Operation(summary = "Tính toán đơn hàng từ giỏ hàng", description = "Tính toán tổng giá trị đơn hàng từ giỏ hàng, bao gồm áp dụng voucher nếu có")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tính toán đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng, giỏ hàng hoặc voucher"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> checkoutCart(
            @Parameter(description = "Thông tin yêu cầu tính toán đơn hàng", required = true)
            @Valid @RequestBody CartCheckoutReqDto cartCheckoutReqDto) {
        return ResponseEntity.ok(cartService.checkoutCart(cartCheckoutReqDto));
    }

    @PostMapping("/options")
    @Operation(summary = "Thêm tùy chọn sản phẩm vào giỏ hàng", description = "Thêm một tùy chọn sản phẩm mới vào giỏ hàng của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Thêm tùy chọn sản phẩm vào giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng hoặc tùy chọn sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> addOptionToCart(
            @Parameter(description = "Thông tin tùy chọn sản phẩm cần thêm vào giỏ hàng", required = true)
            @Valid @RequestBody ProductOptionCartReqDto productOptionCartReqDto) {
        return ResponseEntity.ok(cartService.addOptionToCart(productOptionCartReqDto));
    }

    @DeleteMapping("/options/{optionItemId}")
    @Operation(summary = "Xóa tùy chọn sản phẩm khỏi giỏ hàng", description = "Xóa một tùy chọn sản phẩm khỏi giỏ hàng của người dùng hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Xóa tùy chọn sản phẩm khỏi giỏ hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng, giỏ hàng hoặc tùy chọn sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> removeOptionItemFromCart(
            @Parameter(description = "ID của tùy chọn sản phẩm trong giỏ hàng cần xóa", required = true)
            @PathVariable Long optionItemId) {
        return ResponseEntity.ok(cartService.removeOptionItemFromCart(optionItemId));
    }
} 