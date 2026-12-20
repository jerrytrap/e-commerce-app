package com.example.ecommerce.payment;

import com.example.ecommerce.payment.dto.PaymentResponse;
import com.example.ecommerce.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders/{orderId}/payments")
@RequiredArgsConstructor
public class PaymentController {

  private final PaymentService paymentService;

  @PostMapping
  public ResponseEntity<PaymentResponse> ready(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long orderId) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(paymentService.ready(userDetails.getMemberId(), orderId));
  }

  @GetMapping("/approve")
  public ResponseEntity<Void> approve(
      @PathVariable Long orderId, @RequestParam("pg_token") String pgToken) {
    paymentService.approve(orderId, pgToken);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/cancel")
  public ResponseEntity<Void> cancel(
      @PathVariable Long orderId, @RequestParam("token") String token) {
    paymentService.cancelCallback(orderId, token);
    return ResponseEntity.ok().build();
  }

  @GetMapping("/fail")
  public ResponseEntity<Void> fail(
      @PathVariable Long orderId, @RequestParam("token") String token) {
    paymentService.failCallback(orderId, token);
    return ResponseEntity.ok().build();
  }
}
