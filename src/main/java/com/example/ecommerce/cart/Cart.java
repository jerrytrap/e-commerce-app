package com.example.ecommerce.cart;

import com.example.ecommerce.common.BaseTimeEntity;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.product.Product;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "cart")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Cart extends BaseTimeEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "member_id", nullable = false, unique = true)
  private Member member;

  @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<CartItem> cartItems = new ArrayList<>();

  @Builder
  public Cart(Member member) {
    this.member = member;
  }

  public CartItem addItem(Product product, int quantity) {
    return cartItems.stream()
        .filter(item -> item.getProduct().getId().equals(product.getId()))
        .findFirst()
        .map(
            item -> {
              item.increaseQuantity(quantity);
              return item;
            })
        .orElseGet(
            () -> {
              CartItem newItem =
                  CartItem.builder().cart(this).product(product).quantity(quantity).build();
              cartItems.add(newItem);
              return newItem;
            });
  }

  public void removeItem(CartItem cartItem) {
    cartItems.remove(cartItem);
  }

  public void clear() {
    cartItems.clear();
  }
}
