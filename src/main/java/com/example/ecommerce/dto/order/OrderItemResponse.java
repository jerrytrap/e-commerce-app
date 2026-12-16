package com.example.ecommerce.dto.order;

import com.example.ecommerce.domain.OrderItem;

public record OrderItemResponse(
	Long productId,
	String productName,
	int orderPrice,
	int quantity,
	int itemTotalPrice
) {
	public static OrderItemResponse from(OrderItem orderItem) {
		return new OrderItemResponse(
			orderItem.getProduct().getId(),
			orderItem.getProduct().getName(),
			orderItem.getOrderPrice(),
			orderItem.getQuantity(),
			orderItem.getTotalPrice()
		);
	}
}
