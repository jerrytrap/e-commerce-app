package com.example.ecommerce.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.ecommerce.address.Address;
import com.example.ecommerce.category.Category;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.order.Order;
import com.example.ecommerce.order.OrderItem;
import com.example.ecommerce.order.OrderRepository;
import com.example.ecommerce.order.OrderStatus;
import com.example.ecommerce.payment.dto.KakaoPayApproveResponse;
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse;
import com.example.ecommerce.payment.dto.PaymentResponse;
import com.example.ecommerce.product.Product;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

  @Mock private PaymentRepository paymentRepository;
  @Mock private OrderRepository orderRepository;
  @Mock private KakaoPayClient kakaoPayClient;

  @InjectMocks private PaymentService paymentService;

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(paymentService, "appBaseUrl", "http://localhost:8080");
    ReflectionTestUtils.setField(paymentService, "self", paymentService);
  }

  @Test
  void ready_정상_요청이면_결제_준비_응답을_반환한다() {
    Order order = order(1L, 10L, 10000);
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));
    given(kakaoPayClient.getCid()).willReturn("TC0ONETIME");
    given(kakaoPayClient.ready(any()))
        .willReturn(
            new KakaoPayReadyResponse(
                "tid-123", "app-url", "mobile-url", "pc-url", LocalDateTime.now()));

    PaymentResponse response = paymentService.ready(10L, 1L);

    assertThat(response.tid()).isEqualTo("tid-123");
    assertThat(response.nextRedirectPcUrl()).isEqualTo("pc-url");
    verify(paymentRepository).save(any(Payment.class));
  }

  @Test
  void ready_본인_주문이_아니면_예외가_발생한다() {
    Order order = order(1L, 10L, 10000);
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));

    assertThatThrownBy(() -> paymentService.ready(999L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ACCESS_DENIED);
  }

  @Test
  void ready_이미_결제된_주문이면_예외가_발생한다() {
    Order order = order(1L, 10L, 10000);
    order.markAsPaid();
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));

    assertThatThrownBy(() -> paymentService.ready(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
  }

  @Test
  void approve_정상_요청이면_주문이_결제완료_상태가_된다() {
    Order order = order(1L, 10L, 10000);
    Payment payment = Payment.builder().order(order).tid("tid-123").amount(10000).build();
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.of(payment));
    given(kakaoPayClient.getCid()).willReturn("TC0ONETIME");
    given(kakaoPayClient.approve(any()))
        .willReturn(
            new KakaoPayApproveResponse(
                "aid", "tid-123", "TC0ONETIME", "1", "10", "MONEY", "키보드", 1, null, null, null));

    paymentService.approve(1L, "pg-token");

    assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    assertThat(payment.getStatus()).isEqualTo(PaymentStatus.APPROVED);
  }

  @Test
  void approve_이미_처리된_주문이면_예외가_발생하고_카카오페이를_호출하지_않는다() {
    Order order = order(1L, 10L, 10000);
    order.markAsPaid();
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));

    assertThatThrownBy(() -> paymentService.approve(1L, "pg-token"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_ALREADY_PROCESSED);

    verify(kakaoPayClient, never()).approve(any());
  }

  @Test
  void approve_준비된_결제가_없으면_예외가_발생한다() {
    Order order = order(1L, 10L, 10000);
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.empty());

    assertThatThrownBy(() -> paymentService.approve(1L, "pg-token"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND);
  }

  @Test
  void cancelCallback_정상_요청이면_결제가_취소_상태가_된다() {
    Payment payment = readyPayment("token-abc");
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.of(payment));

    paymentService.cancelCallback(1L, "token-abc");

    assertThat(payment.getStatus()).isEqualTo(PaymentStatus.CANCELED);
  }

  @Test
  void cancelCallback_토큰이_일치하지_않으면_예외가_발생한다() {
    Payment payment = readyPayment("token-abc");
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.of(payment));

    assertThatThrownBy(() -> paymentService.cancelCallback(1L, "wrong-token"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_CALLBACK_TOKEN);
  }

  @Test
  void cancelCallback_준비된_결제가_없으면_예외가_발생한다() {
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.empty());

    assertThatThrownBy(() -> paymentService.cancelCallback(1L, "token-abc"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND);
  }

  @Test
  void failCallback_정상_요청이면_결제가_실패_상태가_된다() {
    Payment payment = readyPayment("token-abc");
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.of(payment));

    paymentService.failCallback(1L, "token-abc");

    assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
  }

  @Test
  void failCallback_토큰이_일치하지_않으면_예외가_발생한다() {
    Payment payment = readyPayment("token-abc");
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.of(payment));

    assertThatThrownBy(() -> paymentService.failCallback(1L, "wrong-token"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_CALLBACK_TOKEN);
  }

  @Test
  void failCallback_준비된_결제가_없으면_예외가_발생한다() {
    given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(
                1L, PaymentStatus.READY))
        .willReturn(Optional.empty());

    assertThatThrownBy(() -> paymentService.failCallback(1L, "token-abc"))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND);
  }

  private Payment readyPayment(String callbackToken) {
    Order order = order(1L, 10L, 10000);
    return Payment.builder()
        .order(order)
        .tid("tid-123")
        .amount(10000)
        .callbackToken(callbackToken)
        .build();
  }

  private Order order(Long orderId, Long memberId, int price) {
    Member member =
        Member.builder()
            .email("test@example.com")
            .password("encoded")
            .name("테스터")
            .role(MemberRole.USER)
            .build();
    ReflectionTestUtils.setField(member, "id", memberId);

    Category category = Category.builder().name("전자기기").build();
    Product product =
        Product.builder()
            .name("키보드")
            .description("설명")
            .price(price)
            .stock(10)
            .category(category)
            .build();
    OrderItem orderItem =
        OrderItem.builder().product(product).orderPrice(price).quantity(1).build();

    Address address =
        Address.builder()
            .member(member)
            .recipientName("홍길동")
            .phone("010-1234-5678")
            .zipCode("12345")
            .address1("서울시 강남구")
            .address2("101동 101호")
            .isDefault(true)
            .build();

    Order order = Order.createOrder(member, List.of(orderItem), address);
    ReflectionTestUtils.setField(order, "id", orderId);
    return order;
  }
}
