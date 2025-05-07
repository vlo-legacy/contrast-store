package vn.f19.contrast.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.f19.contrast.constant.VoucherStatus;
import vn.f19.contrast.dto.req.CartCheckoutReqDto;
import vn.f19.contrast.dto.req.CartItemReqDto;
import vn.f19.contrast.dto.req.ProductOptionCartReqDto;
import vn.f19.contrast.dto.res.CartItemResDto;
import vn.f19.contrast.dto.res.CartResDto;
import vn.f19.contrast.dto.res.ProductOptionResDto;
import vn.f19.contrast.dto.res.ResponseDto;
import vn.f19.contrast.entity.*;
import vn.f19.contrast.exception.ResourceNotFoundException;
import vn.f19.contrast.mapper.CartMapper;
import vn.f19.contrast.repository.*;
import vn.f19.contrast.service.CartService;
import vn.f19.contrast.service.IAuthenticationFacade;
import vn.f19.contrast.mapper.ProductOptionMapper;
import vn.f19.contrast.mapper.CartOptionItemMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final ProductOptionRepository productOptionRepository;
    private final CartOptionItemRepository cartOptionItemRepository;
    private final ProductOptionMapper productOptionMapper;
    private final CartMapper cartMapper;
    private final CartOptionItemMapper cartOptionItemMapper;
    private final IAuthenticationFacade authenticationFacade;
    private final MemberVoucherRepository memberVoucherRepository;

    @Override
    @Transactional()
    public ResponseDto getCart() {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart or create new one if not exists
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseGet(() -> createNewCart(member.getId()));
        
        return new ResponseDto(cartMapper.toDto(cart));
    }

    @Override
    @Transactional
    public ResponseDto addItemToCart(CartItemReqDto cartItemReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Verify product exists
        Product product = productRepository.findById(cartItemReqDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + cartItemReqDto.getProductId()));
        
        // Get cart or create new one if not exists
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseGet(() -> createNewCart(member.getId()));
        
        // Check if item already exists in cart
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    return newItem;
                });
        
        // Update item fields
        cartItem.setQuantity(cartItemReqDto.getQuantity());
        
        // Get product price (applying discount if applicable)
        BigDecimal unitPrice = Boolean.TRUE.equals(product.getIsDiscounted()) && product.getDiscountedPrice() != null
                ? product.getDiscountedPrice()
                : product.getPrice();
        
        cartItem.setUnitPrice(unitPrice);
        cartItem.setSpecialInstructions(cartItemReqDto.getSpecialInstructions());
        
        // Process selected options
        BigDecimal optionsPrice = BigDecimal.ZERO;
        if (cartItemReqDto.getSelectedOptions() != null && !cartItemReqDto.getSelectedOptions().isEmpty()) {
            cartItem.setSelectedOptions(cartItemReqDto.getSelectedOptions());
            
            // Calculate additional price from options
            for (Long optionId : cartItemReqDto.getSelectedOptions()) {
                ProductOption option = productOptionRepository.findById(optionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Product option not found with id: " + optionId));
                
                optionsPrice = optionsPrice.add(option.getAdditionalPrice());
            }
        }
        
        // Calculate total price for this item
        BigDecimal itemTotal = unitPrice.add(optionsPrice).multiply(BigDecimal.valueOf(cartItemReqDto.getQuantity()));
        cartItem.setTotalPrice(itemTotal);
        
        // Add to cart if new item
        if (cartItem.getId() == null) {
            cart.addItem(cartItem);
        }
        
        // Save cart and update total
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        
        return new ResponseDto(cartMapper.toDto(savedCart));
    }

    @Override
    @Transactional
    public ResponseDto updateCartItem(Long itemId, CartItemReqDto cartItemReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for member with id: " + member.getId()));
        
        // Find cart item
        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));
        
        // Verify product exists
        Product product = productRepository.findById(cartItemReqDto.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + cartItemReqDto.getProductId()));
        
        // Update item fields
        cartItem.setProduct(product);
        cartItem.setQuantity(cartItemReqDto.getQuantity());
        
        // Get product price (applying discount if applicable)
        BigDecimal unitPrice = Boolean.TRUE.equals(product.getIsDiscounted()) && product.getDiscountedPrice() != null
                ? product.getDiscountedPrice()
                : product.getPrice();
        
        cartItem.setUnitPrice(unitPrice);
        cartItem.setSpecialInstructions(cartItemReqDto.getSpecialInstructions());
        
        // Process selected options
        BigDecimal optionsPrice = BigDecimal.ZERO;
        if (cartItemReqDto.getSelectedOptions() != null && !cartItemReqDto.getSelectedOptions().isEmpty()) {
            cartItem.setSelectedOptions(cartItemReqDto.getSelectedOptions());
            
            // Calculate additional price from options
            for (Long optionId : cartItemReqDto.getSelectedOptions()) {
                ProductOption option = productOptionRepository.findById(optionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Product option not found with id: " + optionId));
                
                optionsPrice = optionsPrice.add(option.getAdditionalPrice());
            }
        } else {
            cartItem.setSelectedOptions(new ArrayList<>());
        }
        
        // Calculate total price for this item
        BigDecimal itemTotal = unitPrice.add(optionsPrice).multiply(BigDecimal.valueOf(cartItemReqDto.getQuantity()));
        cartItem.setTotalPrice(itemTotal);
        
        // Save cart and update total
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        
        return new ResponseDto(cartMapper.toDto(savedCart));
    }

    @Override
    @Transactional
    public ResponseDto removeItemFromCart(Long itemId) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for member with id: " + member.getId()));
        
        // Find cart item
        CartItem cartItem = cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + itemId));
        
        // Remove item from cart
        cart.removeItem(cartItem);
        
        // Save cart and update total
        Cart savedCart = cartRepository.save(cart);
        
        return new ResponseDto(cartMapper.toDto(savedCart));
    }

    @Override
    @Transactional
    public ResponseDto clearCart() {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElse(null);
        
        // If cart exists, clear it
        if (cart != null) {
            cart.getItems().clear();
            cart.getOptionItems().clear();
            cart.setTotalAmount(BigDecimal.ZERO);
            cartRepository.save(cart);
        }
        
        return new ResponseDto("Giỏ hàng đã được xóa thành công");
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseDto checkoutCart(CartCheckoutReqDto checkoutReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for member with id: " + member.getId()));
        
        // Check if cart is empty
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new ResourceNotFoundException("Giỏ hàng trống, không thể tính toán thanh toán");
        }
        
        // Calculate total amount from cart items
        BigDecimal totalAmount = cart.getTotalAmount();
        
        // Create checkout result
        Map<String, Object> checkoutResult = new HashMap<>();
        checkoutResult.put("cart", cartMapper.toDto(cart));
        checkoutResult.put("subtotal", totalAmount);
        
        // Process voucher if provided
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        if (checkoutReqDto.getMemberVoucherId() != null) {
            // Find the voucher and verify it exists and is available for this member
            MemberVoucher memberVoucher = memberVoucherRepository.findByIdAndMemberIdAndStatus(
                    checkoutReqDto.getMemberVoucherId(), 
                    member.getId(), 
                    VoucherStatus.AVAILABLE)
                    .orElseThrow(() -> new ResourceNotFoundException("Valid voucher not found with id: " + 
                            checkoutReqDto.getMemberVoucherId() + " for member: " + member.getId()));
            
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
            discountAmount = BigDecimal.valueOf(voucher.getDiscountAmount());
            
            // Ensure discount doesn't exceed total
            if (discountAmount.compareTo(totalAmount) > 0) {
                discountAmount = totalAmount;
            }
            
            // Add voucher info to result
            BigDecimal finalDiscountAmount = discountAmount;
            checkoutResult.put("voucher", new HashMap<String, Object>() {{
                put("id", memberVoucher.getId());
                put("code", memberVoucher.getCode());
                put("discountAmount", finalDiscountAmount);
            }});
        }
        
        checkoutResult.put("discountAmount", discountAmount);
        checkoutResult.put("finalTotal", totalAmount.subtract(discountAmount));
        
        return new ResponseDto(checkoutResult);
    }

    @Override
    @Transactional
    public ResponseDto addOptionToCart(ProductOptionCartReqDto productOptionCartReqDto) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Verify product option exists
        ProductOption productOption = productOptionRepository.findById(productOptionCartReqDto.getOptionId())
                .orElseThrow(() -> new ResourceNotFoundException("Product option not found with id: " + productOptionCartReqDto.getOptionId()));
        
        // Get cart or create new one if not exists
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseGet(() -> createNewCart(member.getId()));
        
        // Check if option item already exists in cart
        CartOptionItem cartOptionItem = cartOptionItemRepository.findByCartIdAndProductOptionId(cart.getId(), productOption.getId())
                .orElseGet(() -> {
                    CartOptionItem newItem = new CartOptionItem();
                    newItem.setCart(cart);
                    newItem.setProductOption(productOption);
                    return newItem;
                });
        
        // Update item fields
        cartOptionItem.setQuantity(productOptionCartReqDto.getQuantity());
        
        // Get product option price
        BigDecimal unitPrice = productOption.getAdditionalPrice();
        
        cartOptionItem.setUnitPrice(unitPrice);
        cartOptionItem.setSpecialInstructions(productOptionCartReqDto.getSpecialInstructions());
        
        // Calculate total price for this item
        BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(productOptionCartReqDto.getQuantity()));
        cartOptionItem.setTotalPrice(itemTotal);
        
        // Add to cart if new item
        if (cartOptionItem.getId() == null) {
            cart.addOptionItem(cartOptionItem);
        }
        
        // Save cart and update total
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        
        return new ResponseDto(cartMapper.toDto(savedCart));
    }

    @Override
    @Transactional
    public ResponseDto removeOptionItemFromCart(Long optionItemId) {
        String userId = authenticationFacade.getCurrentUser().getId();
        // Find member by userId
        Member member = memberRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with userId: " + userId));
        
        // Get cart
        Cart cart = cartRepository.findByMemberId(member.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for member with id: " + member.getId()));
        
        // Find option item
        CartOptionItem cartOptionItem = cart.getOptionItems().stream()
                .filter(item -> item.getId().equals(optionItemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart option item not found with id: " + optionItemId));
        
        // Remove option item from cart
        cart.removeOptionItem(cartOptionItem);
        
        // Save cart and update total
        Cart savedCart = cartRepository.save(cart);
        
        return new ResponseDto(cartMapper.toDto(savedCart));
    }

    // Helper method to create a new cart for a member
    private Cart createNewCart(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id: " + memberId));
        
        Cart cart = new Cart();
        cart.setMember(member);
        cart.setTotalAmount(BigDecimal.ZERO);
        
        return cartRepository.save(cart);
    }
} 