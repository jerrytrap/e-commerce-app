package com.example.ecommerce.address;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ecommerce.address.dto.AddressRequest;
import com.example.ecommerce.address.dto.AddressResponse;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.security.CustomUserDetailsService;
import com.example.ecommerce.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AddressController.class)
@AutoConfigureMockMvc(addFilters = false)
class AddressControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockBean private AddressService addressService;
  @MockBean private JwtTokenProvider jwtTokenProvider;
  @MockBean private CustomUserDetailsService customUserDetailsService;

  @BeforeEach
  void setUp() {
    Member member =
        Member.builder()
            .email("test@example.com")
            .password("encoded")
            .name("테스터")
            .role(MemberRole.USER)
            .build();
    ReflectionTestUtils.setField(member, "id", 10L);
    CustomUserDetails userDetails = new CustomUserDetails(member);

    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()));
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void getAddresses_배송지_목록을_조회하면_200을_응답한다() throws Exception {
    AddressResponse response =
        new AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);
    given(addressService.getAddresses(10L)).willReturn(List.of(response));

    mockMvc
        .perform(get("/api/addresses"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].recipientName").value("홍길동"));
  }

  @Test
  void getAddress_본인_소유의_배송지이면_200을_응답한다() throws Exception {
    AddressResponse response =
        new AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);
    given(addressService.getAddress(10L, 1L)).willReturn(response);

    mockMvc
        .perform(get("/api/addresses/{addressId}", 1L))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.recipientName").value("홍길동"));
  }

  @Test
  void getAddress_다른_회원의_배송지이면_404를_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
        .given(addressService)
        .getAddress(10L, 1L);

    mockMvc
        .perform(get("/api/addresses/{addressId}", 1L))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name()));
  }

  @Test
  void setDefaultAddress_본인_소유의_배송지이면_200을_응답한다() throws Exception {
    AddressResponse response =
        new AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);
    given(addressService.setDefaultAddress(10L, 1L)).willReturn(response);

    mockMvc
        .perform(patch("/api/addresses/{addressId}/default", 1L))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.isDefault").value(true));
  }

  @Test
  void setDefaultAddress_다른_회원의_배송지이면_404를_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
        .given(addressService)
        .setDefaultAddress(10L, 1L);

    mockMvc
        .perform(patch("/api/addresses/{addressId}/default", 1L))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name()));
  }

  @Test
  void addAddress_정상_요청이면_201을_응답한다() throws Exception {
    AddressRequest request = request();
    AddressResponse response =
        new AddressResponse(1L, "홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);
    given(addressService.addAddress(eq(10L), any(AddressRequest.class))).willReturn(response);

    mockMvc
        .perform(
            post("/api/addresses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.recipientName").value("홍길동"));
  }

  @Test
  void addAddress_수령인_이름이_없으면_400을_응답한다() throws Exception {
    AddressRequest invalidRequest =
        new AddressRequest(null, "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);

    mockMvc
        .perform(
            post("/api/addresses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void addAddress_연락처_형식이_올바르지_않으면_400을_응답한다() throws Exception {
    AddressRequest invalidRequest =
        new AddressRequest("홍길동", "01012345678", "12345", "서울시 강남구", "101동 101호", true);

    mockMvc
        .perform(
            post("/api/addresses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void addAddress_우편번호_형식이_올바르지_않으면_400을_응답한다() throws Exception {
    AddressRequest invalidRequest =
        new AddressRequest("홍길동", "010-1234-5678", "1234", "서울시 강남구", "101동 101호", true);

    mockMvc
        .perform(
            post("/api/addresses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
        .andExpect(status().isBadRequest());
  }

  @Test
  void addAddress_배송지_개수_제한을_초과하면_400을_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_LIMIT_EXCEEDED))
        .given(addressService)
        .addAddress(eq(10L), any(AddressRequest.class));

    mockMvc
        .perform(
            post("/api/addresses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_LIMIT_EXCEEDED.name()));
  }

  @Test
  void updateAddress_존재하지_않는_배송지이면_404를_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
        .given(addressService)
        .updateAddress(eq(10L), eq(1L), any(AddressRequest.class));

    mockMvc
        .perform(
            put("/api/addresses/{addressId}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name()));
  }

  @Test
  void updateAddress_다른_회원의_배송지이면_404를_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
        .given(addressService)
        .updateAddress(eq(10L), eq(1L), any(AddressRequest.class));

    mockMvc
        .perform(
            put("/api/addresses/{addressId}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name()));
  }

  @Test
  void deleteAddress_정상_요청이면_204를_응답한다() throws Exception {
    mockMvc.perform(delete("/api/addresses/{addressId}", 1L)).andExpect(status().isNoContent());

    verify(addressService).deleteAddress(eq(10L), eq(1L));
  }

  @Test
  void deleteAddress_다른_회원의_배송지이면_404를_응답한다() throws Exception {
    willThrow(new BusinessException(ErrorCode.ADDRESS_NOT_FOUND))
        .given(addressService)
        .deleteAddress(eq(10L), eq(1L));

    mockMvc
        .perform(delete("/api/addresses/{addressId}", 1L))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.ADDRESS_NOT_FOUND.name()));
  }

  private AddressRequest request() {
    return new AddressRequest("홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", true);
  }
}
