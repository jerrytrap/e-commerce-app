package com.example.ecommerce.order

import com.example.ecommerce.order.dto.OrderResponse
import com.example.ecommerce.security.CustomUserDetails
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/orders")
class OrderController(
    private val orderService: OrderService,
) {
    @PostMapping
    fun createOrder(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<OrderResponse> = ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(userDetails.memberId))

    @GetMapping
    fun getOrders(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<List<OrderResponse>> = ResponseEntity.ok(orderService.getOrders(userDetails.memberId))

    @GetMapping("/{orderId}")
    fun getOrder(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable orderId: Long,
    ): ResponseEntity<OrderResponse> = ResponseEntity.ok(orderService.getOrder(userDetails.memberId, orderId))

    @PostMapping("/{orderId}/cancel")
    fun cancelOrder(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable orderId: Long,
    ): ResponseEntity<OrderResponse> = ResponseEntity.ok(orderService.cancelOrder(userDetails.memberId, orderId))

    @PostMapping("/{orderId}/ship-next")
    fun shipNext(
        @PathVariable orderId: Long,
    ): ResponseEntity<OrderResponse> = ResponseEntity.ok(orderService.shipNext(orderId))
}
