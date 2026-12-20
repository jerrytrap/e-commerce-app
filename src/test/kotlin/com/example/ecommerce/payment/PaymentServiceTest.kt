package com.example.ecommerce.payment

import com.example.ecommerce.category.Category
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.order.Order
import com.example.ecommerce.order.OrderItem
import com.example.ecommerce.order.OrderRepository
import com.example.ecommerce.order.OrderStatus
import com.example.ecommerce.payment.dto.KakaoPayApproveResponse
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse
import com.example.ecommerce.payment.dto.PaymentResponse
import com.example.ecommerce.product.Product
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.springframework.test.util.ReflectionTestUtils
import java.time.LocalDateTime
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class PaymentServiceTest {
    @Mock
    private lateinit var paymentRepository: PaymentRepository

    @Mock
    private lateinit var orderRepository: OrderRepository

    @Mock
    private lateinit var kakaoPayClient: KakaoPayClient

    @InjectMocks
    private lateinit var paymentService: PaymentService

    @BeforeEach
    fun setUp() {
        ReflectionTestUtils.setField(paymentService, "appBaseUrl", "http://localhost:8080")
        ReflectionTestUtils.setField(paymentService, "self", paymentService)
    }

    @Test
    fun `ready_정상_요청이면_결제_준비_응답을_반환한다`() {
        val order = order(1L, 10L, 10000)
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))
        given(kakaoPayClient.cid).willReturn("TC0ONETIME")
        given(kakaoPayClient.ready(any()))
            .willReturn(KakaoPayReadyResponse("tid-123", "app-url", "mobile-url", "pc-url", LocalDateTime.now()))

        val response: PaymentResponse = paymentService.ready(10L, 1L)

        assertThat(response.tid).isEqualTo("tid-123")
        assertThat(response.nextRedirectPcUrl).isEqualTo("pc-url")
        verify(paymentRepository).save(any())
    }

    @Test
    fun `ready_본인_주문이_아니면_예외가_발생한다`() {
        val order = order(1L, 10L, 10000)
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))

        assertThatThrownBy { paymentService.ready(999L, 1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ACCESS_DENIED)
    }

    @Test
    fun `ready_이미_결제된_주문이면_예외가_발생한다`() {
        val order = order(1L, 10L, 10000)
        order.markAsPaid()
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))

        assertThatThrownBy { paymentService.ready(10L, 1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS)
    }

    @Test
    fun `approve_정상_요청이면_주문이_결제완료_상태가_된다`() {
        val order = order(1L, 10L, 10000)
        val payment = Payment(order = order, tid = "tid-123", amount = 10000, callbackToken = "token-abc")
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.of(payment))
        given(kakaoPayClient.cid).willReturn("TC0ONETIME")
        given(kakaoPayClient.approve(any()))
            .willReturn(
                KakaoPayApproveResponse(
                    "aid",
                    "tid-123",
                    "TC0ONETIME",
                    "1",
                    "10",
                    "MONEY",
                    "키보드",
                    1,
                    null,
                    null,
                    null,
                ),
            )

        paymentService.approve(1L, "pg-token")

        assertThat(order.status).isEqualTo(OrderStatus.PAID)
        assertThat(payment.status).isEqualTo(PaymentStatus.APPROVED)
    }

    @Test
    fun `approve_이미_처리된_주문이면_예외가_발생하고_카카오페이를_호출하지_않는다`() {
        val order = order(1L, 10L, 10000)
        order.markAsPaid()
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))

        assertThatThrownBy { paymentService.approve(1L, "pg-token") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_ALREADY_PROCESSED)

        verify(kakaoPayClient, never()).approve(any())
    }

    @Test
    fun `approve_준비된_결제가_없으면_예외가_발생한다`() {
        val order = order(1L, 10L, 10000)
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.empty())

        assertThatThrownBy { paymentService.approve(1L, "pg-token") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND)
    }

    @Test
    fun `cancelCallback_정상_요청이면_결제가_취소_상태가_된다`() {
        val payment = readyPayment("token-abc")
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.of(payment))

        paymentService.cancelCallback(1L, "token-abc")

        assertThat(payment.status).isEqualTo(PaymentStatus.CANCELED)
    }

    @Test
    fun `cancelCallback_토큰이_일치하지_않으면_예외가_발생한다`() {
        val payment = readyPayment("token-abc")
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.of(payment))

        assertThatThrownBy { paymentService.cancelCallback(1L, "wrong-token") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_CALLBACK_TOKEN)
    }

    @Test
    fun `cancelCallback_준비된_결제가_없으면_예외가_발생한다`() {
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.empty())

        assertThatThrownBy { paymentService.cancelCallback(1L, "token-abc") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND)
    }

    @Test
    fun `failCallback_정상_요청이면_결제가_실패_상태가_된다`() {
        val payment = readyPayment("token-abc")
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.of(payment))

        paymentService.failCallback(1L, "token-abc")

        assertThat(payment.status).isEqualTo(PaymentStatus.FAILED)
    }

    @Test
    fun `failCallback_토큰이_일치하지_않으면_예외가_발생한다`() {
        val payment = readyPayment("token-abc")
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.of(payment))

        assertThatThrownBy { paymentService.failCallback(1L, "wrong-token") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_CALLBACK_TOKEN)
    }

    @Test
    fun `failCallback_준비된_결제가_없으면_예외가_발생한다`() {
        given(
            paymentRepository.findFirstByOrderIdAndStatusOrderByCreatedAtDesc(1L, PaymentStatus.READY),
        ).willReturn(Optional.empty())

        assertThatThrownBy { paymentService.failCallback(1L, "token-abc") }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAYMENT_NOT_FOUND)
    }

    private fun readyPayment(callbackToken: String): Payment {
        val order = order(1L, 10L, 10000)
        return Payment(order = order, tid = "tid-123", amount = 10000, callbackToken = callbackToken)
    }

    private fun order(
        orderId: Long,
        memberId: Long,
        price: Int,
    ): Order {
        val member =
            Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)
        ReflectionTestUtils.setField(member, "id", memberId)

        val category = Category(name = "전자기기")
        val product = Product(name = "키보드", description = "설명", price = price, stock = 10, category = category)
        val orderItem = OrderItem(product = product, orderPrice = price, quantity = 1)

        val order = Order.createOrder(member, listOf(orderItem))
        ReflectionTestUtils.setField(order, "id", orderId)
        return order
    }
}
