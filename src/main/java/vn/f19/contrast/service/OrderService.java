package vn.f19.contrast.service;

import org.springframework.data.domain.Pageable;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.dto.filter.OrderByStatusFilter;
import vn.f19.contrast.dto.req.CartToOrderReqDto;
import vn.f19.contrast.dto.req.MemberVoucherUpdateRequest;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.ResponseDto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface OrderService {
    ResponseDto createOrder(OrderReqDto orderReqDto);
    ResponseDto createOrderFromCart(CartToOrderReqDto cartToOrderReqDto);
    ResponseDto updateVoucherMember(MemberVoucherUpdateRequest memberVoucherUpdateRequest, Long idOrder);
    ResponseDto removeVoucherFromOrder(Long orderId);
    ResponseDto getOrderById(Long id);
    ResponseDto getOrderByOrderNumber(String orderNumber);
    ResponseDto getUserOrders(int page, int size);
    ResponseDto getUserOrdersHistory(int page, int size);
    ResponseDto getOrdersByStatus(OrderByStatusFilter orderByStatusFilter, Pageable pageable);
    ResponseDto getUserOrdersByStatus(String status);
    
    // Methods for enum-based status
    ResponseDto getOrdersByStatus(OrderStatus status);
    ResponseDto getUserOrdersByStatus(OrderStatus status);
    
    // Support both String and enum parameters for backward compatibility
    ResponseDto updateOrderStatus(Long id, String status);
    ResponseDto updateOrderStatus(Long id, OrderStatus status);
    
    ResponseDto updatePaymentStatus(Long id, String paymentStatus);
    ResponseDto updatePaymentStatus(Long id, PaymentStatus paymentStatus);
    
    ResponseDto cancelOrder(Long id);
    //ResponseDto getAvailableTimeSlots(Long storeId, LocalDate date);
    ResponseDto getOrdersByStore(Long storeId, int page, int size);
    ResponseDto processOrderPayment(Long orderId, String voucherCode);
    ResponseDto reorder(Long orderId);

    ResponseDto getOrderStatistics();
    
    ResponseDto getDailySalesTotals(LocalDate startDate, LocalDate endDate);
    
    ResponseDto getMonthlySalesTotals(LocalDateTime startDate, LocalDateTime endDate);
    
    ResponseDto getYearToDateSalesTotal();
    
    ResponseDto getMonthlyChartData();
}