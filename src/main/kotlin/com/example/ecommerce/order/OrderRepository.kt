package com.example.ecommerce.order

import org.springframework.data.jpa.repository.JpaRepository

interface OrderRepository : JpaRepository<Order, Long> {
    fun findByMemberIdOrderByCreatedAtDesc(memberId: Long): List<Order>
}
