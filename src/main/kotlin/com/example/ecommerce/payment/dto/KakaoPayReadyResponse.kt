package com.example.ecommerce.payment.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime

@JsonIgnoreProperties(ignoreUnknown = true)
data class KakaoPayReadyResponse(
    val tid: String,
    @JsonProperty("next_redirect_app_url") val nextRedirectAppUrl: String,
    @JsonProperty("next_redirect_mobile_url") val nextRedirectMobileUrl: String,
    @JsonProperty("next_redirect_pc_url") val nextRedirectPcUrl: String,
    @JsonProperty("created_at") val createdAt: LocalDateTime?,
)
