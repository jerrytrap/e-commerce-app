package com.example.ecommerce.wishlist

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional

interface WishlistRepository : JpaRepository<Wishlist, Long> {
    @Query(
        "SELECT w FROM Wishlist w JOIN FETCH w.product WHERE w.member.id = :memberId " +
            "ORDER BY w.createdAt DESC",
    )
    fun findAllByMemberIdWithProduct(
        @Param("memberId") memberId: Long,
    ): List<Wishlist>

    fun existsByMemberIdAndProductId(
        memberId: Long,
        productId: Long,
    ): Boolean

    fun findByMemberIdAndProductId(
        memberId: Long,
        productId: Long,
    ): Optional<Wishlist>
}
