package com.example.ecommerce.product.dto

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class ProductRequest(
    @field:NotBlank(message = "상품명은 필수입니다.")
    val name: String?,
    val description: String?,
    @field:NotNull(message = "가격은 필수입니다.")
    @field:Min(value = 0, message = "가격은 0 이상이어야 합니다.")
    val price: Int?,
    @field:NotNull(message = "재고는 필수입니다.")
    @field:Min(value = 0, message = "재고는 0 이상이어야 합니다.")
    val stock: Int?,
    @field:NotNull(message = "카테고리는 필수입니다.")
    val categoryId: Long?,
)
