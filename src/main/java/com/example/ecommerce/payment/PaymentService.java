package com.example.ecommerce.payment;

import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.order.Order;
import com.example.ecommerce.order.OrderItem;
import com.example.ecommerce.order.OrderRepository;
import com.example.ecommerce.order.OrderStatus;
import com.example.ecommerce.payment.dto.KakaoPayApproveRequest;
import com.example.ecommerce.payment.dto.KakaoPayApproveResponse;
import com.example.ecommerce.payment.dto.KakaoPayReadyRequest;
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse;
import com.example.ecommerce.payment.dto.PaymentResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

  private final PaymentRepository paymentRepository;
  private final OrderRepository orderRepository;
  private final KakaoPayClient kakaoPayClient;

  @Value("${app.base-url}")
  private String appBaseUrl;

  @Lazy @Autowired private PaymentService self;

  public PaymentResponse ready(Long memberId, Long orderId) {
    String callbackToken = UUID.randomUUID().toString();
    KakaoPayReadyRequest request = self.prepareReadyRequest(memberId, orderId, callbackToken);
    KakaoPayReadyResponse response = kakaoPayClient.ready(request);
    return self.saveReadyPayment(orderId, callbackToken, response);
  }

  @Transactional(readOnly = true)
  public KakaoPayReadyRequest prepareReadyRequest(
      Long memberId, Long orderId, String callbackToken) {
    Order order = findOwnedOrder(memberId, orderId);
    if (order.getStatus() != OrderStatus.ORDERED) {
      throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
    }

    return new KakaoPayReadyRequest(
        kakaoPayClient.getCid(),
        order.getId().toString(),
        order.getMember().getId().toString(),
        itemName(order),
        itemQuantity(order),
        order.getTotalPrice(),
        0,
        callbackUrl(orderId, "approve"),
        callbackUrl(orderId, "cancel", callbackToken),
        callbackUrl(orderId, "fail", callbackToken));
  }

  @Transactional
  public PaymentResponse saveReadyPayment(
      Long orderId, String callbackToken, KakaoPayReadyResponse response) {
    Order order = findOrder(orderId);
    Payment payment =
        Payment.builder()
            .order(order)
            .tid(response.tid())
            .amount(order.getTotalPrice())
            .callbackToken(callbackToken)
            .build();
    paymentRepository.save(payment);

    return new PaymentResponse(
        payment.getId(),
        response.tid(),
        response.nextRedirectPcUrl(),
        response.nextRedirectMobileUrl(),
        response.nextRedirectAppUrl());
  }

  public void approve(Long orderId, String pgToken) {
    KakaoPayApproveRequest request = self.prepareApproveRequest(orderId, pgToken);

    KakaoPayApproveResponse response = kakaoPayClient.approve(request);
    if (response == null) {
      throw new BusinessException(ErrorCode.KAKAOPAY_API_ERROR);
    }

    self.completeApprove(orderId);
  }

  @Transactional(readOnly = true)
  public KakaoPayApproveRequest prepareApproveRequest(Long orderId, String pgToken) {
    Order order = findOrder(orderId);
    if (order.getStatus() != OrderStatus.ORDERED) {
      throw new BusinessException(ErrorCode.PAYMENT_ALREADY_PROCESSED);
    }

    Payment payment = findReadyPayment(orderId);
    return new KakaoPayApproveRequest(
        kakaoPayClient.getCid(),
        payment.getTid(),
        order.getId().toString(),
        order.getMember().getId().toString(),
        pgToken);
  }

  @Transactional
  public void completeApprove(Long orderId) {
    findReadyPayment(orderId).approve();
    findOrder(orderId).markAsPaid();
  }

  @Transactional
  public void cancelCallback(Long orderId, String token) {
    Payment payment = findReadyPayment(orderId);
    verifyCallbackToken(payment, token);
    payment.cancel();
  }

  @Transactional
  public void failCallback(Long orderId, String token) {
    Payment payment = findReadyPayment(orderId);
    verifyCallbackToken(payment, token);
    payment.fail();
  }

  private void verifyCallbackToken(Payment payment, String token) {
    if (!payment.getCallbackToken().equals(token)) {
      throw new BusinessException(ErrorCode.INVALID_CALLBACK_TOKEN);
    }
  }

  private Order findOwnedOrder(Long memberId, Long orderId) {
    Order order = findOrder(orderId);
    if (!order.getMember().getId().equals(memberId)) {
      throw new BusinessException(ErrorCode.ACCESS_DENIED);
    }
    return order;
  }

  private Order findOrder(Long orderId) {
    return orderRepository
        .findById(orderId)
        .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
  }

  private Payment findReadyPayment(Long orderId) {
    return paymentRepository
        .findFirstByOrderIdAndStatusOrderByCreatedAtDesc(orderId, PaymentStatus.READY)
        .orElseThrow(() -> new BusinessException(ErrorCode.PAYMENT_NOT_FOUND));
  }

  private String callbackUrl(Long orderId, String action) {
    return appBaseUrl + "/api/orders/" + orderId + "/payments/" + action;
  }

  private String callbackUrl(Long orderId, String action, String token) {
    return callbackUrl(orderId, action) + "?token=" + token;
  }

  private String itemName(Order order) {
    String firstItemName = order.getOrderItems().get(0).getProduct().getName();
    int itemCount = order.getOrderItems().size();
    return itemCount > 1 ? firstItemName + " 외 " + (itemCount - 1) + "건" : firstItemName;
  }

  private int itemQuantity(Order order) {
    return order.getOrderItems().stream().mapToInt(OrderItem::getQuantity).sum();
  }
}
