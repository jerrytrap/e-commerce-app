package com.example.ecommerce.product

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param

interface ProductRepository : JpaRepository<Product, Long> {
    @Query(
        value =
            "SELECT p FROM Product p " +
                "JOIN FETCH p.category " +
                "WHERE (:categoryId IS NULL OR p.category.id = :categoryId) " +
                "AND (:keyword IS NULL OR p.name LIKE CONCAT('%', :keyword, '%'))",
        countQuery =
            "SELECT COUNT(p) FROM Product p " +
                "WHERE (:categoryId IS NULL OR p.category.id = :categoryId) " +
                "AND (:keyword IS NULL OR p.name LIKE CONCAT('%', :keyword, '%'))",
    )
    fun search(
        @Param("categoryId") categoryId: Long?,
        @Param("keyword") keyword: String?,
        pageable: Pageable,
    ): Page<Product>
}
