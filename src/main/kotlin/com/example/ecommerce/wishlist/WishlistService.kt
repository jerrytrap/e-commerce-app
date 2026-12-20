package com.example.ecommerce.wishlist

import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.product.ProductService
import com.example.ecommerce.wishlist.dto.WishlistResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class WishlistService(
    private val wishlistRepository: WishlistRepository,
    private val memberRepository: MemberRepository,
    private val productService: ProductService,
) {
    fun getWishlist(memberId: Long): List<WishlistResponse> =
        wishlistRepository.findAllByMemberIdWithProduct(memberId).map(WishlistResponse::from)

    @Transactional
    fun addProduct(
        memberId: Long,
        productId: Long,
    ) {
        if (wishlistRepository.existsByMemberIdAndProductId(memberId, productId)) {
            throw BusinessException(ErrorCode.ALREADY_WISHLISTED)
        }

        val member =
            memberRepository
                .findById(memberId)
                .orElseThrow { BusinessException(ErrorCode.MEMBER_NOT_FOUND) }
        val product = productService.findProduct(productId)

        wishlistRepository.save(Wishlist(member = member, product = product))
    }

    @Transactional
    fun removeProduct(
        memberId: Long,
        productId: Long,
    ) {
        val wishlist =
            wishlistRepository
                .findByMemberIdAndProductId(memberId, productId)
                .orElseThrow { BusinessException(ErrorCode.WISHLIST_NOT_FOUND) }
        wishlistRepository.delete(wishlist)
    }
}
