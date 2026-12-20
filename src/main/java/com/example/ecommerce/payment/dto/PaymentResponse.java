package com.example.ecommerce.payment.dto;

public record PaymentResponse(
    Long paymentId,
    String tid,
    String nextRedirectPcUrl,
    String nextRedirectMobileUrl,
    String nextRedirectAppUrl) {}
