package com.example.ecommerce.payment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KakaoPayApproveResponse(
    String aid,
    String tid,
    String cid,
    @JsonProperty("partner_order_id") String partnerOrderId,
    @JsonProperty("partner_user_id") String partnerUserId,
    @JsonProperty("payment_method_type") String paymentMethodType,
    @JsonProperty("item_name") String itemName,
    int quantity,
    @JsonProperty("created_at") LocalDateTime createdAt,
    @JsonProperty("approved_at") LocalDateTime approvedAt,
    Amount amount) {

  @JsonIgnoreProperties(ignoreUnknown = true)
  public record Amount(
      int total,
      @JsonProperty("tax_free") int taxFree,
      int vat,
      int point,
      int discount,
      @JsonProperty("green_deposit") int greenDeposit) {}
}
