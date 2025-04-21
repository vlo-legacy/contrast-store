package vn.f19.contrast.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.contrast.dto.req.OrderItemReqDto;
import vn.f19.contrast.dto.req.OrderReqDto;
import vn.f19.contrast.dto.res.*;
import vn.f19.contrast.entity.*;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.OrderMapper;
import vn.f19.contrast.repository.*;
import vn.f19.contrast.service.CartService;
import vn.f19.contrast.service.IAuthenticationFacade;
import vn.f19.contrast.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final ProductOptionRepository productOptionRepository;
    private final OrderMapper orderMapper;
    private final IAuthenticationFacade authenticationFacade;
    private final StoreRepository storeRepository;
    private final MemberVoucherRepository memberVoucherRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;

    @Override
    @Transactional
    public ResponseDto createOrder(OrderReqDto orderReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Find store by id
        Store store = storeRepository.findById(orderReqDto.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + orderReqDto.getStoreId()));
        
        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setMember(member);
        order.setStore(store);
        order.setStatus("PENDING");
        order.setPaymentStatus("PENDING");
        order.setPickupTime(orderReqDto.getPickupTime());
        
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
        
        // Process voucher if provided
        if (orderReqDto.getMemberVoucherId() != null) {
            MemberVoucher memberVoucher = memberVoucherRepository.findByIdAndMemberIdAndIsUsedFalse(
                    orderReqDto.getMemberVoucherId(), member.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Valid voucher not found with id: " + 
                            orderReqDto.getMemberVoucherId() + " for member: " + member.getId()));
            
            // Check voucher validity
            Voucher voucher = memberVoucher.getVoucher();
            LocalDateTime now = LocalDateTime.now();
            
            if (voucher.getValidFrom().isAfter(now) || voucher.getValidTo().isBefore(now)) {
                throw new IllegalStateException("Voucher is not valid at this time");
            }
            
            if (!Boolean.TRUE.equals(voucher.getIsActive())) {
                throw new IllegalStateException("Voucher is not active");
            }
            
            // Apply discount
            BigDecimal discountAmount = BigDecimal.valueOf(voucher.getDiscountAmount());
            
            // Ensure discount doesn't exceed total
            if (discountAmount.compareTo(totalAmount) > 0) {
                discountAmount = totalAmount;
            }
            
            order.setDiscountAmount(discountAmount);
            order.setTotalAmount(totalAmount.subtract(discountAmount));
            order.setMemberVoucher(memberVoucher);
            
            // Mark voucher as used
            memberVoucher.setIsUsed(true);
            memberVoucher.setUsedDate(now);
            memberVoucher.setUsageReference(order.getOrderNumber());
            memberVoucherRepository.save(memberVoucher);
        } else {
            order.setDiscountAmount(BigDecimal.ZERO);
        }
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        
        // Delete cart if cartId is provided
        if (orderReqDto.getCartId() != null) {
            try {
                // Verify cart exists and belongs to the member
                Cart cart = cartRepository.findById(orderReqDto.getCartId())
                        .orElseThrow(() -> new ResourceNotFoundException("Cart not found with id: " + orderReqDto.getCartId()));
                
                if (!cart.getMember().getId().equals(member.getId())) {
                    throw new IllegalStateException("Cart does not belong to the current user");
                }
                
                // Delete the cart
                cartRepository.delete(cart);
                
                // Alternatively, we could call the CartService to clear the cart:
                // cartService.clearCart();
            } catch (Exception e) {
                // Just log the error but don't fail the order creation
                // if there's an issue with the cart deletion
                log.error("Error deleting cart: " + e.getMessage(), e);
            }
        }
        
        return new ResponseDto(orderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id) );
        return new ResponseDto(orderMapper.toDto(order));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with order number: " + orderNumber));
        return new ResponseDto(orderMapper.toDto(order));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrders(int page, int size) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByMemberId(member.getId(), pageRequest);
        
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orderPage.getContent());
        return new ResponseDto(new GridResDto(orderPage.getTotalElements(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrdersByStatus(String status) {
        List<Order> orders = orderRepository.findByStatus(status);
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orders);
        return new ResponseDto(new GridResDto(orderResDtos.size(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrdersByStatus(String status) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        List<Order> orders = orderRepository.findByMemberIdAndStatus(member.getId(), status);
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orders);
        return new ResponseDto(new GridResDto(orderResDtos.size(), orderResDtos));
    }

    @Override
    @Transactional
    public ResponseDto updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        order.setStatus(status);
        Order updatedOrder = orderRepository.save(order);
        
        return new ResponseDto(orderMapper.toDto(updatedOrder));
    }

    @Override
    @Transactional
    public ResponseDto updatePaymentStatus(Long id, String paymentStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        order.setPaymentStatus(paymentStatus);
        Order updatedOrder = orderRepository.save(order);
        
        return new ResponseDto(orderMapper.toDto(updatedOrder));
    }

    @Override
    @Transactional
    public ResponseDto cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
        
        // If order used a voucher, return the voucher
        if (order.getMemberVoucher() != null) {
            MemberVoucher memberVoucher = order.getMemberVoucher();
            memberVoucher.setIsUsed(false);
            memberVoucher.setUsedDate(null);
            memberVoucher.setUsageReference(null);
            memberVoucherRepository.save(memberVoucher);
        }
        
        order.setStatus("CANCELLED");
        orderRepository.save(order);
        
        return new ResponseDto("Đơn hàng đã được hủy thành công");
    }

    @Override
    public ResponseDto getAvailableTimeSlots(Long storeId, LocalDate date) {
        // Verify the store exists and get its data
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        
        // Get the current date and time
        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();
        
        // Define time slots (each slot is 15 minutes)
        List<TimeSlotResDto> timeSlots = new ArrayList<>();
        
        // Parse store hours from the Store entity
        LocalTime openTime;
        LocalTime closeTime;
        
        try {
            // Parse the opening hours (expected format "HH:mm")
            openTime = store.getOpenHours() != null ? 
                    LocalTime.parse(store.getOpenHours()) : 
                    LocalTime.of(8, 0); // Default if not specified
                    
            // Parse the closing hours (expected format "HH:mm")
            closeTime = store.getCloseHours() != null ? 
                    LocalTime.parse(store.getCloseHours()) : 
                    LocalTime.of(22, 0); // Default if not specified
        } catch (Exception e) {
            // Handle parsing error by using default hours
            openTime = LocalTime.of(8, 0);
            closeTime = LocalTime.of(22, 0);
        }
        
        // Generate time slots in 15-minute intervals
        for (LocalTime time = openTime; time.isBefore(closeTime); time = time.plusMinutes(15)) {
            LocalTime endTime = time.plusMinutes(15);
            
            // Check availability
            boolean isAvailable = true;
            
            // If the slot is for today and it's already past, mark as unavailable
            if (date.equals(today) && (time.isBefore(now.toLocalTime()) || time.equals(now.toLocalTime()))) {
                isAvailable = false;
            }
            
            // Here we could also check the number of existing orders for this time slot
            // and mark as unavailable if it exceeds the store capacity
            // This would require a query to count orders by store ID and time slot
            
            timeSlots.add(new TimeSlotResDto(time, endTime, isAvailable));
        }
        
        return new ResponseDto(timeSlots);
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrdersByStore(Long storeId, int page, int size) {
        // Check if store exists
        storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with id: " + storeId));
        
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByStoreId(storeId, pageRequest);
        
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orderPage.getContent());
        return new ResponseDto(new GridResDto(orderPage.getTotalElements(), orderResDtos));
    }
    
    // Helper methods
    private String generateOrderNumber() {
        return LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
} 