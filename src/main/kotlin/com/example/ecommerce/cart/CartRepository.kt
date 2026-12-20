package com.example.ecommerce.cart

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface CartRepository : JpaRepository<Cart, Long> {
    fun findByMemberId(memberId: Long): Optional<Cart>
}
