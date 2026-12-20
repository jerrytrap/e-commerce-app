package com.example.ecommerce.cart

import com.example.ecommerce.cart.dto.CartItemAddRequest
import com.example.ecommerce.cart.dto.CartItemUpdateRequest
import com.example.ecommerce.cart.dto.CartResponse
import com.example.ecommerce.security.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/cart")
class CartController(
    private val cartService: CartService,
) {
    @GetMapping
    fun getCart(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<CartResponse> = ResponseEntity.ok(cartService.getCart(userDetails.memberId))

    @PostMapping("/items")
    fun addItem(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: CartItemAddRequest,
    ): ResponseEntity<CartResponse> = ResponseEntity.status(HttpStatus.CREATED).body(cartService.addItem(userDetails.memberId, request))

    @PatchMapping("/items/{cartItemId}")
    fun updateItemQuantity(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable cartItemId: Long,
        @Valid @RequestBody request: CartItemUpdateRequest,
    ): ResponseEntity<CartResponse> =
        ResponseEntity.ok(
            cartService.updateItemQuantity(userDetails.memberId, cartItemId, request.quantity!!),
        )

    @DeleteMapping("/items/{cartItemId}")
    fun removeItem(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable cartItemId: Long,
    ): ResponseEntity<Void> {
        cartService.removeItem(userDetails.memberId, cartItemId)
        return ResponseEntity.noContent().build()
    }
}
