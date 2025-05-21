package vn.f19.contrast.service;

import org.springframework.data.domain.Page;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.dto.req.CartToOrderReqDto;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.dto.res.ResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {
    ResponseDto createOrder(OrderReqDto orderReqDto);
    ResponseDto createOrderFromCart(CartToOrderReqDto cartToOrderReqDto);
    ResponseDto getOrderById(Long id);
    ResponseDto getOrderByOrderNumber(String orderNumber);
    ResponseDto getUserOrders(int page, int size);
    ResponseDto getUserOrdersHistory(int page, int size);
    ResponseDto getOrdersByStatus(String status);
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
    ResponseDto getAvailableTimeSlots(Long storeId, LocalDate date);
    ResponseDto getOrdersByStore(Long storeId, int page, int size);
    ResponseDto processOrderPayment(Long orderId, String voucherCode);
    ResponseDto reorder(Long orderId);
}