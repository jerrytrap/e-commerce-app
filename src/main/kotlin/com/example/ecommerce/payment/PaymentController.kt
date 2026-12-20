package com.example.ecommerce.payment

import com.example.ecommerce.payment.dto.PaymentResponse
import com.example.ecommerce.security.CustomUserDetails
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/orders/{orderId}/payments")
class PaymentController(
    private val paymentService: PaymentService,
) {
    @PostMapping
    fun ready(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable orderId: Long,
    ): ResponseEntity<PaymentResponse> = ResponseEntity.status(HttpStatus.CREATED).body(paymentService.ready(userDetails.memberId, orderId))

    @GetMapping("/approve")
    fun approve(
        @PathVariable orderId: Long,
        @RequestParam("pg_token") pgToken: String,
    ): ResponseEntity<Void> {
        paymentService.approve(orderId, pgToken)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/cancel")
    fun cancel(
        @PathVariable orderId: Long,
        @RequestParam("token") token: String,
    ): ResponseEntity<Void> {
        paymentService.cancelCallback(orderId, token)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/fail")
    fun fail(
        @PathVariable orderId: Long,
        @RequestParam("token") token: String,
    ): ResponseEntity<Void> {
        paymentService.failCallback(orderId, token)
        return ResponseEntity.ok().build()
    }
}
