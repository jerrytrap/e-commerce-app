package com.example.ecommerce.order

import com.example.ecommerce.common.BaseTimeEntity
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToMany
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
@Table(name = "orders")
class Order private constructor(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    val member: Member,
    @OneToMany(mappedBy = "order", cascade = [CascadeType.ALL], orphanRemoval = true)
    val orderItems: MutableList<OrderItem>,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
        protected set

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    var status: OrderStatus = OrderStatus.ORDERED
        protected set

    var totalPrice: Int = 0
        protected set

    init {
        totalPrice = orderItems.sumOf { it.totalPrice }
        orderItems.forEach { it.assignOrder(this) }
    }

    fun cancel() {
        if (this.status == OrderStatus.CANCELED) {
            throw BusinessException(ErrorCode.ORDER_ALREADY_CANCELED)
        }
        if (this.status != OrderStatus.ORDERED) {
            throw BusinessException(ErrorCode.INVALID_ORDER_STATUS)
        }
        this.status = OrderStatus.CANCELED
        orderItems.forEach { it.product.increaseStock(it.quantity) }
    }

    fun markAsPaid() {
        if (this.status != OrderStatus.ORDERED) {
            throw BusinessException(ErrorCode.INVALID_ORDER_STATUS)
        }
        this.status = OrderStatus.PAID
    }

    fun progressShipping() {
        this.status =
            when (this.status) {
                OrderStatus.PAID -> OrderStatus.SHIPPED
                OrderStatus.SHIPPED -> OrderStatus.IN_DELIVERY
                OrderStatus.IN_DELIVERY -> OrderStatus.DELIVERED
                else -> throw BusinessException(ErrorCode.INVALID_ORDER_STATUS)
            }
    }

    companion object {
        @JvmStatic
        fun createOrder(
            member: Member,
            orderItems: List<OrderItem>,
        ): Order = Order(member, orderItems.toMutableList())
    }
}
