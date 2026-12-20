package com.example.ecommerce.payment

import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.order.Order
import com.example.ecommerce.order.OrderRepository
import com.example.ecommerce.order.OrderStatus
import com.example.ecommerce.payment.dto.KakaoPayApproveRequest
import com.example.ecommerce.payment.dto.KakaoPayReadyRequest
import com.example.ecommerce.payment.dto.KakaoPayReadyResponse
import com.example.ecommerce.payment.dto.PaymentResponse
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Lazy
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class PaymentService(
    private val paymentRepository: PaymentRepository,
    private val orderRepository: OrderRepository,
    private val kakaoPayClient: KakaoPayClient,
) {
    @Value("\${app.base-url}")
    private lateinit var appBaseUrl: String

    @Lazy
    @Autowired
    private lateinit var self: PaymentService

    fun ready(
        memberId: Long,
        orderId: Long,
    ): PaymentResponse {
        val callbackToken = UUID.randomUUID().toString()
        val request = self.prepareReadyRequest(memberId, orderId, callbackToken)
        val response = kakaoPayClient.ready(request)
        return self.saveReadyPayment(orderId, callbackToken, response)
    }

    @Transactional(readOnly = true)
    fun prepareReadyRequest(
        memberId: Long,
        orderId: Long,
        callbackToken: String,
    ): KakaoPayReadyRequest {
        val order = findOwnedOrder(memberId, orderId)
        if (order.status != OrderStatus.ORDERED) {
            throw BusinessException(ErrorCode.INVALID_ORDER_STATUS)
        }

        return KakaoPayReadyRequest(
            kakaoPayClient.cid,
            order.id.toString(),
            order.member.id.toString(),
            itemName(order),
            itemQuantity(order),
            order.totalPrice,
            0,
            callbackUrl(orderId, "approve"),
            callbackUrl(orderId, "cancel", callbackToken),
            callbackUrl(orderId, "fail", callbackToken),
        )
    }

    @Transactional
    fun saveReadyPayment(
        orderId: Long,
        callbackToken: String,
        response: KakaoPayReadyResponse,
    ): PaymentResponse {
        val order = findOrder(orderId)
        val payment =
            Payment(
                order = order,
                tid = response.tid,
                amount = order.totalPrice,
                callbackToken = callbackToken,
            )
        paymentRepository.save(payment)

        return PaymentResponse(
            payment.id,
            response.tid,
            response.nextRedirectPcUrl,
            response.nextRedirectMobileUrl,
            response.nextRedirectAppUrl,
        )
    }

    fun approve(
        orderId: Long,
        pgToken: String,
    ) {
        val request = self.prepareApproveRequest(orderId, pgToken)
        kakaoPayClient.approve(request) ?: throw BusinessException(ErrorCode.KAKAOPAY_API_ERROR)
        self.completeApprove(orderId)
    }

    @Transactional(readOnly = true)
    fun prepareApproveRequest(
        orderId: Long,
        pgToken: String,
    ): KakaoPayApproveRequest {
        val order = findOrder(orderId)
        if (order.status != OrderStatus.ORDERED) {
            throw BusinessException(ErrorCode.PAYMENT_ALREADY_PROCESSED)
        }

        val payment = findReadyPayment(orderId)
        return KakaoPayApproveRequest(
            kakaoPayClient.cid,
            payment.tid,
            order.id.toString(),
            order.member.id.toString(),
            pgToken,
        )
    }

    @Transactional
    fun completeApprove(orderId: Long) {
        findReadyPayment(orderId).approve()
        findOrder(orderId).markAsPaid()
    }

    @Transactional
    fun cancelCallback(
        orderId: Long,
        token: String,
    ) {
        val payment = findReadyPayment(orderId)
        verifyCallbackToken(payment, token)
        payment.cancel()
    }

    @Transactional
    fun failCallback(
        orderId: Long,
        token: String,
    ) {
        val payment = findReadyPayment(orderId)
        verifyCallbackToken(payment, token)
        payment.fail()
    }

    private fun verifyCallbackToken(
        payment: Payment,
        token: String,
    ) {
        if (payment.callbackToken != token) {
            throw BusinessException(ErrorCode.INVALID_CALLBACK_TOKEN)
        }
    }

    private fun findOwnedOrder(
        memberId: Long,
        orderId: Long,
    ): Order {
        val order = findOrder(orderId)
        if (order.member.id != memberId) {
            throw BusinessException(ErrorCode.ACCESS_DENIED)
        }
        return order
    }

    private fun findOrder(orderId: Long): Order =
        orderRepository
            .findById(orderId)
            .orElseThrow { BusinessException(ErrorCode.ORDER_NOT_FOUND) }

    private fun findReadyPayment(orderId: Long): Payment =
        paymentRepository
            .findFirstByOrderIdAndStatusOrderByCreatedAtDesc(orderId, PaymentStatus.READY)
            .orElseThrow { BusinessException(ErrorCode.PAYMENT_NOT_FOUND) }

    private fun callbackUrl(
        orderId: Long,
        action: String,
    ): String = "$appBaseUrl/api/orders/$orderId/payments/$action"

    private fun callbackUrl(
        orderId: Long,
        action: String,
        token: String,
    ): String = "${callbackUrl(orderId, action)}?token=$token"

    private fun itemName(order: Order): String {
        val firstItemName = order.orderItems[0].product.name
        val itemCount = order.orderItems.size
        return if (itemCount > 1) "$firstItemName 외 ${itemCount - 1}건" else firstItemName
    }

    private fun itemQuantity(order: Order): Int = order.orderItems.sumOf { it.quantity }
}
