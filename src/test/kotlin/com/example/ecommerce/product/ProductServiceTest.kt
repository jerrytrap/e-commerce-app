package com.example.ecommerce.product

import com.example.ecommerce.category.Category
import com.example.ecommerce.category.CategoryRepository
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.product.dto.ProductRequest
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.springframework.test.util.ReflectionTestUtils
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class ProductServiceTest {
    @Mock
    private lateinit var productRepository: ProductRepository

    @Mock
    private lateinit var categoryRepository: CategoryRepository

    @InjectMocks
    private lateinit var productService: ProductService

    @Test
    fun `createProduct_존재하지_않는_카테고리면_예외가_발생한다`() {
        val request = ProductRequest("키보드", "설명", 10000, 5, 1L)
        given(categoryRepository.findById(1L)).willReturn(Optional.empty())

        assertThatThrownBy { productService.createProduct(request) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND)
    }

    @Test
    fun `createProduct_정상_요청이면_카테고리가_반영된_상품을_생성한다`() {
        val category = Category(name = "전자기기")
        ReflectionTestUtils.setField(category, "id", 1L)
        given(categoryRepository.findById(1L)).willReturn(Optional.of(category))
        given(productRepository.save(any())).willAnswer { it.getArgument(0) }

        val request = ProductRequest("키보드", "설명", 10000, 5, 1L)
        val response = productService.createProduct(request)

        assertThat(response.categoryId).isEqualTo(1L)
        assertThat(response.categoryName).isEqualTo("전자기기")
    }

    @Test
    fun `updateProduct_존재하지_않는_상품이면_예외가_발생한다`() {
        val request = ProductRequest("상품", "설명", 1000, 10, 1L)
        given(productRepository.findById(1L)).willReturn(Optional.empty())

        assertThatThrownBy { productService.updateProduct(1L, request) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND)
    }

    @Test
    fun `updateProduct_존재하지_않는_카테고리면_예외가_발생한다`() {
        val category = Category(name = "전자기기")
        val product = Product(name = "키보드", description = "설명", price = 10000, stock = 5, category = category)
        given(productRepository.findById(1L)).willReturn(Optional.of(product))
        given(categoryRepository.findById(2L)).willReturn(Optional.empty())

        val request = ProductRequest("키보드", "설명", 10000, 5, 2L)

        assertThatThrownBy { productService.updateProduct(1L, request) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND)
    }
}
