package com.example.ecommerce.address

import com.example.ecommerce.address.dto.AddressRequest
import com.example.ecommerce.address.dto.AddressResponse
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.security.CustomUserDetails
import com.example.ecommerce.security.CustomUserDetailsService
import com.example.ecommerce.security.JwtTokenProvider
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.BDDMockito.willThrow
import org.mockito.Mockito.verify
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.http.MediaType
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.test.util.ReflectionTestUtils
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@WebMvcTest(AddressController::class)
@AutoConfigureMockMvc(addFilters = false)
class AddressControllerTest {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @MockBean
    private lateinit var addressService: AddressService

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
    fun `getAddresses_배송지_목록을_조회하면_200을_응답한다`() {
        val response = AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true)
        given(addressService.getAddresses(10L)).willReturn(listOf(response))

        mockMvc
            .perform(get("/api/addresses"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].recipientName").value("홍길동"))
    }

    @Test
    fun `addAddress_정상_요청이면_201을_응답한다`() {
        val request = request()
        val response = AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true)
        given(addressService.addAddress(eq(10L), any())).willReturn(response)

        mockMvc
            .perform(
                post("/api/addresses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)),
            ).andExpect(status().isCreated)
            .andExpect(jsonPath("$.recipientName").value("홍길동"))
    }

    @Test
    fun `addAddress_수령인_이름이_없으면_400을_응답한다`() {
        val invalidRequest = request().copy(recipientName = null)

        mockMvc
            .perform(
                post("/api/addresses")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)),
            ).andExpect(status().isBadRequest)
    }

    @Test
    fun `updateAddress_존재하지_않는_배송지이면_404를_응답한다`() {
        willThrow(BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
            .given(addressService)
            .updateAddress(eq(10L), eq(1L), any())

        mockMvc
            .perform(
                put("/api/addresses/{addressId}", 1L)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request())),
            ).andExpect(status().isNotFound)
            .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name))
    }

    @Test
    fun `deleteAddress_정상_요청이면_204를_응답한다`() {
        mockMvc
            .perform(delete("/api/addresses/{addressId}", 1L))
            .andExpect(status().isNoContent)

        verify(addressService).deleteAddress(eq(10L), eq(1L))
    }

    private fun request(): AddressRequest =
        AddressRequest(
            recipientName = "홍길동",
            phone = "010-1234-5678",
            zipCode = "12345",
            address1 = "서울시 강남구",
            address2 = "101동 101호",
            isDefault = true,
        )
}
