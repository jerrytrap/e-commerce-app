package com.example.ecommerce.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import com.example.ecommerce.address.Address;
import com.example.ecommerce.address.AddressRepository;
import com.example.ecommerce.cart.Cart;
import com.example.ecommerce.cart.CartRepository;
import com.example.ecommerce.category.Category;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.order.dto.OrderRequest;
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
  @Mock private AddressRepository addressRepository;

  @InjectMocks private OrderService orderService;

  @Test
  void createOrder_정상_요청이면_주문에_배송지_정보가_스냅샷으로_저장된다() {
    Member member = member(10L);
    Product product = product();
    Cart cart = Cart.builder().member(member).build();
    cart.addItem(product, 1);
    Address address = address(member);

    given(memberRepository.findById(10L)).willReturn(Optional.of(member));
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(address));
    given(cartRepository.findByMemberId(10L)).willReturn(Optional.of(cart));

    var result = orderService.createOrder(10L, new OrderRequest(1L));

    assertThat(result.recipientName()).isEqualTo("홍길동");
    assertThat(result.zipCode()).isEqualTo("12345");
  }

  @Test
  void createOrder_존재하지_않거나_타인_소유의_배송지이면_예외가_발생한다() {
    given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)));
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> orderService.createOrder(10L, new OrderRequest(1L)))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void createOrder_주문_생성_이후_배송지가_변경되어도_주문의_배송_정보는_유지된다() {
    Member member = member(10L);
    Product product = product();
    Cart cart = Cart.builder().member(member).build();
    cart.addItem(product, 1);
    Address address = address(member);

    given(memberRepository.findById(10L)).willReturn(Optional.of(member));
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(address));
    given(cartRepository.findByMemberId(10L)).willReturn(Optional.of(cart));

    var result = orderService.createOrder(10L, new OrderRequest(1L));
    address.update("다른수령인", "010-9999-9999", "54321", "다른 주소", null);

    assertThat(result.recipientName()).isEqualTo("홍길동");
    assertThat(result.zipCode()).isEqualTo("12345");
  }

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
    Member member = member(memberId);
    OrderItem orderItem =
        OrderItem.builder().product(product()).orderPrice(10000).quantity(1).build();

    Order order = Order.createOrder(member, List.of(orderItem), address(member));
    ReflectionTestUtils.setField(order, "id", 1L);
    return order;
  }

  private Member member(Long id) {
    Member member =
        Member.builder()
            .email("test@example.com")
            .password("encoded")
            .name("테스터")
            .role(MemberRole.USER)
            .build();
    ReflectionTestUtils.setField(member, "id", id);
    return member;
  }

  private Product product() {
    Category category = Category.builder().name("전자기기").build();
    return Product.builder()
        .name("키보드")
        .description("설명")
        .price(10000)
        .stock(10)
        .category(category)
        .build();
  }

  private Address address(Member member) {
    return Address.builder()
        .member(member)
        .recipientName("홍길동")
        .phone("010-1234-5678")
        .zipCode("12345")
        .address1("서울시 강남구")
        .address2("101동 101호")
        .isDefault(true)
        .build();
  }
}
