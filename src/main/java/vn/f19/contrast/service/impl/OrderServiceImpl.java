package vn.f19.contrast.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.contrast.dto.req.OrderItemReqDto;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.OrderItemResDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.entity.*;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.OrderMapper;
import vn.f19.contrast.repository.*;
import vn.f19.contrast.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final ProductOptionRepository productOptionRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResDto createOrder(OrderReqDto orderReqDto) {
        Member member = memberRepository.findById(orderReqDto.getMemberId())
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + orderReqDto.getMemberId()));
        
        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setMember(member);
        order.setStatus("PENDING");
        order.setPaymentStatus("PENDING");
        order.setPaymentMethod(orderReqDto.getPaymentMethod());
        
        // Process order items
        BigDecimal totalAmount = BigDecimal.ZERO;
        
        for (OrderItemReqDto itemReqDto : orderReqDto.getItems()) {
            // Verify product exists
            Product product = productRepository.findById(itemReqDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + itemReqDto.getProductId()));
            
            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReqDto.getQuantity());
            orderItem.setSpecialInstructions(itemReqDto.getSpecialInstructions());
            
            // Get product price (applying discount if applicable)
            BigDecimal unitPrice = Boolean.TRUE.equals(product.getIsDiscounted()) && product.getDiscountedPrice() != null
                    ? product.getDiscountedPrice()
                    : product.getPrice();
            
            orderItem.setUnitPrice(unitPrice);
            
            // Process selected options
            BigDecimal optionsPrice = BigDecimal.ZERO;
            if (itemReqDto.getSelectedOptions() != null && !itemReqDto.getSelectedOptions().isEmpty()) {
                orderItem.setSelectedOptions(itemReqDto.getSelectedOptions());
                
                // Calculate additional price from options
                for (Long optionId : itemReqDto.getSelectedOptions()) {
                    ProductOption option = productOptionRepository.findById(optionId)
                            .orElseThrow(() -> new ResourceNotFoundException("Product option not found with id: " + optionId));
                    
                    optionsPrice = optionsPrice.add(option.getAdditionalPrice());
                }
            }
            
            // Calculate total price for this item
            BigDecimal itemTotal = unitPrice.add(optionsPrice).multiply(BigDecimal.valueOf(itemReqDto.getQuantity()));
            orderItem.setTotalPrice(itemTotal);
            
            // Add to order
            order.addItem(orderItem);
            
            // Add to total order amount
            totalAmount = totalAmount.add(itemTotal);
        }
        
        order.setTotalAmount(totalAmount);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        return orderMapper.toDto(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResDto getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with order number: " + orderNumber));
        return orderMapper.toDto(order);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderResDto> getOrdersByMemberId(Long memberId, int page, int size) {
        // Verify member exists
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByMemberId(memberId, pageRequest);
        
        return orderMapper.toPageDto(orderPage);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResDto> getOrdersByStatus(String status) {
        List<Order> orders = orderRepository.findByStatus(status);
        return orderMapper.toDtoList(orders);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResDto> getOrdersByMemberIdAndStatus(Long memberId, String status) {
        // Verify member exists
        if (!memberRepository.existsById(memberId)) {
            throw new ResourceNotFoundException("Member not found with id: " + memberId);
        }
        
        List<Order> orders = orderRepository.findByMemberIdAndStatus(memberId, status);
        return orderMapper.toDtoList(orders);
    }

    @Override
    @Transactional
    public OrderResDto updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        return orderMapper.toDto(updatedOrder);
    }

    @Override
    @Transactional
    public OrderResDto updatePaymentStatus(Long id, String paymentStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        order.setPaymentStatus(paymentStatus);
        Order updatedOrder = orderRepository.save(order);
        
        return orderMapper.toDto(updatedOrder);
    }

    @Override
    @Transactional
    public void cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
    
    // Helper methods
    private String generateOrderNumber() {
        return LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
} 