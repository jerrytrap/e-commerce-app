package com.example.ecommerce.payment

import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.payment.dto.KakaoPayApproveRequest
import com.example.ecommerce.payment.dto.KakaoPayApproveResponse
import com.example.ecommerce.payment.dto.KakaoPayReadyRequest
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse
import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException

@Component
class KakaoPayClient(
    @param:Value("\${kakaopay.cid}") val cid: String,
    @param:Value("\${kakaopay.secret-key}") private val secretKey: String,
    @param:Value("\${kakaopay.base-url}") private val baseUrl: String,
) {
    private lateinit var restClient: RestClient

    @PostConstruct
    fun init() {
        restClient = RestClient.builder().baseUrl(baseUrl).build()
    }

    fun ready(request: KakaoPayReadyRequest): KakaoPayReadyResponse =
        call("/online/v1/payment/ready", request, KakaoPayReadyResponse::class.java)!!

    fun approve(request: KakaoPayApproveRequest): KakaoPayApproveResponse? =
        call("/online/v1/payment/approve", request, KakaoPayApproveResponse::class.java)

    private fun <T> call(
        uri: String,
        body: Any,
        responseType: Class<T>,
    ): T? {
        try {
            return restClient
                .post()
                .uri(uri)
                .header("Authorization", "SECRET_KEY $secretKey")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(responseType)
        } catch (e: RestClientException) {
            throw BusinessException(ErrorCode.KAKAOPAY_API_ERROR, e.message ?: ErrorCode.KAKAOPAY_API_ERROR.message)
        }
    }
}
