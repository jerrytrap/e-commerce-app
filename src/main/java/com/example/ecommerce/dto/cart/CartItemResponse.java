package com.example.ecommerce.dto.cart;

import com.example.ecommerce.domain.CartItem;

public record CartItemResponse(
	Long cartItemId,
	Long productId,
	String productName,
	int price,
	int quantity,
	int itemTotalPrice
) {
	public static CartItemResponse from(CartItem cartItem) {
		return new CartItemResponse(
			cartItem.getId(),
			cartItem.getProduct().getId(),
			cartItem.getProduct().getName(),
			cartItem.getProduct().getPrice(),
			cartItem.getQuantity(),
			cartItem.getProduct().getPrice() * cartItem.getQuantity()
		);
	}
}
