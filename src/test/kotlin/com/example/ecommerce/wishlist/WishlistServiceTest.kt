package com.example.ecommerce.wishlist

import com.example.ecommerce.category.Category
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.product.Product
import com.example.ecommerce.product.ProductService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.springframework.test.util.ReflectionTestUtils
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class WishlistServiceTest {
    @Mock
    private lateinit var wishlistRepository: WishlistRepository

    @Mock
    private lateinit var memberRepository: MemberRepository

    @Mock
    private lateinit var productService: ProductService

    @InjectMocks
    private lateinit var wishlistService: WishlistService

    @Test
    fun `addProduct_이미_찜한_상품이면_예외가_발생한다`() {
        given(wishlistRepository.existsByMemberIdAndProductId(10L, 1L)).willReturn(true)

        assertThatThrownBy { wishlistService.addProduct(10L, 1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ALREADY_WISHLISTED)
    }

    @Test
    fun `addProduct_정상_요청이면_찜목록에_저장한다`() {
        val member = member(10L)
        val product = product()
        given(wishlistRepository.existsByMemberIdAndProductId(10L, 1L)).willReturn(false)
        given(memberRepository.findById(10L)).willReturn(Optional.of(member))
        given(productService.findProduct(1L)).willReturn(product)

        wishlistService.addProduct(10L, 1L)

        verify(wishlistRepository).save(any())
    }

    @Test
    fun `removeProduct_찜하지_않은_상품이면_예외가_발생한다`() {
        given(wishlistRepository.findByMemberIdAndProductId(10L, 1L)).willReturn(Optional.empty())

        assertThatThrownBy { wishlistService.removeProduct(10L, 1L) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.WISHLIST_NOT_FOUND)

        verify(wishlistRepository, never()).delete(any())
    }

    @Test
    fun `removeProduct_정상_요청이면_삭제한다`() {
        val wishlist = Wishlist(member = member(10L), product = product())
        given(wishlistRepository.findByMemberIdAndProductId(10L, 1L)).willReturn(Optional.of(wishlist))

        wishlistService.removeProduct(10L, 1L)

        verify(wishlistRepository).delete(wishlist)
    }

    @Test
    fun `getWishlist_회원의_찜목록을_반환한다`() {
        val wishlist = Wishlist(member = member(10L), product = product())
        given(wishlistRepository.findAllByMemberIdWithProduct(10L)).willReturn(listOf(wishlist))

        val result = wishlistService.getWishlist(10L)

        assertThat(result).hasSize(1)
        assertThat(result[0].productName).isEqualTo("키보드")
    }

    private fun member(id: Long): Member {
        val member =
            Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)
        ReflectionTestUtils.setField(member, "id", id)
        return member
    }

    private fun product(): Product {
        val category = Category(name = "전자기기")
        val product = Product(name = "키보드", description = "설명", price = 10000, stock = 10, category = category)
        ReflectionTestUtils.setField(product, "id", 1L)
        return product
    }
}
