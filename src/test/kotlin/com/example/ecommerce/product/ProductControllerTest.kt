package com.example.ecommerce.product

import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.product.dto.ProductRequest
import com.example.ecommerce.product.dto.ProductResponse
import com.example.ecommerce.security.CustomUserDetailsService
import com.example.ecommerce.security.JwtTokenProvider
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime

@WebMvcTest(ProductController::class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var productService: ProductService

    @MockBean
    private lateinit var jwtTokenProvider: JwtTokenProvider

    @MockBean
    private lateinit var customUserDetailsService: CustomUserDetailsService

    @Test
    fun `getProducts_요청_파라미터를_service에_전달하고_200을_응답한다`() {
        val response = productResponse()
        val page: Page<ProductResponse> = PageImpl(listOf(response))
        given(productService.getProducts(eq(1L), eq("키보드"), any())).willReturn(page)

        mockMvc
            .perform(get("/api/products").param("categoryId", "1").param("keyword", "키보드"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.content[0].name").value("키보드"))

        verify(productService).getProducts(eq(1L), eq("키보드"), any<Pageable>())
    }

    @Test
    fun `getProduct_정상_조회시_200을_응답한다`() {
        given(productService.getProduct(1L)).willReturn(productResponse())

        mockMvc
            .perform(get("/api/products/{productId}", 1L))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("키보드"))
    }

    @Test
    fun `createProduct_필수값이_비어있으면_400을_응답한다`() {
        val invalidRequestJson = "{\"description\":\"설명\",\"price\":1000,\"stock\":10,\"categoryId\":1}"

        mockMvc
            .perform(
                post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidRequestJson),
            ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.code").value(ErrorCode.INVALID_INPUT_VALUE.name))
    }

    @Test
    fun `createProduct_존재하지_않는_카테고리면_404를_응답한다`() {
        given(productService.createProduct(any())).willThrow(BusinessException(ErrorCode.CATEGORY_NOT_FOUND))
        val request = ProductRequest("키보드", "설명", 10000, 5, 999L)

        mockMvc
            .perform(
                post("/api/products")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)),
            ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value(ErrorCode.CATEGORY_NOT_FOUND.name))
    }

    @Test
    fun `updateProduct_존재하지_않는_카테고리면_404를_응답한다`() {
        given(productService.updateProduct(eq(1L), any()))
            .willThrow(BusinessException(ErrorCode.CATEGORY_NOT_FOUND))
        val request = ProductRequest("키보드", "설명", 10000, 5, 999L)

        mockMvc
            .perform(
                put("/api/products/{productId}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)),
            ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value(ErrorCode.CATEGORY_NOT_FOUND.name))
    }

    @Test
    fun `deleteProduct_정상_삭제시_204를_응답한다`() {
        mockMvc.perform(delete("/api/products/{productId}", 1L)).andExpect(status().isNoContent)

        verify(productService).deleteProduct(1L)
    }

    private fun productResponse() = ProductResponse(1L, "키보드", "설명", 10000, 5, 1L, "전자기기", LocalDateTime.now())
}
