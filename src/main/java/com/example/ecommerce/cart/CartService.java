package com.example.ecommerce.cart;

import com.example.ecommerce.cart.dto.CartItemAddRequest;
import com.example.ecommerce.cart.dto.CartResponse;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CartService {

  private final CartRepository cartRepository;
  private final CartItemRepository cartItemRepository;
  private final ProductService productService;

  public CartResponse getCart(Long memberId) {
    return CartResponse.from(findCartByMemberId(memberId));
  }

  @Transactional
  public CartResponse addItem(Long memberId, CartItemAddRequest request) {
    Cart cart = findCartByMemberId(memberId);
    Product product = productService.findProduct(request.productId());
    cart.addItem(product, request.quantity());
    return CartResponse.from(cart);
  }

  @Transactional
  public CartResponse updateItemQuantity(Long memberId, Long cartItemId, int quantity) {
    CartItem cartItem = findOwnedCartItem(memberId, cartItemId);
    cartItem.changeQuantity(quantity);
    return CartResponse.from(cartItem.getCart());
  }

  @Transactional
  public void removeItem(Long memberId, Long cartItemId) {
    CartItem cartItem = findOwnedCartItem(memberId, cartItemId);
    cartItem.getCart().removeItem(cartItem);
  }

  private CartItem findOwnedCartItem(Long memberId, Long cartItemId) {
    CartItem cartItem =
        cartItemRepository
            .findById(cartItemId)
            .orElseThrow(() -> new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND));

    if (!cartItem.getCart().getMember().getId().equals(memberId)) {
      throw new BusinessException(ErrorCode.ACCESS_DENIED);
    }
    return cartItem;
  }

  private Cart findCartByMemberId(Long memberId) {
    return cartRepository
        .findByMemberId(memberId)
        .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
  }
}
