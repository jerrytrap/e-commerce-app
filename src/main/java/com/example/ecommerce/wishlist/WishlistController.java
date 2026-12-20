package com.example.ecommerce.wishlist;

import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.wishlist.dto.WishlistResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

  private final WishlistService wishlistService;

  @GetMapping
  public ResponseEntity<List<WishlistResponse>> getWishlist(
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return ResponseEntity.ok(wishlistService.getWishlist(userDetails.getMemberId()));
  }

  @PostMapping("/products/{productId}")
  public ResponseEntity<Void> addProduct(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long productId) {
    wishlistService.addProduct(userDetails.getMemberId(), productId);
    return ResponseEntity.status(HttpStatus.CREATED).build();
  }

  @DeleteMapping("/products/{productId}")
  public ResponseEntity<Void> removeProduct(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long productId) {
    wishlistService.removeProduct(userDetails.getMemberId(), productId);
    return ResponseEntity.noContent().build();
  }
}
