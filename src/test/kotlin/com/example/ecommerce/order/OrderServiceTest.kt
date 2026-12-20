package com.example.ecommerce.order

import com.example.ecommerce.cart.CartRepository
import com.example.ecommerce.category.Category
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.product.Product
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.test.util.ReflectionTestUtils
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class OrderServiceTest {
    @Mock
    private lateinit var orderRepository: OrderRepository

    @Mock
    private lateinit var cartRepository: CartRepository

    @Mock
    private lateinit var memberRepository: MemberRepository

    @InjectMocks
    private lateinit var orderService: OrderService

    @Test
    fun `cancelOrder_결제완료된_주문은_취소할_수_없다`() {
        val order = order(10L)
        order.markAsPaid()
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))

        assertThatThrownBy { orderService.cancelOrder(10L, 1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS)
    }

    @Test
    fun `shipNext_결제완료_주문을_출고_상태로_전이한다`() {
        val order = order(10L)
        order.markAsPaid()
        given(orderRepository.findById(1L)).willReturn(Optional.of(order))

        orderService.shipNext(1L)

        assertThat(order.status).isEqualTo(OrderStatus.SHIPPED)
    }

    @Test
    fun `shipNext_주문이_없으면_예외가_발생한다`() {
        given(orderRepository.findById(1L)).willReturn(Optional.empty())

        assertThatThrownBy { orderService.shipNext(1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ORDER_NOT_FOUND)
    }

    @Test
    fun `progressShipping_결제완료부터_배송완료까지_순서대로_전이한다`() {
        val order = order(10L)
        order.markAsPaid()

        order.progressShipping()
        assertThat(order.status).isEqualTo(OrderStatus.SHIPPED)

        order.progressShipping()
        assertThat(order.status).isEqualTo(OrderStatus.IN_DELIVERY)

        order.progressShipping()
        assertThat(order.status).isEqualTo(OrderStatus.DELIVERED)
    }

    @Test
    fun `progressShipping_배송완료_이후에는_더_진행할_수_없다`() {
        val order = order(10L)
        order.markAsPaid()
        order.progressShipping()
        order.progressShipping()
        order.progressShipping()

        assertThatThrownBy { order.progressShipping() }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS)
    }

    @Test
    fun `progressShipping_결제_전_주문은_진행할_수_없다`() {
        val order = order(10L)

        assertThatThrownBy { order.progressShipping() }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS)
    }

    @Test
    fun `markAsPaid_이미_결제된_주문은_다시_결제완료_처리할_수_없다`() {
        val order = order(10L)
        order.markAsPaid()

        assertThatThrownBy { order.markAsPaid() }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS)
    }

    private fun order(memberId: Long): Order {
        val member =
            Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)
        ReflectionTestUtils.setField(member, "id", memberId)

        val category = Category(name = "전자기기")
        val product = Product(name = "키보드", description = "설명", price = 10000, stock = 10, category = category)
        val orderItem = OrderItem(product = product, orderPrice = 10000, quantity = 1)

        val order = Order.createOrder(member, listOf(orderItem))
        ReflectionTestUtils.setField(order, "id", 1L)
        return order
    }
}
