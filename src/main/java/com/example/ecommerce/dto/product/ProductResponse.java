package com.example.ecommerce.dto.product;

import java.time.LocalDateTime;

import com.example.ecommerce.domain.Product;

public record ProductResponse(
	Long id,
	String name,
	String description,
	int price,
	int stock,
	LocalDateTime createdAt
) {
	public static ProductResponse from(Product product) {
		return new ProductResponse(
			product.getId(),
			product.getName(),
			product.getDescription(),
			product.getPrice(),
			product.getStock(),
			product.getCreatedAt()
		);
	}
}
