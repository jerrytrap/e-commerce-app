package com.example.ecommerce.product;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.product.dto.ProductRequest;
import com.example.ecommerce.product.dto.ProductResponse;
import com.example.ecommerce.security.CustomUserDetailsService;
import com.example.ecommerce.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;

  @MockBean private ProductService productService;
  @MockBean private JwtTokenProvider jwtTokenProvider;
  @MockBean private CustomUserDetailsService customUserDetailsService;

  @Test
  void getProducts_요청_파라미터를_service에_전달하고_200을_응답한다() throws Exception {
    ProductResponse response = productResponse();
    Page<ProductResponse> page = new PageImpl<>(List.of(response));
    given(productService.getProducts(eq(1L), eq("키보드"), any(Pageable.class))).willReturn(page);

    mockMvc
        .perform(get("/api/products").param("categoryId", "1").param("keyword", "키보드"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].name").value("키보드"));

    verify(productService).getProducts(eq(1L), eq("키보드"), any(Pageable.class));
  }

  @Test
  void getProduct_정상_조회시_200을_응답한다() throws Exception {
    given(productService.getProduct(1L)).willReturn(productResponse());

    mockMvc
        .perform(get("/api/products/{productId}", 1L))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("키보드"));
  }

  @Test
  void createProduct_필수값이_비어있으면_400을_응답한다() throws Exception {
    String invalidRequestJson =
        "{\"description\":\"설명\",\"price\":1000,\"stock\":10,\"categoryId\":1}";

    mockMvc
        .perform(
            post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequestJson))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.code").value(ErrorCode.INVALID_INPUT_VALUE.name()));
  }

  @Test
  void createProduct_존재하지_않는_카테고리면_404를_응답한다() throws Exception {
    given(productService.createProduct(any(ProductRequest.class)))
        .willThrow(new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    ProductRequest request = new ProductRequest("키보드", "설명", 10000, 5, 999L);

    mockMvc
        .perform(
            post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.CATEGORY_NOT_FOUND.name()));
  }

  @Test
  void updateProduct_존재하지_않는_카테고리면_404를_응답한다() throws Exception {
    given(productService.updateProduct(eq(1L), any(ProductRequest.class)))
        .willThrow(new BusinessException(ErrorCode.CATEGORY_NOT_FOUND));
    ProductRequest request = new ProductRequest("키보드", "설명", 10000, 5, 999L);

    mockMvc
        .perform(
            put("/api/products/{productId}", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.code").value(ErrorCode.CATEGORY_NOT_FOUND.name()));
  }

  @Test
  void deleteProduct_정상_삭제시_204를_응답한다() throws Exception {
    mockMvc.perform(delete("/api/products/{productId}", 1L)).andExpect(status().isNoContent());

    verify(productService).deleteProduct(1L);
  }

  private ProductResponse productResponse() {
    return new ProductResponse(1L, "키보드", "설명", 10000, 5, 1L, "전자기기", LocalDateTime.now());
  }
}
