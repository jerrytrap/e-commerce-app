package com.example.ecommerce.product.dto;

import com.example.ecommerce.product.Product;
import java.time.LocalDateTime;

public record ProductResponse(
    Long id,
    String name,
    String description,
    int price,
    int stock,
    Long categoryId,
    String categoryName,
    LocalDateTime createdAt) {
  public static ProductResponse from(Product product) {
    return new ProductResponse(
        product.getId(),
        product.getName(),
        product.getDescription(),
        product.getPrice(),
        product.getStock(),
        product.getCategory().getId(),
        product.getCategory().getName(),
        product.getCreatedAt());
  }
}
