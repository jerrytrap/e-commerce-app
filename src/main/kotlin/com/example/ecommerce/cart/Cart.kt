package com.example.ecommerce.cart

import com.example.ecommerce.common.BaseTimeEntity
import com.example.ecommerce.member.Member
import com.example.ecommerce.product.Product
import jakarta.persistence.CascadeType
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToMany
import jakarta.persistence.OneToOne
import jakarta.persistence.Table

@Entity
@Table(name = "cart")
class Cart(
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false, unique = true)
    val member: Member,
) : BaseTimeEntity() {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0
        protected set

    @OneToMany(mappedBy = "cart", cascade = [CascadeType.ALL], orphanRemoval = true)
    val cartItems: MutableList<CartItem> = mutableListOf()

    fun addItem(
        product: Product,
        quantity: Int,
    ): CartItem {
        val existing = cartItems.firstOrNull { it.product.id == product.id }
        if (existing != null) {
            existing.increaseQuantity(quantity)
            return existing
        }
        val newItem = CartItem(cart = this, product = product, quantity = quantity)
        cartItems.add(newItem)
        return newItem
    }

    fun removeItem(cartItem: CartItem) {
        cartItems.remove(cartItem)
    }

    fun clear() {
        cartItems.clear()
    }
}
