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
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.service.OrderService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Đơn hàng", description = "API quản lý đơn hàng trong cửa hàng")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Tạo đơn hàng mới", description = "Tạo một đơn hàng mới trong hệ thống")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = OrderResDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc sản phẩm"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<OrderResDto> createOrder(
            @Parameter(description = "Thông tin đơn hàng cần tạo", required = true)
            @Valid @RequestBody OrderReqDto orderReqDto) {
        return new ResponseEntity<>(orderService.createOrder(orderReqDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin đơn hàng", description = "Lấy thông tin chi tiết đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = OrderResDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<OrderResDto> getOrderById(
            @Parameter(description = "ID của đơn hàng cần lấy thông tin", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Lấy đơn hàng theo mã", description = "Lấy thông tin chi tiết đơn hàng theo mã đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = OrderResDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<OrderResDto> getOrderByOrderNumber(
            @Parameter(description = "Mã đơn hàng cần tìm", required = true)
            @PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByOrderNumber(orderNumber));
    }

    @GetMapping("/member/{memberId}")
    @Operation(summary = "Lấy đơn hàng theo thành viên", description = "Lấy danh sách đơn hàng của một thành viên có phân trang")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json")}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<Page<OrderResDto>> getOrdersByMemberId(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId,
            @Parameter(description = "Số trang (bắt đầu từ 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Số lượng đơn hàng mỗi trang")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getOrdersByMemberId(memberId, page, size));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Lấy đơn hàng theo trạng thái", description = "Lấy danh sách đơn hàng theo trạng thái")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json")}),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<List<OrderResDto>> getOrdersByStatus(
            @Parameter(description = "Trạng thái đơn hàng (PENDING, PROCESSING, COMPLETED, CANCELLED)", required = true)
            @PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/member/{memberId}/status/{status}")
    @Operation(summary = "Lấy đơn hàng theo thành viên và trạng thái", description = "Lấy danh sách đơn hàng của một thành viên theo trạng thái")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json")}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<List<OrderResDto>> getOrdersByMemberIdAndStatus(
            @Parameter(description = "ID của thành viên", required = true)
            @PathVariable Long memberId,
            @Parameter(description = "Trạng thái đơn hàng (PENDING, PROCESSING, COMPLETED, CANCELLED)", required = true)
            @PathVariable String status) {
        return ResponseEntity.ok(orderService.getOrdersByMemberIdAndStatus(memberId, status));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Cập nhật trạng thái đơn hàng", description = "Cập nhật trạng thái đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = OrderResDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<OrderResDto> updateOrderStatus(
            @Parameter(description = "ID của đơn hàng cần cập nhật", required = true)
            @PathVariable Long id,
            @Parameter(description = "Trạng thái mới (status: PENDING/PROCESSING/COMPLETED/CANCELLED)", required = true)
            @RequestBody Map<String, String> request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.get("status")));
    }

    @PatchMapping("/{id}/payment-status")
    @Operation(summary = "Cập nhật trạng thái thanh toán", description = "Cập nhật trạng thái thanh toán của đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cập nhật trạng thái thanh toán thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = OrderResDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<OrderResDto> updatePaymentStatus(
            @Parameter(description = "ID của đơn hàng cần cập nhật", required = true)
            @PathVariable Long id,
            @Parameter(description = "Trạng thái thanh toán mới (paymentStatus: PENDING/PAID/FAILED)", required = true)
            @RequestBody Map<String, String> request) {
        return ResponseEntity.ok(orderService.updatePaymentStatus(id, request.get("paymentStatus")));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hủy đơn hàng", description = "Hủy đơn hàng theo ID (chuyển trạng thái sang CANCELLED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Hủy đơn hàng thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<Void> cancelOrder(
            @Parameter(description = "ID của đơn hàng cần hủy", required = true)
            @PathVariable Long id) {
        orderService.cancelOrder(id);
        return ResponseEntity.noContent().build();
    }
} 