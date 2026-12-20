package com.example.ecommerce.payment

import com.example.ecommerce.common.BaseTimeEntity
import com.example.ecommerce.order.Order
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.LocalDateTime

@Entity
@Table(name = "payment")
class Payment(
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    val order: Order,
    @Column(nullable = false)
    val tid: String,
    @Column(nullable = false)
    val amount: Int,
    @Column(nullable = false)
    val callbackToken: String,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
        protected set

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    var status: PaymentStatus = PaymentStatus.READY
        protected set

    var approvedAt: LocalDateTime? = null
        protected set

    fun approve() {
        this.status = PaymentStatus.APPROVED
        this.approvedAt = LocalDateTime.now()
    }

    fun fail() {
        this.status = PaymentStatus.FAILED
    }

    fun cancel() {
        this.status = PaymentStatus.CANCELED
    }
}
