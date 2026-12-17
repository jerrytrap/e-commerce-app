package com.example.ecommerce.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.category.CategoryRepository;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.product.dto.ProductRequest;
import com.example.ecommerce.product.dto.ProductResponse;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

  @Mock private ProductRepository productRepository;
  @Mock private CategoryRepository categoryRepository;

  @InjectMocks private ProductService productService;

  @Test
  void createProduct_존재하지_않는_카테고리면_예외가_발생한다() {
    ProductRequest request = new ProductRequest("키보드", "설명", 10000, 5, 1L);
    given(categoryRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> productService.createProduct(request))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);
  }

  @Test
  void createProduct_정상_요청이면_카테고리가_반영된_상품을_생성한다() {
    Category category = Category.builder().name("전자기기").build();
    ReflectionTestUtils.setField(category, "id", 1L);
    given(categoryRepository.findById(1L)).willReturn(Optional.of(category));
    given(productRepository.save(any(Product.class)))
        .willAnswer(invocation -> invocation.getArgument(0));

    ProductRequest request = new ProductRequest("키보드", "설명", 10000, 5, 1L);
    ProductResponse response = productService.createProduct(request);

    assertThat(response.categoryId()).isEqualTo(1L);
    assertThat(response.categoryName()).isEqualTo("전자기기");
  }

  @Test
  void updateProduct_존재하지_않는_상품이면_예외가_발생한다() {
    ProductRequest request = new ProductRequest("상품", "설명", 1000, 10, 1L);
    given(productRepository.findById(1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> productService.updateProduct(1L, request))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PRODUCT_NOT_FOUND);
  }

  @Test
  void updateProduct_존재하지_않는_카테고리면_예외가_발생한다() {
    Category category = Category.builder().name("전자기기").build();
    Product product =
        Product.builder()
            .name("키보드")
            .description("설명")
            .price(10000)
            .stock(5)
            .category(category)
            .build();
    given(productRepository.findById(1L)).willReturn(Optional.of(product));
    given(categoryRepository.findById(2L)).willReturn(Optional.empty());

    ProductRequest request = new ProductRequest("키보드", "설명", 10000, 5, 2L);

    assertThatThrownBy(() -> productService.updateProduct(1L, request))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_NOT_FOUND);
  }
}
