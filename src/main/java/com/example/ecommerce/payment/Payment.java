package com.example.ecommerce.payment;

import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.order.Order;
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
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Getter
@Table(name = "payment")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payment extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id", nullable = false)
  private Order order;

  @Column(nullable = false)
  private String tid;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  private PaymentStatus status;

  @Column(nullable = false)
  private int amount;

  @Column(nullable = false)
  private String callbackToken;

  private LocalDateTime approvedAt;

  @Builder
  public Payment(Order order, String tid, int amount, String callbackToken) {
    this.order = order;
    this.tid = tid;
    this.amount = amount;
    this.callbackToken = callbackToken;
    this.status = PaymentStatus.READY;
  }

  public void approve() {
    this.status = PaymentStatus.APPROVED;
    this.approvedAt = LocalDateTime.now();
  }

  public void fail() {
    this.status = PaymentStatus.FAILED;
  }

  public void cancel() {
    this.status = PaymentStatus.CANCELED;
  }
}
