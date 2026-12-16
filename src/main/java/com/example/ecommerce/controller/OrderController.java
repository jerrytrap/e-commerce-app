package com.example.ecommerce.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.ecommerce.dto.order.OrderResponse;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

	private final OrderService orderService;

	@PostMapping
	public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal CustomUserDetails userDetails) {
		return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(userDetails.getMemberId()));
	}

	@GetMapping
	public ResponseEntity<List<OrderResponse>> getOrders(@AuthenticationPrincipal CustomUserDetails userDetails) {
		return ResponseEntity.ok(orderService.getOrders(userDetails.getMemberId()));
	}

	@GetMapping("/{orderId}")
	public ResponseEntity<OrderResponse> getOrder(
		@AuthenticationPrincipal CustomUserDetails userDetails,
		@PathVariable Long orderId
	) {
		return ResponseEntity.ok(orderService.getOrder(userDetails.getMemberId(), orderId));
	}

	@PostMapping("/{orderId}/cancel")
	public ResponseEntity<OrderResponse> cancelOrder(
		@AuthenticationPrincipal CustomUserDetails userDetails,
		@PathVariable Long orderId
	) {
		return ResponseEntity.ok(orderService.cancelOrder(userDetails.getMemberId(), orderId));
	}
}
