package com.example.ecommerce.wishlist;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.security.CustomUserDetails;
import com.example.ecommerce.security.CustomUserDetailsService;
import com.example.ecommerce.security.JwtTokenProvider;
import com.example.ecommerce.wishlist.dto.WishlistResponse;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WishlistController.class)
@AutoConfigureMockMvc(addFilters = false)
class WishlistControllerTest {

  @Autowired private MockMvc mockMvc;

  @MockBean private WishlistService wishlistService;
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
  void getWishlist_찜목록을_조회하면_200을_응답한다() throws Exception {
    WishlistResponse response = new WishlistResponse(1L, 1L, "키보드", 10000, LocalDateTime.now());
    given(wishlistService.getWishlist(10L)).willReturn(List.of(response));

    mockMvc
        .perform(get("/api/wishlist"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].productName").value("키보드"));
  }

  @Test
  void addProduct_정상_요청이면_201을_응답한다() throws Exception {
    mockMvc.perform(post("/api/wishlist/products/{productId}", 1L)).andExpect(status().isCreated());

    verify(wishlistService).addProduct(eq(10L), eq(1L));
  }

  @Test
  void addProduct_이미_찜한_상품이면_409를_응답한다() throws Exception {
    org.mockito.BDDMockito.willThrow(new BusinessException(ErrorCode.ALREADY_WISHLISTED))
        .given(wishlistService)
        .addProduct(10L, 1L);

    mockMvc
        .perform(post("/api/wishlist/products/{productId}", 1L))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.code").value(ErrorCode.ALREADY_WISHLISTED.name()));
  }

  @Test
  void removeProduct_정상_요청이면_204를_응답한다() throws Exception {
    mockMvc
        .perform(delete("/api/wishlist/products/{productId}", 1L))
        .andExpect(status().isNoContent());

    verify(wishlistService).removeProduct(eq(10L), eq(1L));
  }
}
