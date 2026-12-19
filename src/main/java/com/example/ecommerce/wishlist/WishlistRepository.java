package com.example.ecommerce.wishlist;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

  @Query(
      "SELECT w FROM Wishlist w JOIN FETCH w.product WHERE w.member.id = :memberId "
          + "ORDER BY w.createdAt DESC")
  List<Wishlist> findAllByMemberIdWithProduct(@Param("memberId") Long memberId);

  boolean existsByMemberIdAndProductId(Long memberId, Long productId);

  Optional<Wishlist> findByMemberIdAndProductId(Long memberId, Long productId);
}
