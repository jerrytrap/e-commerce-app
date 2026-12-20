package com.example.ecommerce.wishlist.dto;

import com.example.ecommerce.wishlist.Wishlist;
import java.time.LocalDateTime;

public record WishlistResponse(
    Long wishlistId, Long productId, String productName, int price, LocalDateTime createdAt) {
  public static WishlistResponse from(Wishlist wishlist) {
    return new WishlistResponse(
        wishlist.getId(),
        wishlist.getProduct().getId(),
        wishlist.getProduct().getName(),
        wishlist.getProduct().getPrice(),
        wishlist.getCreatedAt());
  }
}
