package com.example.ecommerce.cart

import com.example.ecommerce.cart.dto.CartItemAddRequest
import com.example.ecommerce.cart.dto.CartResponse
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.product.ProductService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CartService(
    private val cartRepository: CartRepository,
    private val cartItemRepository: CartItemRepository,
    private val productService: ProductService,
) {
    fun getCart(memberId: Long): CartResponse = CartResponse.from(findCartByMemberId(memberId))

    @Transactional
    fun addItem(
        memberId: Long,
        request: CartItemAddRequest,
    ): CartResponse {
        val cart = findCartByMemberId(memberId)
        val product = productService.findProduct(request.productId!!)
        cart.addItem(product, request.quantity!!)
        return CartResponse.from(cart)
    }

    @Transactional
    fun updateItemQuantity(
        memberId: Long,
        cartItemId: Long,
        quantity: Int,
    ): CartResponse {
        val cartItem = findOwnedCartItem(memberId, cartItemId)
        cartItem.changeQuantity(quantity)
        return CartResponse.from(cartItem.cart)
    }

    @Transactional
    fun removeItem(
        memberId: Long,
        cartItemId: Long,
    ) {
        val cartItem = findOwnedCartItem(memberId, cartItemId)
        cartItem.cart.removeItem(cartItem)
    }

    private fun findOwnedCartItem(
        memberId: Long,
        cartItemId: Long,
    ): CartItem {
        val cartItem =
            cartItemRepository
                .findById(cartItemId)
                .orElseThrow { BusinessException(ErrorCode.CART_ITEM_NOT_FOUND) }

        if (cartItem.cart.member.id != memberId) {
            throw BusinessException(ErrorCode.ACCESS_DENIED)
        }
        return cartItem
    }

    private fun findCartByMemberId(memberId: Long): Cart =
        cartRepository
            .findByMemberId(memberId)
            .orElseThrow { BusinessException(ErrorCode.MEMBER_NOT_FOUND) }
}
