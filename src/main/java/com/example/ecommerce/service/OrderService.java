package com.example.ecommerce.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.ecommerce.domain.Cart;
import com.example.ecommerce.domain.CartItem;
import com.example.ecommerce.domain.Member;
import com.example.ecommerce.domain.Order;
import com.example.ecommerce.domain.OrderItem;
import com.example.ecommerce.domain.Product;
import com.example.ecommerce.dto.order.OrderResponse;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.repository.CartRepository;
import com.example.ecommerce.repository.MemberRepository;
import com.example.ecommerce.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {

	private final OrderRepository orderRepository;
	private final CartRepository cartRepository;
	private final MemberRepository memberRepository;

	@Transactional
	public OrderResponse createOrder(Long memberId) {
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

		Cart cart = cartRepository.findByMemberId(memberId)
			.orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

		if (cart.getCartItems().isEmpty()) {
			throw new BusinessException(ErrorCode.EMPTY_CART);
		}

		List<OrderItem> orderItems = cart.getCartItems().stream()
			.map(this::toOrderItem)
			.toList();

		Order order = Order.createOrder(member, orderItems);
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
		Order order = orderRepository.findById(orderId)
			.orElseThrow(() -> new BusinessException(ErrorCode.ORDER_NOT_FOUND));

		if (!order.getMember().getId().equals(memberId)) {
			throw new BusinessException(ErrorCode.ACCESS_DENIED);
		}
		return order;
	}
}
