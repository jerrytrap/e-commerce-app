package com.example.ecommerce.order

import com.example.ecommerce.cart.CartItem
import com.example.ecommerce.cart.CartRepository
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.order.dto.OrderResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class OrderService(
    private val orderRepository: OrderRepository,
    private val cartRepository: CartRepository,
    private val memberRepository: MemberRepository,
) {
    @Transactional
    fun createOrder(memberId: Long): OrderResponse {
        val member =
            memberRepository
                .findById(memberId)
                .orElseThrow { BusinessException(ErrorCode.MEMBER_NOT_FOUND) }

        val cart =
            cartRepository
                .findByMemberId(memberId)
                .orElseThrow { BusinessException(ErrorCode.MEMBER_NOT_FOUND) }

        if (cart.cartItems.isEmpty()) {
            throw BusinessException(ErrorCode.EMPTY_CART)
        }

        val orderItems = cart.cartItems.map(::toOrderItem)

        val order = Order.createOrder(member, orderItems)
        orderRepository.save(order)

        cart.clear()

        return OrderResponse.from(order)
    }

    fun getOrders(memberId: Long): List<OrderResponse> =
        orderRepository.findByMemberIdOrderByCreatedAtDesc(memberId).map(OrderResponse::from)

    fun getOrder(
        memberId: Long,
        orderId: Long,
    ): OrderResponse = OrderResponse.from(findOwnedOrder(memberId, orderId))

    @Transactional
    fun cancelOrder(
        memberId: Long,
        orderId: Long,
    ): OrderResponse {
        val order = findOwnedOrder(memberId, orderId)
        order.cancel()
        return OrderResponse.from(order)
    }

    @Transactional
    fun shipNext(orderId: Long): OrderResponse {
        val order =
            orderRepository
                .findById(orderId)
                .orElseThrow { BusinessException(ErrorCode.ORDER_NOT_FOUND) }
        order.progressShipping()
        return OrderResponse.from(order)
    }

    private fun toOrderItem(cartItem: CartItem): OrderItem {
        val product = cartItem.product
        product.decreaseStock(cartItem.quantity)
        return OrderItem(product = product, orderPrice = product.price, quantity = cartItem.quantity)
    }

    private fun findOwnedOrder(
        memberId: Long,
        orderId: Long,
    ): Order {
        val order =
            orderRepository
                .findById(orderId)
                .orElseThrow { BusinessException(ErrorCode.ORDER_NOT_FOUND) }

        if (order.member.id != memberId) {
            throw BusinessException(ErrorCode.ACCESS_DENIED)
        }
        return order
    }
}
