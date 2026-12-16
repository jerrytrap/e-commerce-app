package com.example.ecommerce.dto.cart;

import java.util.List;

import com.example.ecommerce.domain.Cart;

public record CartResponse(
	Long cartId,
	List<CartItemResponse> items,
	int totalPrice
) {
	public static CartResponse from(Cart cart) {
		List<CartItemResponse> items = cart.getCartItems().stream()
			.map(CartItemResponse::from)
			.toList();
		int totalPrice = items.stream()
			.mapToInt(CartItemResponse::itemTotalPrice)
			.sum();
		return new CartResponse(cart.getId(), items, totalPrice);
	}
}
