package com.example.ecommerce.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoPayReadyResponse(
    String tid,
    @JsonProperty("next_redirect_app_url") String nextRedirectAppUrl,
    @JsonProperty("next_redirect_mobile_url") String nextRedirectMobileUrl,
    @JsonProperty("next_redirect_pc_url") String nextRedirectPcUrl,
    @JsonProperty("created_at") LocalDateTime createdAt) {}
