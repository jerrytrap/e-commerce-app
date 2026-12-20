package com.example.ecommerce.product

import com.example.ecommerce.category.Category
import com.example.ecommerce.common.BaseTimeEntity
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Lob
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "product")
class Product(
    name: String,
    description: String?,
    price: Int,
    stock: Int,
    category: Category,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
        protected set

    @Column(nullable = false)
    var name: String = name
        protected set

    @Lob
    var description: String? = description
        protected set

    @Column(nullable = false)
    var price: Int = price
        protected set

    @Column(nullable = false)
    var stock: Int = stock
        protected set

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    var category: Category = category
        protected set

    fun update(
        name: String,
        description: String?,
        price: Int,
        stock: Int,
        category: Category,
    ) {
        this.name = name
        this.description = description
        this.price = price
        this.stock = stock
        this.category = category
    }

    fun decreaseStock(quantity: Int) {
        if (this.stock < quantity) {
            throw BusinessException(ErrorCode.OUT_OF_STOCK, "재고가 부족합니다. 상품: $name")
        }
        this.stock -= quantity
    }

    fun increaseStock(quantity: Int) {
        this.stock += quantity
    }
}
