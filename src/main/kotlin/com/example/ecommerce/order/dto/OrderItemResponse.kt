package com.example.ecommerce.order.dto

import com.example.ecommerce.order.OrderItem

data class OrderItemResponse(
    val productId: Long,
    val productName: String,
    val orderPrice: Int,
    val quantity: Int,
    val itemTotalPrice: Int,
) {
    companion object {
        @JvmStatic
        fun from(orderItem: OrderItem): OrderItemResponse =
            OrderItemResponse(
                orderItem.product.id,
                orderItem.product.name,
                orderItem.orderPrice,
                orderItem.quantity,
                orderItem.totalPrice,
            )
    }
}
