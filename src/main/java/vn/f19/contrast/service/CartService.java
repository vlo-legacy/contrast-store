package vn.f19.contrast.service;

import vn.f19.contrast.dto.req.CartItemReqDto;
import vn.f19.contrast.dto.res.CartResDto;

public interface CartService {
    CartResDto getCartByMemberId(Long memberId);
    CartResDto addItemToCart(Long memberId, CartItemReqDto cartItemReqDto);
    CartResDto updateCartItem(Long memberId, Long itemId, CartItemReqDto cartItemReqDto);
    CartResDto removeItemFromCart(Long memberId, Long itemId);
    void clearCart(Long memberId);
} 