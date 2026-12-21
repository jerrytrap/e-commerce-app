package com.example.ecommerce.address

import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface AddressRepository : JpaRepository<Address, Long> {
    fun findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(memberId: Long): List<Address>

    fun findByIdAndMemberId(
        id: Long,
        memberId: Long,
    ): Optional<Address>

    fun findByMemberIdAndIsDefaultTrue(memberId: Long): Optional<Address>

    fun existsByMemberId(memberId: Long): Boolean
}
