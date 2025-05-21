package vn.f19.contrast.controller.cms;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.OrderService;

@RestController
@RequestMapping("/v1/cms/orders")
@RequiredArgsConstructor
@Tag(name = "Quản trị đơn hàng", description = "API quản trị đơn hàng")
public class CmsOrderController {
    private final OrderService orderService;

    @PatchMapping("/{id}/status/{status}")
    @Operation(summary = "Cập nhật trạng thái đơn hàng", description = "Cập nhật trạng thái đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updateOrderStatus(
            @Parameter(description = "ID của đơn hàng cần cập nhật", required = true)
            @PathVariable Long id,
            @Parameter(description = "Trạng thái mới (PENDING, PROCESSING, COMPLETED, CANCELLED)", required = true)
            @PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status.name()));
    }

    @PatchMapping("/{id}/payment-status/{paymentStatus}")
    @Operation(summary = "Cập nhật trạng thái thanh toán", description = "Cập nhật trạng thái thanh toán của đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái thanh toán thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updatePaymentStatus(
            @Parameter(description = "ID của đơn hàng cần cập nhật", required = true)
            @PathVariable Long id,
            @Parameter(description = "Trạng thái thanh toán mới (PENDING, PROCESSING, PAID, FAILED, REFUNDED)", required = true)
            @PathVariable PaymentStatus paymentStatus) {
        return ResponseEntity.ok(orderService.updatePaymentStatus(id, paymentStatus.name()));
    }
}
