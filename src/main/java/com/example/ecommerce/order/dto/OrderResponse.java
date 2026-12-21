package com.example.ecommerce.order.dto;

import com.example.ecommerce.order.Order;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long orderId,
    String status,
    int totalPrice,
    LocalDateTime orderedAt,
    String recipientName,
    String phone,
    String zipCode,
    String address1,
    String address2,
    List<OrderItemResponse> items) {
  public static OrderResponse from(Order order) {
    List<OrderItemResponse> items =
        order.getOrderItems().stream().map(OrderItemResponse::from).toList();
    return new OrderResponse(
        order.getId(),
        order.getStatus().name(),
        order.getTotalPrice(),
        order.getCreatedAt(),
        order.getRecipientName(),
        order.getPhone(),
        order.getZipCode(),
        order.getAddress1(),
        order.getAddress2(),
        items);
  }
}
