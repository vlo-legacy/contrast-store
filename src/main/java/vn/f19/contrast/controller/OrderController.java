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
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.dto.req.CartToOrderReqDto;
import vn.f19.contrast.dto.req.MemberVoucherUpdateRequest;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.dto.res.TimeSlotResDto;
import vn.f19.contrast.service.CartService;
import vn.f19.contrast.service.OrderService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Đơn hàng", description = "API quản lý đơn hàng trong cửa hàng")
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;

//    @PostMapping
//    @Operation(summary = "Tạo đơn hàng mới", description = "Tạo một đơn hàng mới trong hệ thống")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "201", description = "Tạo đơn hàng thành công",
//                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
//            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ"),
//            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc sản phẩm"),
//            @ApiResponse(responseCode = "500", description = "Lỗi server")
//    })
//    public ResponseEntity<ResponseDto> createOrder(
//            @Parameter(description = "Thông tin đơn hàng cần tạo", required = true)
//            @Valid @RequestBody OrderReqDto orderReqDto) {
//        return new ResponseEntity<>(orderService.createOrder(orderReqDto), HttpStatus.CREATED);
//    }

    @PostMapping
    @Operation(summary = "Tạo đơn hàng từ giỏ hàng", description = "Tạo đơn hàng từ giỏ hàng hiện tại của người dùng và xóa giỏ hàng sau khi đặt thành công")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ hoặc giỏ hàng trống"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc giỏ hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> createOrderFromCart(
            @Parameter(description = "Thông tin đơn hàng từ giỏ hàng", required = true)
            @Valid @RequestBody CartToOrderReqDto cartToOrderReqDto) {
        ResponseDto response = orderService.createOrderFromCart(cartToOrderReqDto);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("{idOrder}/memberVoucher")
    @Operation(summary = "Cập nhật Voucher đơn hàng ", description = "Cập nhật Voucher đơn hàng ")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cập nhật đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Dữ liệu đầu vào không hợp lệ hoặc giỏ hàng trống"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy thành viên hoặc giỏ hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> updateVoucherMember(
            @Parameter(description = "Thông tin voucher member", required = true)
            @Valid @RequestBody MemberVoucherUpdateRequest memberVoucherUpdateRequest,

            @Parameter(description = "ID đơn hàng cần cập nhật", required = true)
            @PathVariable Long idOrder
    ) {
        ResponseDto response = orderService.updateVoucherMember(memberVoucherUpdateRequest, idOrder);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{orderId}/voucher")
    @Operation(summary = "Xóa voucher khỏi đơn hàng", description = "Xóa voucher đã áp dụng khỏi đơn hàng và khôi phục voucher về trạng thái có thể sử dụng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Xóa voucher thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Đơn hàng không có voucher để xóa hoặc trạng thái đơn hàng không hợp lệ"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng hoặc không có quyền truy cập"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> removeVoucherFromOrder(
            @Parameter(description = "ID đơn hàng cần xóa voucher", required = true)
            @PathVariable Long orderId) {
        ResponseDto response = orderService.removeVoucherFromOrder(orderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy thông tin đơn hàng", description = "Lấy thông tin chi tiết đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrderById(
            @Parameter(description = "ID của đơn hàng cần lấy thông tin", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Lấy đơn hàng theo mã", description = "Lấy thông tin chi tiết đơn hàng theo mã đơn hàng")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy thông tin đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrderByOrderNumber(
            @Parameter(description = "Mã đơn hàng cần tìm", required = true)
            @PathVariable String orderNumber) {
        return ResponseEntity.ok(orderService.getOrderByOrderNumber(orderNumber));
    }

    @GetMapping("/my-orders")
    @Operation(summary = "Lấy đơn hàng của người dùng hiện tại", description = "Lấy danh sách đơn hàng của người dùng đã đăng nhập có phân trang")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getUserOrders (
            @Parameter(description = "Số trang (bắt đầu từ 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Số lượng đơn hàng mỗi trang")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getUserOrders(page, size));
    }

    @GetMapping("/my-orders-history")
    @Operation(summary = "Lấy lịch sử đơn hàng của người dùng hiện tại", description = "Lấy danh sách lịch sử đơn hàng của người dùng đã đăng nhập có phân trang")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách lịch sử đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getUserOrdersHistory (
            @Parameter(description = "Số trang (bắt đầu từ 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Số lượng đơn hàng mỗi trang")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getUserOrdersHistory(page, size));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Lấy đơn hàng theo trạng thái", description = "Lấy danh sách đơn hàng theo trạng thái")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrdersByStatus(
            @Parameter(description = "Trạng thái đơn hàng (PENDING, PROCESSING, COMPLETED, CANCELLED)", required = true)
            @PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @GetMapping("/my-orders/status/{status}")
    @Operation(summary = "Lấy đơn hàng của người dùng hiện tại theo trạng thái", description = "Lấy danh sách đơn hàng của người dùng đã đăng nhập theo trạng thái")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy người dùng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getUserOrdersByStatus(
            @Parameter(description = "Trạng thái đơn hàng (PENDING, PROCESSING, COMPLETED, CANCELLED)", required = true)
            @PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getUserOrdersByStatus(status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hủy đơn hàng", description = "Hủy đơn hàng theo ID (chuyển trạng thái sang CANCELLED)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Hủy đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> cancelOrder(
            @Parameter(description = "ID của đơn hàng cần hủy", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }

    @GetMapping("/time-slots")
    @Operation(summary = "Lấy khung giờ nhận hàng", 
              description = "Lấy danh sách các khung giờ đặt hàng khả dụng cho một cửa hàng cụ thể và ngày")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Lấy khung giờ thành công",
                    content = @Content(schema = @Schema(implementation = TimeSlotResDto.class))),
        @ApiResponse(responseCode = "404", description = "Không tìm thấy cửa hàng")
    })
    public ResponseEntity<ResponseDto> getAvailableTimeSlots(
            @Parameter(description = "ID của cửa hàng") 
            @RequestParam Long storeId,
            
            @Parameter(description = "Ngày cần lấy khung giờ (định dạng: yyyy-MM-dd)", example = "2023-06-15") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        return ResponseEntity.ok(orderService.getAvailableTimeSlots(storeId, date));
    }
    
    @GetMapping("/store/{storeId}")
    @Operation(summary = "Lấy đơn hàng theo cửa hàng", description = "Lấy danh sách đơn hàng theo ID cửa hàng có phân trang")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy cửa hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> getOrdersByStore(
            @Parameter(description = "ID của cửa hàng cần lấy đơn hàng", required = true)
            @PathVariable Long storeId,
            @Parameter(description = "Số trang (bắt đầu từ 0)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Số lượng đơn hàng mỗi trang")
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(orderService.getOrdersByStore(storeId, page, size));
    }

    @PostMapping("/{id}/payment")
    @Operation(summary = "Thanh toán đơn hàng", description = "Xử lý thanh toán đơn hàng thông qua ví điện tử và sử dụng voucher (nếu có)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Thanh toán thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Lỗi thanh toán hoặc đơn hàng đã được thanh toán"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> processPayment(
            @Parameter(description = "ID của đơn hàng cần thanh toán", required = true)
            @PathVariable Long id,
            @Parameter(description = "Mã voucher (nếu có)")
            @RequestParam(required = false) String voucherCode) {
        return ResponseEntity.ok(orderService.processOrderPayment(id, voucherCode));
    }

    @PostMapping("/reorder/{id}")
    @Operation(summary = "Đặt lại đơn hàng", description = "Tạo đơn hàng mới dựa trên đơn hàng đã tồn tại")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Tạo lại đơn hàng thành công",
                    content = {@Content(mediaType = "application/json", schema = @Schema(implementation = ResponseDto.class))}),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng gốc"),
            @ApiResponse(responseCode = "500", description = "Lỗi server")
    })
    public ResponseEntity<ResponseDto> reorder(
            @Parameter(description = "ID của đơn hàng cần đặt lại", required = true)
            @PathVariable Long id) {
        ResponseDto response = orderService.reorder(id);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
} 