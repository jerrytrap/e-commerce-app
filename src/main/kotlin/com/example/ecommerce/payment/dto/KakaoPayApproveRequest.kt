package com.example.ecommerce.payment.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class KakaoPayApproveRequest(
    val cid: String,
    val tid: String,
    @JsonProperty("partner_order_id") val partnerOrderId: String,
    @JsonProperty("partner_user_id") val partnerUserId: String,
    @JsonProperty("pg_token") val pgToken: String,
)
