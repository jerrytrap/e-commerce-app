package com.example.ecommerce.wishlist.dto

import com.example.ecommerce.wishlist.Wishlist
import java.time.LocalDateTime

data class WishlistResponse(
    val wishlistId: Long,
    val productId: Long,
    val productName: String,
    val price: Int,
    val createdAt: LocalDateTime?,
) {
    companion object {
        @JvmStatic
        fun from(wishlist: Wishlist): WishlistResponse =
            WishlistResponse(
                wishlist.id,
                wishlist.product.id,
                wishlist.product.name,
                wishlist.product.price,
                wishlist.createdAt,
            )
    }
}
