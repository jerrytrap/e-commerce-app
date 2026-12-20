package com.example.ecommerce.wishlist

import com.example.ecommerce.security.CustomUserDetails
import com.example.ecommerce.wishlist.dto.WishlistResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/wishlist")
class WishlistController(
    private val wishlistService: WishlistService,
) {
    @GetMapping
    fun getWishlist(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<List<WishlistResponse>> = ResponseEntity.ok(wishlistService.getWishlist(userDetails.memberId))

    @PostMapping("/products/{productId}")
    fun addProduct(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable productId: Long,
    ): ResponseEntity<Void> {
        wishlistService.addProduct(userDetails.memberId, productId)
        return ResponseEntity.status(HttpStatus.CREATED).build()
    }

    @DeleteMapping("/products/{productId}")
    fun removeProduct(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable productId: Long,
    ): ResponseEntity<Void> {
        wishlistService.removeProduct(userDetails.memberId, productId)
        return ResponseEntity.noContent().build()
    }
}
