package vn.f19.contrast.service.impl;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import vn.f19.contrast.client.MembershipClient;
import vn.f19.contrast.client.UserClient;
import vn.f19.contrast.client.WalletClient;
import vn.f19.contrast.constant.OrderStatus;
import vn.f19.contrast.constant.PaymentStatus;
import vn.f19.contrast.constant.VoucherStatus;
import vn.f19.contrast.dto.NotifyDto;
import vn.f19.contrast.dto.filter.OrderByStatusFilter;
import vn.f19.contrast.dto.req.*;
import vn.f19.contrast.dto.res.GridResDto;
import vn.f19.contrast.dto.res.OrderResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.dto.res.TimeSlotResDto;
import vn.f19.contrast.entity.*;
import vn.f19.contrast.exception.BadRequestException;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.OrderMapper;
import vn.f19.contrast.repository.*;
import vn.f19.contrast.service.CartService;
import vn.f19.contrast.service.IAuthenticationFacade;
import vn.f19.contrast.service.OrderService;
import vn.f19.contrast.service.kafka.KafkaProducerService;
import vn.f19.contrast.dto.res.OrderStatisticsDto;
import vn.f19.contrast.dto.res.UserStatisticsDto;
import vn.f19.contrast.dto.res.DailySalesDto;
import vn.f19.contrast.dto.res.MonthlySalesDto;
import vn.f19.contrast.dto.res.YearToDateSalesDto;
import vn.f19.contrast.dto.res.MonthlyChartDataDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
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
    private final WalletClient walletClient;
    private final MembershipClient membershipClient;
    private final KafkaProducerService kafkaProducerService;
    private final UserClient userClient;

    @Override
    @Transactional
    public ResponseDto createOrder(OrderReqDto orderReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        // Find store by id
        Store store = storeRepository.findById(orderReqDto.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + orderReqDto.getStoreId()));

        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setMember(member);
        order.setStore(store);
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setPickupTime(orderReqDto.getPickupTime());

        // Process order items
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemReqDto itemReqDto : orderReqDto.getItems()) {
            // Verify product exists
            Product product = productRepository.findById(itemReqDto.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với mã: " + itemReqDto.getProductId()));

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
                // Create a new list for selected options instead of sharing the reference
                orderItem.setSelectedOptions(new ArrayList<>(itemReqDto.getSelectedOptions()));

                // Calculate additional price from options
                for (Long optionId : itemReqDto.getSelectedOptions()) {
                    ProductOption option = productOptionRepository.findById(optionId)
                            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tùy chọn sản phẩm với mã: " + optionId));

                    optionsPrice = optionsPrice.add(option.getAdditionalPrice());
                }
            } else {
                orderItem.setSelectedOptions(new ArrayList<>());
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
            MemberVoucher memberVoucher = memberVoucherRepository.findByIdAndMemberIdAndStatus(
                            orderReqDto.getMemberVoucherId(), member.getId(), VoucherStatus.AVAILABLE)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher hợp lệ với mã: " +
                            orderReqDto.getMemberVoucherId() + " cho thành viên: " + member.getId()));

            // Check voucher validity
            Voucher voucher = memberVoucher.getVoucher();
            LocalDateTime now = LocalDateTime.now();

            if (voucher.getValidFrom().isAfter(now) || voucher.getValidTo().isBefore(now)) {
                throw new IllegalStateException("Voucher không hợp lệ tại thời điểm này");
            }

            if (!Boolean.TRUE.equals(voucher.getIsActive())) {
                throw new IllegalStateException("Voucher không còn kích hoạt");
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

            // Mark voucher as reserved for this order
            memberVoucher.setStatus(VoucherStatus.RESERVED);
            memberVoucher.setUsedDate(now);
            memberVoucher.setUsageReference(order.getOrderNumber());
            memberVoucherRepository.save(memberVoucher);
        } else {
            order.setDiscountAmount(BigDecimal.ZERO);
        }

        // Save order
        Order savedOrder = orderRepository.save(order);

        return new ResponseDto(orderMapper.toDto(savedOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + id));
        return new ResponseDto(orderMapper.toDto(order));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với số đơn hàng: " + orderNumber));
        return new ResponseDto(orderMapper.toDto(order));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrders(int page, int size) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));
        List<OrderStatus> orderStatusWaiting = List.of(OrderStatus.PENDING, OrderStatus.PROCESSING);
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByMemberIdAndStatusIn(member.getId(), orderStatusWaiting, pageRequest);

        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orderPage.getContent());
        return new ResponseDto(new GridResDto(orderPage.getTotalElements(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrdersHistory(int page, int size) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));
        List<OrderStatus> orderStatusComplete = List.of(OrderStatus.CANCELLED, OrderStatus.COMPLETED, OrderStatus.PICKUP);

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Audit.Fields.createdDate).descending());
        Page<Order> orderPage = orderRepository.findByMemberIdAndStatusIn(member.getId(), orderStatusComplete, pageRequest);

        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orderPage.getContent());
        return new ResponseDto(new GridResDto(orderPage.getTotalElements(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrdersByStatus(OrderStatus status) {
        List<Order> orders = orderRepository.findByStatus(status);
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orders);
        return new ResponseDto(new GridResDto(orderResDtos.size(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrdersByStatus(OrderStatus status) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        List<Order> orders = orderRepository.findByMemberIdAndStatus(member.getId(), status);
        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orders);
        return new ResponseDto(new GridResDto(orderResDtos.size(), orderResDtos));
    }

    @Override
    @Transactional
    public ResponseDto updateOrderStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + id));

        // Skip if status is already the requested status (idempotent)
        if (newStatus.equals(order.getStatus())) {
            return new ResponseDto(orderMapper.toDto(order));
        }

        // Update voucher status if order is completed
        if (OrderStatus.COMPLETED.equals(newStatus) && order.getMemberVoucher() != null) {
            MemberVoucher memberVoucher = order.getMemberVoucher();
            memberVoucher.setStatus(VoucherStatus.USED);
            memberVoucherRepository.save(memberVoucher);
        }
        Order updatedOrder=null;
        if (!OrderStatus.CANCELLED.equals(newStatus)) {
            order.setStatus(newStatus);
            updatedOrder = orderRepository.save(order);
            NotifyDto notifyDto = new NotifyDto(order);
            log.info("orderID:{}",order.getCreatedBy());
            if (StringUtils.isNotBlank(notifyDto.getUserId())) {
                kafkaProducerService.sendNotify(notifyDto);
            }
        } else {
            cancelOrder(id);
        }

        return new ResponseDto(orderMapper.toDto(updatedOrder));
    }

    @Override
    @Transactional
    public ResponseDto updatePaymentStatus(Long id, PaymentStatus newPaymentStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + id));

        // Skip if payment status is already the requested status (idempotent)
        if (newPaymentStatus.equals(order.getPaymentStatus())) {
            return new ResponseDto(orderMapper.toDto(order));
        }

        order.setPaymentStatus(newPaymentStatus);
        Order updatedOrder = orderRepository.save(order);

        NotifyDto notifyDto = new NotifyDto(order);
        kafkaProducerService.sendNotify(notifyDto);

        return new ResponseDto(orderMapper.toDto(updatedOrder));
    }

    @Override
    @Transactional
    public ResponseDto cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + id));
        if(OrderStatus.CANCELLED.equals(order.getStatus())){
            return ResponseDto.error(500,"Đơn hàng đã hủy");
        }

        // If order used a voucher, update its status
        if (order.getMemberVoucher() != null) {
            // Get the member voucher reference BEFORE setting it to null
            MemberVoucher memberVoucher = order.getMemberVoucher();
            
            // Now set the order's voucher to null
            order.setMemberVoucher(null);

            // If the voucher was only reserved (not yet used), set it back to available
            if (VoucherStatus.RESERVED.equals(memberVoucher.getStatus())) {
                memberVoucher.setStatus(VoucherStatus.AVAILABLE);
            } else {
                // If voucher was already used, mark it as canceled
                memberVoucher.setStatus(VoucherStatus.CANCELED);
            }

            memberVoucher.setUsedDate(null);
            memberVoucher.setUsageReference(null);
            memberVoucherRepository.save(memberVoucher);
        }

        order.setStatus(OrderStatus.CANCELLED);
        orderRepository.save(order);

        // Trigger refund if payment status is PAID
        if (PaymentStatus.PAID.equals(order.getPaymentStatus())) {
            try {
                walletClient.refundOrder(id);
            } catch (Exception e) {
                // Log the error but don't prevent cancellation
                // The refund can be retried later
                // Consider creating a record in a retry table
            }
        }
        NotifyDto notifyDto = new NotifyDto(order);
        kafkaProducerService.sendCancelOrder(notifyDto);

        return new ResponseDto("Đơn hàng đã được hủy thành công");
    }

