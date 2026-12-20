package com.example.ecommerce.payment.dto

data class PaymentResponse(
    val paymentId: Long,
    val tid: String,
    val nextRedirectPcUrl: String,
    val nextRedirectMobileUrl: String,
    val nextRedirectAppUrl: String,
)
