package com.example.ecommerce.cart.dto

import com.example.ecommerce.cart.Cart

data class CartResponse(
    val cartId: Long,
    val items: List<CartItemResponse>,
    val totalPrice: Int,
) {
    companion object {
        @JvmStatic
        fun from(cart: Cart): CartResponse {
            val items = cart.cartItems.map(CartItemResponse::from)
            val totalPrice = items.sumOf { it.itemTotalPrice }
            return CartResponse(cart.id, items, totalPrice)
        }
    }
}
