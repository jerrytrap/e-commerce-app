package com.example.ecommerce.order;

import com.example.ecommerce.address.Address;
import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private OrderStatus status;

  private int totalPrice;

  @Column(nullable = false)
  private String recipientName;

  @Column(nullable = false)
  private String phone;

  @Column(nullable = false)
  private String zipCode;

  @Column(nullable = false)
  private String address1;

  private String address2;

  private Order(Member member, List<OrderItem> orderItems, Address shippingAddress) {
    this.member = member;
    this.orderItems = orderItems;
    this.status = OrderStatus.ORDERED;
    this.totalPrice = orderItems.stream().mapToInt(OrderItem::getTotalPrice).sum();
    this.recipientName = shippingAddress.getRecipientName();
    this.phone = shippingAddress.getPhone();
    this.zipCode = shippingAddress.getZipCode();
    this.address1 = shippingAddress.getAddress1();
    this.address2 = shippingAddress.getAddress2();
    orderItems.forEach(item -> item.assignOrder(this));
  }

  public static Order createOrder(
      Member member, List<OrderItem> orderItems, Address shippingAddress) {
    return new Order(member, orderItems, shippingAddress);
  }

  public void cancel() {
    if (this.status == OrderStatus.CANCELED) {
      throw new BusinessException(ErrorCode.ORDER_ALREADY_CANCELED);
    }
    if (this.status != OrderStatus.ORDERED) {
      throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
    }
    this.status = OrderStatus.CANCELED;
    orderItems.forEach(item -> item.getProduct().increaseStock(item.getQuantity()));
  }

  public void markAsPaid() {
    if (this.status != OrderStatus.ORDERED) {
      throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
    }
    this.status = OrderStatus.PAID;
  }

  public void progressShipping() {
    this.status =
        switch (this.status) {
          case PAID -> OrderStatus.SHIPPED;
          case SHIPPED -> OrderStatus.IN_DELIVERY;
          case IN_DELIVERY -> OrderStatus.DELIVERED;
          default -> throw new BusinessException(ErrorCode.INVALID_ORDER_STATUS);
        };
  }
}
