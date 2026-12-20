package com.example.ecommerce.order.dto

import com.example.ecommerce.order.Order
import java.time.LocalDateTime

data class OrderResponse(
    val orderId: Long,
    val status: String,
    val totalPrice: Int,
    val orderedAt: LocalDateTime?,
    val items: List<OrderItemResponse>,
) {
    companion object {
        @JvmStatic
        fun from(order: Order): OrderResponse {
            val items = order.orderItems.map(OrderItemResponse::from)
            return OrderResponse(order.id, order.status.name, order.totalPrice, order.createdAt, items)
        }
    }
}
