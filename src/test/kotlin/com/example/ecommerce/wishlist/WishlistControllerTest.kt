package com.example.ecommerce.wishlist

import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.security.CustomUserDetails
import com.example.ecommerce.security.CustomUserDetailsService
import com.example.ecommerce.security.JwtTokenProvider
import com.example.ecommerce.wishlist.dto.WishlistResponse
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willThrow
import org.mockito.Mockito.verify
import org.mockito.kotlin.eq
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.util.ReflectionTestUtils
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.LocalDateTime

@WebMvcTest(WishlistController::class)
@AutoConfigureMockMvc(addFilters = false)
class WishlistControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var wishlistService: WishlistService

    @MockBean
    private lateinit var jwtTokenProvider: JwtTokenProvider

    @MockBean
    private lateinit var customUserDetailsService: CustomUserDetailsService

    @BeforeEach
    fun setUp() {
        val member =
            Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)
        ReflectionTestUtils.setField(member, "id", 10L)
        val userDetails = CustomUserDetails(member)

        SecurityContextHolder.getContext().authentication =
            UsernamePasswordAuthenticationToken(userDetails, null, userDetails.authorities)
    }

    @AfterEach
    fun tearDown() {
        SecurityContextHolder.clearContext()
    }

    @Test
    fun `getWishlist_찜목록을_조회하면_200을_응답한다`() {
        val response = WishlistResponse(1L, 1L, "키보드", 10000, LocalDateTime.now())
        given(wishlistService.getWishlist(10L)).willReturn(listOf(response))

        mockMvc
            .perform(get("/api/wishlist"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].productName").value("키보드"))
    }

    @Test
    fun `addProduct_정상_요청이면_201을_응답한다`() {
        mockMvc.perform(post("/api/wishlist/products/{productId}", 1L)).andExpect(status().isCreated)

        verify(wishlistService).addProduct(eq(10L), eq(1L))
    }

    @Test
    fun `addProduct_이미_찜한_상품이면_409를_응답한다`() {
        willThrow(BusinessException(ErrorCode.ALREADY_WISHLISTED))
            .given(wishlistService)
            .addProduct(10L, 1L)

        mockMvc
            .perform(post("/api/wishlist/products/{productId}", 1L))
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.code").value(ErrorCode.ALREADY_WISHLISTED.name))
    }

    @Test
    fun `removeProduct_정상_요청이면_204를_응답한다`() {
        mockMvc
            .perform(delete("/api/wishlist/products/{productId}", 1L))
            .andExpect(status().isNoContent)

        verify(wishlistService).removeProduct(eq(10L), eq(1L))
    }
}
