package com.example.ecommerce.payment

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface PaymentRepository : JpaRepository<Payment, Long> {
    fun findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
        orderId: Long,
        status: PaymentStatus,
    ): Optional<Payment>
}
