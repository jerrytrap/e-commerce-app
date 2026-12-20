package com.example.ecommerce.product.dto

import com.example.ecommerce.product.Product
import java.time.LocalDateTime

data class ProductResponse(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Int,
    val stock: Int,
    val categoryId: Long,
    val categoryName: String,
    val createdAt: LocalDateTime?,
) {
    companion object {
        @JvmStatic
        fun from(product: Product): ProductResponse =
            ProductResponse(
                product.id,
                product.name,
                product.description,
                product.price,
                product.stock,
                product.category.id,
                product.category.name,
                product.createdAt,
            )
    }
}
