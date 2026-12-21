package com.example.ecommerce.order;

import com.example.ecommerce.address.Address;
import com.example.ecommerce.address.AddressRepository;
import com.example.ecommerce.cart.Cart;
import com.example.ecommerce.cart.CartItem;
import com.example.ecommerce.cart.CartRepository;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.order.dto.OrderRequest;
import com.example.ecommerce.order.dto.OrderResponse;
import com.example.ecommerce.product.Product;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

  private final OrderRepository orderRepository;
  private final CartRepository cartRepository;
  private final MemberRepository memberRepository;
  private final AddressRepository addressRepository;

  @Transactional
  public OrderResponse createOrder(Long memberId, OrderRequest request) {
    Member member =
        memberRepository
            .findById(memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

    Address shippingAddress =
        addressRepository
            .findByIdAndMemberId(request.addressId(), memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND));

    Cart cart =
        cartRepository
            .findByMemberId(memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

    if (cart.getCartItems().isEmpty()) {
      throw new BusinessException(ErrorCode.EMPTY_CART);
    }

    List<OrderItem> orderItems = cart.getCartItems().stream().map(this::toOrderItem).toList();

    Order order = Order.createOrder(member, orderItems, shippingAddress);
    orderRepository.save(order);

    cart.clear();

    return OrderResponse.from(order);
  }

  public List<OrderResponse> getOrders(Long memberId) {
    return orderRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream()
        .map(OrderResponse::from)
        .toList();
  }

  public OrderResponse getOrder(Long memberId, Long orderId) {
    return OrderResponse.from(findOwnedOrder(memberId, orderId));
  }

  @Transactional
  public OrderResponse cancelOrder(Long memberId, Long orderId) {
    Order order = findOwnedOrder(memberId, orderId);
    order.cancel();
    return OrderResponse.from(order);
  }

  @Transactional
  public OrderResponse shipNext(Long orderId) {
    Order order =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));
    order.progressShipping();
    return OrderResponse.from(order);
  }

  private OrderItem toOrderItem(CartItem cartItem) {
    Product product = cartItem.getProduct();
    product.decreaseStock(cartItem.getQuantity());
    return OrderItem.builder()
        .product(product)
        .orderPrice(product.getPrice())
        .quantity(cartItem.getQuantity())
        .build();
  }

  private Order findOwnedOrder(Long memberId, Long orderId) {
    Order order =
        orderRepository
            .findById(orderId)
            .orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

    if (!order.getMember().getId().equals(memberId)) {
      throw new BusinessException(ErrorCode.ACCESS_DENIED);
    }
    return order;
  }
}
