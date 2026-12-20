package com.example.ecommerce.wishlist

import com.example.ecommerce.category.Category
import com.example.ecommerce.category.CategoryRepository
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.product.Product
import com.example.ecommerce.product.ProductRepository
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.hibernate.SessionFactory
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.test.context.TestPropertySource

@DataJpaTest
@TestPropertySource(properties = ["spring.jpa.properties.hibernate.generate_statistics=true"])
class WishlistRepositoryTest {
    @Autowired
    private lateinit var wishlistRepository: WishlistRepository

    @Autowired
    private lateinit var memberRepository: MemberRepository

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Autowired
    private lateinit var productRepository: ProductRepository

    @Autowired
    private lateinit var em: EntityManager

    @Test
    fun `save_같은_회원이_같은_상품을_중복으로_찜할_수_없다`() {
        val member = memberRepository.save(member())
        val product = productRepository.save(product())
        wishlistRepository.save(Wishlist(member = member, product = product))

        assertThatThrownBy {
            wishlistRepository.save(Wishlist(member = member, product = product))
            em.flush()
        }.isInstanceOf(DataIntegrityViolationException::class.java)
    }

    @Test
    fun `findAllByMemberIdWithProduct_상품_정보와_함께_조회한다`() {
        val member = memberRepository.save(member())
        val product = productRepository.save(product())
        wishlistRepository.save(Wishlist(member = member, product = product))

        val result = wishlistRepository.findAllByMemberIdWithProduct(member.id)

        assertThat(result).hasSize(1)
        assertThat(result[0].product.name).isEqualTo("키보드")
    }

    @Test
    fun `findAllByMemberIdWithProduct_상품을_함께_조회해_N_1_쿼리가_발생하지_않는다`() {
        val member = memberRepository.save(member())
        val category = categoryRepository.save(Category(name = "전자기기"))
        val product1 = productRepository.save(product(category))
        val product2 = productRepository.save(product(category))
        wishlistRepository.save(Wishlist(member = member, product = product1))
        wishlistRepository.save(Wishlist(member = member, product = product2))
        em.flush()
        em.clear()

        val statistics = em.entityManagerFactory.unwrap(SessionFactory::class.java).statistics
        statistics.clear()

        val result = wishlistRepository.findAllByMemberIdWithProduct(member.id)
        result.forEach { it.product.name }

        assertThat(statistics.prepareStatementCount).isEqualTo(1)
    }

    private fun member(): Member = Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)

    private fun product(): Product {
        val category = categoryRepository.save(Category(name = "전자기기"))
        return product(category)
    }

    private fun product(category: Category): Product =
        Product(name = "키보드", description = "설명", price = 10000, stock = 10, category = category)
}
