package com.example.ecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.product.Product;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ShippingStatusSchedulerTest {

  @Mock private OrderRepository orderRepository;

  @InjectMocks private ShippingStatusScheduler scheduler;

  @Test
  void progressDueOrders_전이_대상_주문들을_한_단계씩_전진시킨다() {
    Order paidOrder = order();
    paidOrder.markAsPaid();

    Order shippedOrder = order();
    shippedOrder.markAsPaid();
    shippedOrder.progressShipping();

    given(orderRepository.findByStatusInAndNextStatusChangeAtLessThanEqual(any(), any()))
        .willReturn(List.of(paidOrder, shippedOrder));

    scheduler.progressDueOrders();

    assertThat(paidOrder.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    assertThat(shippedOrder.getStatus()).isEqualTo(OrderStatus.IN_DELIVERY);
  }

  @Test
  void progressDueOrders_대상_주문이_없으면_아무_일도_일어나지_않는다() {
    given(orderRepository.findByStatusInAndNextStatusChangeAtLessThanEqual(any(), any()))
        .willReturn(List.of());

    scheduler.progressDueOrders();
  }

  private Order order() {
    Member member =
        Member.builder()
            .email("test@example.com")
            .password("encoded")
            .name("테스터")
            .role(MemberRole.USER)
            .build();
    ReflectionTestUtils.setField(member, "id", 10L);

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

    return Order.createOrder(member, List.of(orderItem));
  }
}
