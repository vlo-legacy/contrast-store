package vn.f19.contrast.service;

import org.springframework.data.domain.Page;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.OrderResDto;

import java.util.List;

public interface OrderService {
    OrderResDto createOrder(OrderReqDto orderReqDto);
    OrderResDto getOrderById(Long id);
    OrderResDto getOrderByOrderNumber(String orderNumber);
    Page<OrderResDto> getOrdersByMemberId(Long memberId, int page, int size);
    List<OrderResDto> getOrdersByStatus(String status);
    List<OrderResDto> getOrdersByMemberIdAndStatus(Long memberId, String status);
    OrderResDto updateOrderStatus(Long id, String status);
    OrderResDto updatePaymentStatus(Long id, String paymentStatus);
    void cancelOrder(Long id);
} 