package com.example.ecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import com.example.ecommerce.cart.CartRepository;
import com.example.ecommerce.category.Category;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.product.Product;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

  @Mock private OrderRepository orderRepository;
  @Mock private CartRepository cartRepository;
  @Mock private MemberRepository memberRepository;

  @InjectMocks private OrderService orderService;

  @Test
  void cancelOrder_결제완료된_주문은_취소할_수_없다() {
    Order order = order(10L);
    order.markAsPaid();
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));

    assertThatThrownBy(() -> orderService.cancelOrder(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
  }

  @Test
  void shipNext_결제완료_주문을_출고_상태로_전이한다() {
    Order order = order(10L);
    order.markAsPaid();
    given(orderRepository.findById(1L)).willReturn(Optional.of(order));

    orderService.shipNext(1L);

    assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
  }

  @Test
  void shipNext_주문이_없으면_예외가_발생한다() {
    given(orderRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> orderService.shipNext(1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ORDER_NOT_FOUND);
  }

  @Test
  void progressShipping_결제완료부터_배송완료까지_순서대로_전이한다() {
    Order order = order(10L);
    order.markAsPaid();

    order.progressShipping();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);

    order.progressShipping();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_DELIVERY);

    order.progressShipping();
    assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
  }

  @Test
  void progressShipping_배송완료_이후에는_더_진행할_수_없다() {
    Order order = order(10L);
    order.markAsPaid();
    order.progressShipping();
    order.progressShipping();
    order.progressShipping();

    assertThatThrownBy(order::progressShipping)
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
  }

  @Test
  void progressShipping_결제_전_주문은_진행할_수_없다() {
    Order order = order(10L);

    assertThatThrownBy(order::progressShipping)
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
  }

  @Test
  void markAsPaid_이미_결제된_주문은_다시_결제완료_처리할_수_없다() {
    Order order = order(10L);
    order.markAsPaid();

    assertThatThrownBy(order::markAsPaid)
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_ORDER_STATUS);
  }

  private Order order(Long memberId) {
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
            .price(10000)
            .stock(10)
            .category(category)
            .build();
    OrderItem orderItem =
        OrderItem.builder().product(product).orderPrice(10000).quantity(1).build();

    Order order = Order.createOrder(member, List.of(orderItem));
    ReflectionTestUtils.setField(order, "id", 1L);
    return order;
  }
}
