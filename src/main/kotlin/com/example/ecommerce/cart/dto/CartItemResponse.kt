package com.example.ecommerce.cart.dto

import com.example.ecommerce.cart.CartItem

data class CartItemResponse(
    val cartItemId: Long,
    val productId: Long,
    val productName: String,
    val price: Int,
    val quantity: Int,
    val itemTotalPrice: Int,
) {
    companion object {
        @JvmStatic
        fun from(cartItem: CartItem): CartItemResponse =
            CartItemResponse(
                cartItem.id,
                cartItem.product.id,
                cartItem.product.name,
                cartItem.product.price,
                cartItem.quantity,
                cartItem.product.price * cartItem.quantity,
            )
    }
}
