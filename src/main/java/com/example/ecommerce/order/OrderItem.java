package com.example.ecommerce.order;

import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "order_item")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrderItem extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "product_id", nullable = false)
  private Product product;

  @Column private int orderPrice;

  @Column private int quantity;

  @Builder
  public OrderItem(Product product, int orderPrice, int quantity) {
    this.product = product;
    this.orderPrice = orderPrice;
    this.quantity = quantity;
  }

  public void assignOrder(Order order) {
    this.order = order;
  }

  public int getTotalPrice() {
    return orderPrice * quantity;
  }
}
