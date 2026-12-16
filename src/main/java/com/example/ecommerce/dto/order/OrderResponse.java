package com.example.ecommerce.dto.order;

import java.time.LocalDateTime;
import java.util.List;

import com.example.ecommerce.domain.Order;

public record OrderResponse(
	Long orderId,
	String status,
	int totalPrice,
	LocalDateTime orderedAt,
	List<OrderItemResponse> items
) {
	public static OrderResponse from(Order order) {
		List<OrderItemResponse> items = order.getOrderItems().stream()
			.map(OrderItemResponse::from)
			.toList();
		return new OrderResponse(
			order.getId(),
			order.getStatus().name(),
			order.getTotalPrice(),
			order.getCreatedAt(),
			items
		);
	}
}
