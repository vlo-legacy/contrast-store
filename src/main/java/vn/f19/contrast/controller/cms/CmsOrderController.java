package vn.f19.contrast.controller.cms;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.dto.filter.OrderByStatusFilter;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.service.OrderService;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    @GetMapping("")
    @Operation(summary = "Danh sách order theo trạng thái", description = "Danh sách order theo trạng thái")
    @Parameters({
            @Parameter(name = "statuses", description = "Danh sách trạng thái đơn hàng", example = "COMPLETED,CANCELLED")
    })
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Danh sách order theo trạng thái thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrderByStatusOrder(
            @Parameter(description = "Trạng thái đơn hàng đã hoàn thành", required = true)
            @ModelAttribute OrderByStatusFilter orderByStatusFilter,
            Pageable pageable) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(orderByStatusFilter, pageable));
    }

    @GetMapping("/statistics")
    @Operation(summary = "Thống kê số lượng đơn hàng và sản phẩm", description = "Lấy thống kê tổng số đơn hàng và sản phẩm")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thống kê thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrderStatistics() {
        return ResponseEntity.ok(orderService.getOrderStatistics());
    }

    @GetMapping("/sales/daily")
    @Operation(summary = "Lấy tổng doanh thu theo ngày", description = "Lấy tổng doanh thu của các đơn hàng đã hoàn thành và thanh toán theo từng ngày trong khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy doanh thu theo ngày thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Tham số ngày không hợp lệ"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getDailySalesTotals(
            @Parameter(description = "Ngày bắt đầu (định dạng: yyyy-MM-dd)", required = true, example = "2023-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Ngày kết thúc (định dạng: yyyy-MM-dd)", required = true, example = "2023-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(orderService.getDailySalesTotals(startDate, endDate));
    }

    @GetMapping("/sales/monthly")
    @Operation(summary = "Lấy tổng doanh thu theo tháng", description = "Lấy tổng doanh thu của các đơn hàng đã hoàn thành và thanh toán theo từng tháng trong khoảng thời gian")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy doanh thu theo tháng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Tham số thời gian không hợp lệ"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getMonthlySalesTotals(
            @Parameter(description = "Thời gian bắt đầu (định dạng: yyyy-MM-dd'T'HH:mm:ss)", required = true, example = "2023-01-01T00:00:00")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime startDate,
            @Parameter(description = "Thời gian kết thúc (định dạng: yyyy-MM-dd'T'HH:mm:ss)", required = true, example = "2023-12-31T23:59:59")
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss") LocalDateTime endDate) {
        return ResponseEntity.ok(orderService.getMonthlySalesTotals(startDate, endDate));
    }

    @GetMapping("/sales/year-to-date")
    @Operation(summary = "Lấy tổng doanh thu từ đầu năm đến tháng hiện tại",
            description = "Lấy tổng doanh thu của các đơn hàng đã hoàn thành và thanh toán từ tháng 1 đến tháng hiện tại của năm hiện tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy doanh thu từ đầu năm đến hiện tại thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getYearToDateSalesTotal() {
        return ResponseEntity.ok(orderService.getYearToDateSalesTotal());
    }

    @GetMapping("/sales/monthly-chart")
    @Operation(summary = "Lấy dữ liệu biểu đồ doanh thu theo tháng",
            description = "Lấy doanh thu chi tiết theo từng tháng từ tháng 1 đến tháng hiện tại để hiển thị biểu đồ cột")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy dữ liệu biểu đồ thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getMonthlyChartData() {
        return ResponseEntity.ok(orderService.getMonthlyChartData());
    }
}
