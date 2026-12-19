package com.example.ecommerce.payment;

import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.payment.dto.KakaoPayApproveRequest;
import com.example.ecommerce.payment.dto.KakaoPayApproveResponse;
import com.example.ecommerce.payment.dto.KakaoPayReadyRequest;
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class KakaoPayClient {

  @Getter
  @Value("${kakaopay.cid}")
  private String cid;

  @Value("${kakaopay.secret-key}")
  private String secretKey;

  @Value("${kakaopay.base-url}")
  private String baseUrl;

  private RestClient restClient;

  @PostConstruct
  void init() {
    this.restClient = RestClient.builder().baseUrl(baseUrl).build();
  }

  public KakaoPayReadyResponse ready(KakaoPayReadyRequest request) {
    return call("/online/v1/payment/ready", request, KakaoPayReadyResponse.class);
  }

  public KakaoPayApproveResponse approve(KakaoPayApproveRequest request) {
    return call("/online/v1/payment/approve", request, KakaoPayApproveResponse.class);
  }

  private <T> T call(String uri, Object body, Class<T> responseType) {
    try {
      return restClient
          .post()
          .uri(uri)
          .header("Authorization", "SECRET_KEY " + secretKey)
          .contentType(MediaType.APPLICATION_JSON)
          .body(body)
          .retrieve()
          .body(responseType);
    } catch (RestClientException e) {
      throw new BusinessException(ErrorCode.KAKAOPAY_API_ERROR, e.getMessage());
    }
  }
}
