package com.example.ecommerce.member

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface MemberRepository : JpaRepository<Member, Long> {
    fun findByEmail(email: String): Optional<Member>

    fun existsByEmail(email: String): Boolean
}
