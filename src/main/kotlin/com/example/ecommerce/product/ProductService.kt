package com.example.ecommerce.product

import com.example.ecommerce.category.Category
import com.example.ecommerce.category.CategoryRepository
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.product.dto.ProductRequest
import com.example.ecommerce.product.dto.ProductResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ProductService(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
) {
    @Transactional
    fun createProduct(request: ProductRequest): ProductResponse {
        val category = findCategory(request.categoryId!!)
        val product =
            Product(
                name = request.name!!,
                description = request.description,
                price = request.price!!,
                stock = request.stock!!,
                category = category,
            )
        productRepository.save(product)
        return ProductResponse.from(product)
    }

    fun getProducts(
        categoryId: Long?,
        keyword: String?,
        pageable: Pageable,
    ): Page<ProductResponse> = productRepository.search(categoryId, keyword, pageable).map(ProductResponse::from)

    fun getProduct(productId: Long): ProductResponse = ProductResponse.from(findProduct(productId))

    @Transactional
    fun updateProduct(
        productId: Long,
        request: ProductRequest,
    ): ProductResponse {
        val product = findProduct(productId)
        val category = findCategory(request.categoryId!!)
        product.update(request.name!!, request.description, request.price!!, request.stock!!, category)
        return ProductResponse.from(product)
    }

    @Transactional
    fun deleteProduct(productId: Long) {
        val product = findProduct(productId)
        productRepository.delete(product)
    }

    fun findProduct(productId: Long): Product =
        productRepository
            .findById(productId)
            .orElseThrow { BusinessException(ErrorCode.PRODUCT_NOT_FOUND) }

    private fun findCategory(categoryId: Long): Category =
        categoryRepository
            .findById(categoryId)
            .orElseThrow { BusinessException(ErrorCode.CATEGORY_NOT_FOUND) }
}
