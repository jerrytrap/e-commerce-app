package com.example.ecommerce.order;

import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "orders")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "member_id", nullable = false)
  private Member member;

  @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<OrderItem> orderItems = new ArrayList<>();

  @Enumerated(EnumType.STRING)
  private OrderStatus status;

  private int totalPrice;

  private Order(Member member, List<OrderItem> orderItems) {
    this.member = member;
    this.orderItems = orderItems;
    this.status = OrderStatus.ORDERED;
    this.totalPrice = orderItems.stream().mapToInt(OrderItem::getTotalPrice).sum();
    orderItems.forEach(item -> item.assignOrder(this));
  }

  public static Order createOrder(Member member, List<OrderItem> orderItems) {
    return new Order(member, orderItems);
  }

  public void cancel() {
    if (this.status == OrderStatus.CANCELED) {
      throw new BusinessException(ErrorCode.ORDER_ALREADY_CANCELED);
    }
    this.status = OrderStatus.CANCELED;
    orderItems.forEach(item -> item.getProduct().increaseStock(item.getQuantity()));
  }
}
