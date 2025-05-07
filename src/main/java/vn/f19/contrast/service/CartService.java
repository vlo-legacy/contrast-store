package vn.f19.contrast.service;

import vn.f19.contrast.dto.req.CartCheckoutReqDto;
import vn.f19.contrast.dto.req.CartItemReqDto;
import vn.f19.contrast.dto.req.ProductOptionCartReqDto;
import vn.f19.contrast.dto.res.CartResDto;
import vn.f19.contrast.dto.res.ResponseDto;

public interface CartService {
    ResponseDto getCart();
    ResponseDto addItemToCart(CartItemReqDto cartItemReqDto);
    ResponseDto addOptionToCart(ProductOptionCartReqDto productOptionCartReqDto);
    ResponseDto updateCartItem(Long itemId, CartItemReqDto cartItemReqDto);
    ResponseDto removeItemFromCart(Long itemId);
    ResponseDto removeOptionItemFromCart(Long optionItemId);
    ResponseDto clearCart();
    ResponseDto checkoutCart(CartCheckoutReqDto checkoutReqDto);
} 