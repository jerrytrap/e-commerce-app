package com.example.ecommerce.address;

import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.member.Member;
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
@Table(name = "address")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Address extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "member_id", nullable = false)
  private Member member;

  @Column(nullable = false)
  private String recipientName;

  @Column(nullable = false)
  private String phone;

  @Column(nullable = false)
  private String zipCode;

  @Column(nullable = false)
  private String address1;

  private String address2;

  @Column(nullable = false)
  private boolean isDefault;

  @Builder
  public Address(
      Member member,
      String recipientName,
      String phone,
      String zipCode,
      String address1,
      String address2,
      boolean isDefault) {
    this.member = member;
    this.recipientName = recipientName;
    this.phone = phone;
    this.zipCode = zipCode;
    this.address1 = address1;
    this.address2 = address2;
    this.isDefault = isDefault;
  }

  public void update(
      String recipientName, String phone, String zipCode, String address1, String address2) {
    this.recipientName = recipientName;
    this.phone = phone;
    this.zipCode = zipCode;
    this.address1 = address1;
    this.address2 = address2;
  }

  public void markAsDefault() {
    this.isDefault = true;
  }

  public void unmarkAsDefault() {
    this.isDefault = false;
  }
}
