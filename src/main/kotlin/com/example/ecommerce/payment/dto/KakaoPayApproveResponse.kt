package com.example.ecommerce.payment.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import java.time.LocalDateTime

@JsonIgnoreProperties(ignoreUnknown = true)
data class KakaoPayApproveResponse(
    val aid: String,
    val tid: String,
    val cid: String,
    @JsonProperty("partner_order_id") val partnerOrderId: String,
    @JsonProperty("partner_user_id") val partnerUserId: String,
    @JsonProperty("payment_method_type") val paymentMethodType: String,
    @JsonProperty("item_name") val itemName: String,
    val quantity: Int,
    @JsonProperty("created_at") val createdAt: LocalDateTime?,
    @JsonProperty("approved_at") val approvedAt: LocalDateTime?,
    val amount: Amount?,
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    data class Amount(
        val total: Int,
        @JsonProperty("tax_free") val taxFree: Int,
        val vat: Int,
        val point: Int,
        val discount: Int,
        @JsonProperty("green_deposit") val greenDeposit: Int,
    )
}
