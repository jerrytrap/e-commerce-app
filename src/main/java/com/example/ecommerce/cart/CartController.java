package com.example.ecommerce.cart;

import com.example.ecommerce.cart.dto.CartItemAddRequest;
import com.example.ecommerce.cart.dto.CartItemUpdateRequest;
import com.example.ecommerce.cart.dto.CartResponse;
import com.example.ecommerce.security.CustomUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

  private final CartService cartService;

  @GetMapping
  public ResponseEntity<CartResponse> getCart(
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return ResponseEntity.ok(cartService.getCart(userDetails.getMemberId()));
  }

  @PostMapping("/items")
  public ResponseEntity<CartResponse> addItem(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @Valid @RequestBody CartItemAddRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(cartService.addItem(userDetails.getMemberId(), request));
  }

  @PatchMapping("/items/{cartItemId}")
  public ResponseEntity<CartResponse> updateItemQuantity(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @PathVariable Long cartItemId,
      @Valid @RequestBody CartItemUpdateRequest request) {
    return ResponseEntity.ok(
        cartService.updateItemQuantity(userDetails.getMemberId(), cartItemId, request.quantity()));
  }

  @DeleteMapping("/items/{cartItemId}")
  public ResponseEntity<Void> removeItem(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long cartItemId) {
    cartService.removeItem(userDetails.getMemberId(), cartItemId);
    return ResponseEntity.noContent().build();
  }
}
