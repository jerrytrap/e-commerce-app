package com.example.ecommerce.product

import com.example.ecommerce.category.Category
import com.example.ecommerce.category.CategoryRepository
import jakarta.persistence.EntityManager
import org.assertj.core.api.Assertions.assertThat
import org.hibernate.SessionFactory
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.test.context.TestPropertySource

@DataJpaTest
@TestPropertySource(properties = ["spring.jpa.properties.hibernate.generate_statistics=true"])
class ProductRepositoryTest {
    @Autowired
    private lateinit var productRepository: ProductRepository

    @Autowired
    private lateinit var categoryRepository: CategoryRepository

    @Autowired
    private lateinit var em: EntityManager

    @Test
    fun `search_categoryId로_필터링한다`() {
        val electronics = categoryRepository.save(Category(name = "전자기기"))
        val fashion = categoryRepository.save(Category(name = "패션"))
        productRepository.save(product("키보드", electronics))
        productRepository.save(product("마우스", electronics))
        productRepository.save(product("청바지", fashion))

        val result: Page<Product> = productRepository.search(electronics.id, null, PageRequest.of(0, 10))

        assertThat(result.content).hasSize(2)
        assertThat(result.content).allMatch { it.category.id == electronics.id }
    }

    @Test
    fun `search_keyword로_필터링한다`() {
        val category = categoryRepository.save(Category(name = "패션"))
        productRepository.save(product("데님 청바지", category))
        productRepository.save(product("면 반팔 티셔츠", category))

        val result = productRepository.search(null, "청바지", PageRequest.of(0, 10))

        assertThat(result.content).hasSize(1)
        assertThat(result.content[0].name).isEqualTo("데님 청바지")
    }

    @Test
    fun `search_조건이_없으면_전체_상품을_조회한다`() {
        val category = categoryRepository.save(Category(name = "패션"))
        productRepository.save(product("데님 청바지", category))
        productRepository.save(product("면 반팔 티셔츠", category))

        val result = productRepository.search(null, null, PageRequest.of(0, 10))

        assertThat(result.content).hasSize(2)
    }

    @Test
    fun `search_페이징이_정상적으로_동작한다`() {
        val category = categoryRepository.save(Category(name = "전자기기"))
        for (i in 0 until 5) {
            productRepository.save(product("상품$i", category))
        }

        val result = productRepository.search(null, null, PageRequest.of(0, 2))

        assertThat(result.content).hasSize(2)
        assertThat(result.totalElements).isEqualTo(5)
        assertThat(result.totalPages).isEqualTo(3)
    }

    @Test
    fun `search_카테고리를_함께_조회해_N_1_쿼리가_발생하지_않는다`() {
        val category = categoryRepository.save(Category(name = "전자기기"))
        productRepository.save(product("키보드", category))
        productRepository.save(product("마우스", category))
        em.flush()
        em.clear()

        val statistics = em.entityManagerFactory.unwrap(SessionFactory::class.java).statistics
        statistics.clear()

        val result = productRepository.search(null, null, PageRequest.of(0, 10))
        result.content.forEach { it.category.name }

        assertThat(statistics.prepareStatementCount).isEqualTo(1)
    }

    private fun product(
        name: String,
        category: Category,
    ): Product = Product(name = name, description = "설명", price = 10000, stock = 10, category = category)
}