//    @Override
//    public ResponseDto getAvailableTimeSlots(Long storeId, LocalDate date) {
//        // Verify the store exists and get its data
//        Store store = storeRepository.findById(storeId)
//                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));
//
//        // Get the current date and time
//        LocalDate today = LocalDate.now();
//        LocalDateTime now = LocalDateTime.now();
//
//        // Define time slots (each slot is 15 minutes)
//        List<TimeSlotResDto> timeSlots = new ArrayList<>();
//
//        // Parse store hours from the Store entity
//        LocalTime openTime;
//        LocalTime closeTime;
//
//        try {
//            // Parse the opening hours (expected format "HH:mm")
//            openTime = store.getOpenHours() != null ?
//                    LocalTime.parse(store.getOpenHours()) :
//                    LocalTime.of(8, 0); // Default if not specified
//
//            // Parse the closing hours (expected format "HH:mm")
//            closeTime = store.getCloseHours() != null ?
//                    LocalTime.parse(store.getCloseHours()) :
//                    LocalTime.of(22, 0); // Default if not specified
//        } catch (Exception e) {
//            // Handle parsing error by using default hours
//            openTime = LocalTime.of(8, 0);
//            closeTime = LocalTime.of(22, 0);
//        }
//
//        // Generate time slots in 15-minute intervals
//        for (LocalTime time = openTime; time.isBefore(closeTime); time = time.plusMinutes(15)) {
//            LocalTime endTime = time.plusMinutes(15);
//
//            // Check availability
//            boolean isAvailable = true;
//
//            // If the slot is for today and it's already past, mark as unavailable
//            if (date.equals(today) && (time.isBefore(now.toLocalTime()) || time.equals(now.toLocalTime()))) {
//                isAvailable = false;
//            }
//
//            // Here we could also check the number of existing orders for this time slot
//            // and mark as unavailable if it exceeds the store capacity
//            // This would require a query to count orders by store ID and time slot
//
//            timeSlots.add(new TimeSlotResDto(time, endTime, isAvailable));
//        }
//
//        return new ResponseDto(timeSlots);
//    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrdersByStore(Long storeId, int page, int size) {
        // Check if store exists
        storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + storeId));

        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("createdDate").descending());
        Page<Order> orderPage = orderRepository.findByStoreId(storeId, pageRequest);

        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orderPage.getContent());
        return new ResponseDto(new GridResDto(orderPage.getTotalElements(), orderResDtos));
    }

    @Override
    @Transactional
    public ResponseDto createOrderFromCart(CartToOrderReqDto cartToOrderReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Get user details from authentication
        String userFullName = authenticationFacade.getCurrentUser().getFullName();

        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        // Find store by id
        Store store = storeRepository.findById(cartToOrderReqDto.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cửa hàng với mã: " + cartToOrderReqDto.getStoreId()));

        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giỏ hàng cho thành viên"));

        // Check if cart is empty
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new BadRequestException("Giỏ hàng trống, không thể tạo đơn hàng");
        }

        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setMember(member);
        order.setStore(store);
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setPickupTime(cartToOrderReqDto.getPickupTime());
        order.setReceiverName(cartToOrderReqDto.getCustomerName());
        order.setReceiverPhone(cartToOrderReqDto.getPhoneNumber());

        // Convert cart items to order items
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            // Check if product is available in the selected store
            boolean isProductInStore = product.getStores().stream()
                    .anyMatch(productStore -> Objects.equals(productStore.getId(), cartToOrderReqDto.getStoreId()));
            
            if (!isProductInStore) {
                throw new BadRequestException("Sản phẩm " + product.getName() + " không có ở cửa hàng chọn giao !");
            }

            // Create order item
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setSpecialInstructions(cartItem.getSpecialInstructions());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setTotalPrice(cartItem.getTotalPrice());

            // Create a new list for selected options instead of sharing the reference
            if (cartItem.getSelectedOptions() != null && !cartItem.getSelectedOptions().isEmpty()) {
                orderItem.setSelectedOptions(new ArrayList<>(cartItem.getSelectedOptions()));
            } else {
                orderItem.setSelectedOptions(new ArrayList<>());
            }

            // Add to order
            order.addItem(orderItem);

            // Add to total order amount
            totalAmount = totalAmount.add(cartItem.getTotalPrice());
        }

        order.setTotalAmount(totalAmount);

        // Process voucher if provided
        if (cartToOrderReqDto.getMemberVoucherId() != null) {
            MemberVoucher memberVoucher = memberVoucherRepository.findByIdAndMemberIdAndStatus(
                            cartToOrderReqDto.getMemberVoucherId(), member.getId(), VoucherStatus.AVAILABLE)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher hợp lệ với mã: " +
                            cartToOrderReqDto.getMemberVoucherId() + " cho thành viên: " + member.getId()));

            // Check voucher validity
            Voucher voucher = memberVoucher.getVoucher();
            LocalDateTime now = LocalDateTime.now();

            if (voucher.getValidFrom().isAfter(now) || voucher.getValidTo().isBefore(now)) {
                throw new BadRequestException("Voucher không hợp lệ tại thời điểm này");
            }

            if (!Boolean.TRUE.equals(voucher.getIsActive())) {
                throw new BadRequestException("Voucher không còn kích hoạt");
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

            // Mark voucher as reserved for this order
            memberVoucher.setStatus(VoucherStatus.RESERVED);
            memberVoucher.setUsedDate(now);
            memberVoucher.setUsageReference(order.getOrderNumber());
            memberVoucherRepository.save(memberVoucher);
        } else {
            order.setDiscountAmount(BigDecimal.ZERO);
        }

        // Save order
        Order savedOrder = orderRepository.save(order);

        // Clear the cart after successful order creation
        cartService.clearCart();

        // Get DTO and override the member full name from authentication
        OrderResDto orderResDto = orderMapper.toDto(savedOrder);
        orderResDto.setMemberFullName(userFullName);

        return new ResponseDto(orderResDto);
    }

    @Transactional
    @Override
    public ResponseDto updateVoucherMember(MemberVoucherUpdateRequest memberVoucherUpdateRequest, Long idOrder) {
        if (memberVoucherUpdateRequest.getVoucherId() == null) {
            throw new BadRequestException("ID voucher không hợp lệ");
        }

        String userId = authenticationFacade.getCurrentUser().getId();

        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        Order orderUpdate = orderRepository
                .findByIdAndMemberIdAndStatusAndPaymentStatus(
                        idOrder, member.getId(), OrderStatus.PENDING, PaymentStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id " + idOrder + " hoặc trạng thái đơn hàng không đúng"));

        // Calculate original total amount before any discounts
        BigDecimal originalTotalAmount = orderUpdate.getTotalAmount().add(
                orderUpdate.getDiscountAmount() != null ? orderUpdate.getDiscountAmount() : BigDecimal.ZERO);

        // Check if order already has a voucher
        if (!ObjectUtils.isEmpty(orderUpdate.getMemberVoucher())) {
            // Throw error if trying to apply the same voucher
            if (orderUpdate.getMemberVoucher().getId().equals(memberVoucherUpdateRequest.getVoucherId())) {
                throw new BadRequestException("Voucher đã áp dụng cho đơn hàng này");
            }

            // Release current voucher back to available status
            MemberVoucher memberVoucherCurrent = memberVoucherRepository.findByIdAndMemberIdAndStatus(
                            orderUpdate.getMemberVoucher().getId(), member.getId(), VoucherStatus.RESERVED)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher hiện tại hợp lệ với mã: " +
                            orderUpdate.getMemberVoucher().getId() + " cho thành viên: " + member.getId()));

            memberVoucherCurrent.setStatus(VoucherStatus.AVAILABLE);
            memberVoucherCurrent.setUsedDate(null);
            memberVoucherCurrent.setUsageReference(null);
            memberVoucherRepository.save(memberVoucherCurrent);
        }

        // Find and validate the new voucher
        MemberVoucher memberVoucher = memberVoucherRepository.findByIdAndMemberIdAndStatus(
                        memberVoucherUpdateRequest.getVoucherId(), member.getId(), VoucherStatus.AVAILABLE)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy voucher hợp lệ với mã: " +
                        memberVoucherUpdateRequest.getVoucherId() + " cho thành viên: " + member.getId()));

        // Check voucher validity
        Voucher voucher = memberVoucher.getVoucher();
        LocalDateTime now = LocalDateTime.now();

        if (voucher.getValidFrom().isAfter(now) || voucher.getValidTo().isBefore(now)) {
            throw new BadRequestException("Voucher không hợp lệ tại thời điểm này");
        }

        if (!Boolean.TRUE.equals(voucher.getIsActive())) {
            throw new BadRequestException("Voucher không còn kích hoạt");
        }

        // Calculate new discount amount
        BigDecimal newDiscountAmount = BigDecimal.valueOf(voucher.getDiscountAmount());

        // Ensure discount doesn't exceed original total amount
        if (newDiscountAmount.compareTo(originalTotalAmount) > 0) {
            newDiscountAmount = originalTotalAmount;
        }

        // Apply new voucher and update order totals
        orderUpdate.setDiscountAmount(newDiscountAmount);
        orderUpdate.setTotalAmount(originalTotalAmount.subtract(newDiscountAmount));
        orderUpdate.setMemberVoucher(memberVoucher);

        // Mark new voucher as reserved for this order
        memberVoucher.setStatus(VoucherStatus.RESERVED);
        memberVoucher.setUsedDate(now);
        memberVoucher.setUsageReference(orderUpdate.getOrderNumber());
        memberVoucherRepository.save(memberVoucher);

        Order savedOrder = orderRepository.save(orderUpdate);

        OrderResDto orderResDto = orderMapper.toDto(savedOrder);
        return new ResponseDto(orderResDto);
    }

    @Override
    @Transactional
    public ResponseDto processOrderPayment(Long orderId, String voucherCode) {
        // Find the order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->  new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + orderId));

        // Check if order is already paid
        if (PaymentStatus.PAID.equals(order.getPaymentStatus())) {
            return ResponseDto.error(500,"Đơn hàng này đã được thanh toán");
        }

        // Check if order is cancelled
        if (OrderStatus.CANCELLED.equals(order.getStatus())) {
            return ResponseDto.error(500,"Không thể thanh toán cho đơn hàng đã bị hủy");
        }

        // Check if payment is already being processed
        if (PaymentStatus.PROCESSING.equals(order.getPaymentStatus())) {
            return ResponseDto.error(500,"Thanh toán đang được xử lý, vui lòng chờ");
        }

        try {
//            // 1. If voucher code is provided, use it first
//            if (voucherCode != null && !voucherCode.isEmpty()) {
//                membershipClient.useVoucherByCode(voucherCode, order.getOrderNumber());
//                // Re-fetch the order to get the updated total amount with discount
//                order = orderRepository.findById(orderId)
//                        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + orderId));
//            }

            // 2. Process payment through wallet
            PaymentReqDto paymentReqDto = new PaymentReqDto();
            paymentReqDto.setOrderId(orderId);
            paymentReqDto.setDescription("Thanh toán cho đơn hàng: " + order.getOrderNumber());
            paymentReqDto.setTransactionId(UUID.randomUUID().toString());

            // Call wallet service to process payment
            try {
                ResponseEntity<?> walletResponse = walletClient.createPayment(paymentReqDto);
                
                // Check if wallet response body contains error
                if (walletResponse.getBody() instanceof java.util.Map) {
                    @SuppressWarnings("unchecked")
                    java.util.Map<String, Object> responseBody = (java.util.Map<String, Object>) walletResponse.getBody();
                    
                    Object codeObj = responseBody.get("code");
                    if (codeObj instanceof Integer && (Integer) codeObj != 200) {
                        // Payment failed due to wallet service error
                        String errorMessage = (String) responseBody.get("msg");
                        if (errorMessage == null || errorMessage.isEmpty()) {
                            errorMessage = "Lỗi xử lý thanh toán";
                        }
                        return ResponseDto.error(500,errorMessage);
                    }
                }

                // 3. There are two ways order status gets updated:
                // A. Through Kafka event callback (primary method)
                // B. Immediately here as a fallback (in case Kafka event takes time)
                // Note: The updatePaymentStatus method ensures we don't duplicate status changes
                order.setPaymentStatus(PaymentStatus.PROCESSING); // Mark as processing until Kafka confirms
                orderRepository.save(order);

                return new ResponseDto("Đang xử lý thanh toán cho đơn hàng: " + order.getOrderNumber());
            } catch (Exception e) {
                // Specific payment processing error
                log.error(e.getMessage());
                throw new BadRequestException("Lỗi xử lý thanh toán" );
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            // Handle payment failure (general)
            throw new BadRequestException("Thanh toán thất bại" );
        }
    }

    // Helper methods
    private String generateOrderNumber() {
        return LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Helper method to remove voucher from order and restore voucher to available status
     * @param order The order to remove voucher from
     * @return The original total amount before any discounts
     */
    private BigDecimal removeVoucherFromOrder(Order order) {
        // Calculate original total amount before any discounts
        BigDecimal originalTotalAmount = order.getTotalAmount().add(
                order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);

        if (order.getMemberVoucher() != null) {
            MemberVoucher memberVoucher = order.getMemberVoucher();
            
            // Release voucher back to available status
            memberVoucher.setStatus(VoucherStatus.AVAILABLE);
            memberVoucher.setUsedDate(null);
            memberVoucher.setUsageReference(null);
            memberVoucherRepository.save(memberVoucher);

            // Remove voucher from order
            order.setMemberVoucher(null);
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setTotalAmount(originalTotalAmount);
        }

        return originalTotalAmount;
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrdersByStatus(OrderByStatusFilter orderByStatusFilter, Pageable pageable) {
        Page<Order> orders = orderRepository
                .findAll(buildOrderSpecification(orderByStatusFilter), pageable);

        List<OrderResDto> orderResDtos = orderMapper.toDtoList(orders.getContent());
        return new ResponseDto(new GridResDto(orders.getTotalElements(), orderResDtos));
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getUserOrdersByStatus(String statusStr) {
        OrderStatus status = OrderStatus.fromString(statusStr);
        return getUserOrdersByStatus(status);
    }

    @Override
    @Transactional
    public ResponseDto updateOrderStatus(Long id, String statusStr) {
        OrderStatus status = OrderStatus.fromString(statusStr);
        return updateOrderStatus(id, status);
    }

    @Override
    @Transactional
    public ResponseDto updatePaymentStatus(Long id, String paymentStatusStr) {
        try {
            PaymentStatus paymentStatus = PaymentStatus.valueOf(paymentStatusStr.toUpperCase());
            return updatePaymentStatus(id, paymentStatus);
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Trạng thái thanh toán không hợp lệ: " + paymentStatusStr);
        }
    }

    @Override
    @Transactional
    public ResponseDto reorder(Long orderId) {
        // Get current user
        String userId = authenticationFacade.getCurrentUser().getId();
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        // Find the original order
        Order originalOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với mã: " + orderId));

        // Check if the original order belongs to the current user
        if (!originalOrder.getMember().getId().equals(member.getId())) {
            throw new BadRequestException("Bạn không có quyền đặt lại đơn hàng này");
        }

        // Clear the current cart first
        //cartService.clearCart();

        // Add all items from the original order to the cart
        for (OrderItem originalItem : originalOrder.getItems()) {
            CartItemReqDto cartItemReqDto = new CartItemReqDto();
            cartItemReqDto.setProductId(originalItem.getProduct().getId());
            cartItemReqDto.setQuantity(originalItem.getQuantity());
            cartItemReqDto.setSpecialInstructions(originalItem.getSpecialInstructions());
            
            // Copy selected options if they exist
            if (originalItem.getSelectedOptions() != null && !originalItem.getSelectedOptions().isEmpty()) {
                cartItemReqDto.setSelectedOptions(new ArrayList<>(originalItem.getSelectedOptions()));
            }

            // Add item to cart
            cartService.addItemToCart(cartItemReqDto);
        }

        return new ResponseDto("Đã thêm tất cả sản phẩm từ đơn hàng " + originalOrder.getOrderNumber() + " vào giỏ hàng");
    }

    @Override
    @Transactional
    public ResponseDto removeVoucherFromOrder(Long orderId) {
        String userId = authenticationFacade.getCurrentUser().getId();

        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thành viên với userId: " + userId));

        // Find order
        Order order = orderRepository
                .findByIdAndMemberIdAndStatusAndPaymentStatus(
                        orderId, member.getId(), OrderStatus.PENDING, PaymentStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với id " + orderId + " hoặc trạng thái đơn hàng không đúng"));

        // Check if order has a voucher
        if (ObjectUtils.isEmpty(order.getMemberVoucher())) {
            throw new BadRequestException("Đơn hàng này không có voucher để xóa");
        }

        // Remove voucher using helper method
        removeVoucherFromOrder(order);

        // Save order
        Order savedOrder = orderRepository.save(order);

        OrderResDto orderResDto = orderMapper.toDto(savedOrder);
        return new ResponseDto(orderResDto);
    }

    private static Specification<Order> buildOrderSpecification(OrderByStatusFilter filter) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getStatuses() != null && !filter.getStatuses().isEmpty()) {
                predicates.add(root.get("status").in(filter.getStatuses()));
            }

            if (filter.getOrderCode() != null && !filter.getOrderCode().isEmpty()) {
                predicates.add(criteriaBuilder.like(root.get("orderNumber"), "%" + filter.getOrderCode() + "%"));
            }

            if (filter.getStoreId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("store").get("id"), filter.getStoreId()));
            }

            if (query != null && query.getResultType() == Order.class) {
                if (!ObjectUtils.isEmpty(filter.getStatuses())
                        && filter.getStatuses().contains(OrderStatus.PROCESSING)) {
                    query.orderBy(criteriaBuilder.desc(root.get("updatedDate")));
                    query.orderBy(criteriaBuilder.desc(root.get("status")));
                }

                if (!ObjectUtils.isEmpty(filter.getStatuses())
                        && filter.getStatuses().contains(OrderStatus.PENDING)) {
                    query.orderBy(criteriaBuilder.desc(root.get("createdDate"))); // sắp theo createdDate giảm dần
                }

                if (!ObjectUtils.isEmpty(filter.getStatuses()) && filter.getStatuses().contains(OrderStatus.COMPLETED)) {
                    query.orderBy(criteriaBuilder.asc(root.get("updatedDate")));
                    query.orderBy(criteriaBuilder.desc(root.get("status")));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getOrderStatistics() {
        // Get order statistics
        Long totalOrders = orderRepository.count();
        Long totalProducts = productRepository.count();
        Long pendingOrders = orderRepository.countByStatus(OrderStatus.PENDING);
        Long processingOrders = orderRepository.countByStatus(OrderStatus.PROCESSING);
        Long completedOrders = orderRepository.countByStatus(OrderStatus.COMPLETED);
        Long cancelledOrders = orderRepository.countByStatus(OrderStatus.CANCELLED);

        // Get user statistics from user service
        ResponseEntity<ResponseDto> userStatsResponse = userClient.getStatistics();
        UserStatisticsDto userStatistics = null;
        if (userStatsResponse != null && userStatsResponse.getBody() != null && userStatsResponse.getBody().getData() != null) {
            Map<String, Object> data = (Map<String, Object>) userStatsResponse.getBody().getData();
            userStatistics = new UserStatisticsDto(
                ((Number) data.get("totalCustomers")).longValue(),
                ((Number) data.get("totalActiveCustomers")).longValue(),
                ((Number) data.get("totalNewCustomersToday")).longValue()
            );
        }

        OrderStatisticsDto statistics = new OrderStatisticsDto(
            totalOrders,
            totalProducts,
            pendingOrders,
            processingOrders,
            completedOrders,
            cancelledOrders,
            userStatistics
        );

        return new ResponseDto(statistics);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getDailySalesTotals(LocalDate startDate, LocalDate endDate) {
        List<Object[]> results = orderRepository.findDailySalesTotals(startDate, endDate);
        
        List<DailySalesDto> dailySales = new ArrayList<>();
        for (Object[] result : results) {
            LocalDate date = (LocalDate) result[0];
            BigDecimal totalAmount = (BigDecimal) result[1];
            dailySales.add(new DailySalesDto(date, totalAmount));
        }
        
        return new ResponseDto(dailySales);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getMonthlySalesTotals(LocalDateTime startDate, LocalDateTime endDate) {
        List<Object[]> results = orderRepository.findMonthlySalesTotals(startDate, endDate);
        
        List<MonthlySalesDto> monthlySales = new ArrayList<>();
        for (Object[] result : results) {
            Integer year = (Integer) result[0];
            Integer month = (Integer) result[1];
            BigDecimal totalAmount = (BigDecimal) result[2];
            monthlySales.add(new MonthlySalesDto(year, month, totalAmount));
        }
        
        return new ResponseDto(monthlySales);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getYearToDateSalesTotal() {
        LocalDateTime now = LocalDateTime.now();
        
        // Tính từ đầu năm (1 tháng 1) đến cuối tháng hiện tại
        LocalDateTime startOfYear = LocalDateTime.of(now.getYear(), 1, 1, 0, 0, 0);
        LocalDateTime endOfCurrentMonth = LocalDateTime.of(now.getYear(), now.getMonthValue(), 
                now.toLocalDate().lengthOfMonth(), 23, 59, 59);
        
        BigDecimal totalAmount = orderRepository.findYearToDateSalesTotal(startOfYear, endOfCurrentMonth);
        
        // Nếu không có doanh thu, trả về 0
        if (totalAmount == null) {
            totalAmount = BigDecimal.ZERO;
        }
        
        YearToDateSalesDto yearToDateSales = new YearToDateSalesDto(
                now.getYear(),
                now.getMonthValue(),
                totalAmount,
                String.format("Tổng doanh thu từ tháng 1/%d đến tháng %d/%d", 
                        now.getYear(), now.getMonthValue(), now.getYear())
        );
        
        return new ResponseDto(yearToDateSales);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto getMonthlyChartData() {
        LocalDateTime now = LocalDateTime.now();
        Integer currentYear = now.getYear();
        Integer currentMonth = now.getMonthValue();
        
        // Lấy dữ liệu doanh thu theo tháng từ database
        List<Object[]> results = orderRepository.findMonthlyChartData(currentYear, currentMonth);
        
        // Tạo danh sách tên tháng
        String[] monthNames = {
            "Tháng 1", "Tháng 2", "Tháng 3", "Tháng 4", "Tháng 5", "Tháng 6",
            "Tháng 7", "Tháng 8", "Tháng 9", "Tháng 10", "Tháng 11", "Tháng 12"
        };
        
        // Tạo map để lưu dữ liệu theo tháng
        Map<Integer, BigDecimal> monthlyAmounts = new HashMap<>();
        for (Object[] result : results) {
            Integer month = (Integer) result[0];
            BigDecimal amount = (BigDecimal) result[1];
            monthlyAmounts.put(month, amount);
        }
        
        // Tạo danh sách data points từ tháng 1 đến tháng hiện tại
        List<MonthlyChartDataDto.MonthlyDataPoint> monthlyData = new ArrayList<>();
        BigDecimal totalYearToDate = BigDecimal.ZERO;
        
        for (int month = 1; month <= currentMonth; month++) {
            BigDecimal amount = monthlyAmounts.getOrDefault(month, BigDecimal.ZERO);
            monthlyData.add(new MonthlyChartDataDto.MonthlyDataPoint(
                month, 
                monthNames[month - 1], 
                amount
            ));
            totalYearToDate = totalYearToDate.add(amount);
        }
        
        MonthlyChartDataDto chartData = new MonthlyChartDataDto(
            currentYear,
            currentMonth,
            monthlyData,
            totalYearToDate
        );
        
        return new ResponseDto(chartData);
    }
} 