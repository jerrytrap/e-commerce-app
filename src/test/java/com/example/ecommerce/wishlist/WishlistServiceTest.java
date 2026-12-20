package com.example.ecommerce.wishlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;
import com.example.ecommerce.wishlist.dto.WishlistResponse;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

  @Mock private WishlistRepository wishlistRepository;
  @Mock private MemberRepository memberRepository;
  @Mock private ProductService productService;

  @InjectMocks private WishlistService wishlistService;

  @Test
  void addProduct_이미_찜한_상품이면_예외가_발생한다() {
    given(wishlistRepository.existsByMemberIdAndProductId(10L, 1L)).willReturn(true);

    assertThatThrownBy(() -> wishlistService.addProduct(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ALREADY_WISHLISTED);
  }

  @Test
  void addProduct_정상_요청이면_찜목록에_저장한다() {
    Member member = member(10L);
    Product product = product();
    given(wishlistRepository.existsByMemberIdAndProductId(10L, 1L)).willReturn(false);
    given(memberRepository.findById(10L)).willReturn(Optional.of(member));
    given(productService.findProduct(1L)).willReturn(product);

    wishlistService.addProduct(10L, 1L);

    verify(wishlistRepository).save(org.mockito.ArgumentMatchers.any(Wishlist.class));
  }

  @Test
  void removeProduct_찜하지_않은_상품이면_예외가_발생한다() {
    given(wishlistRepository.findByMemberIdAndProductId(10L, 1L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> wishlistService.removeProduct(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.WISHLIST_NOT_FOUND);

    verify(wishlistRepository, never()).delete(org.mockito.ArgumentMatchers.any(Wishlist.class));
  }

  @Test
  void removeProduct_정상_요청이면_삭제한다() {
    Wishlist wishlist = Wishlist.builder().member(member(10L)).product(product()).build();
    given(wishlistRepository.findByMemberIdAndProductId(10L, 1L)).willReturn(Optional.of(wishlist));

    wishlistService.removeProduct(10L, 1L);

    verify(wishlistRepository).delete(wishlist);
  }

  @Test
  void getWishlist_회원의_찜목록을_반환한다() {
    Wishlist wishlist = Wishlist.builder().member(member(10L)).product(product()).build();
    given(wishlistRepository.findAllByMemberIdWithProduct(10L)).willReturn(List.of(wishlist));

    List<WishlistResponse> result = wishlistService.getWishlist(10L);

    assertThat(result).hasSize(1);
    assertThat(result.get(0).productName()).isEqualTo("키보드");
  }

  private Member member(Long id) {
    Member member =
        Member.builder()
            .email("test@example.com")
            .password("encoded")
            .name("테스터")
            .role(MemberRole.USER)
            .build();
    ReflectionTestUtils.setField(member, "id", id);
    return member;
  }

  private Product product() {
    Category category = Category.builder().name("전자기기").build();
    Product product =
        Product.builder()
            .name("키보드")
            .description("설명")
            .price(10000)
            .stock(10)
            .category(category)
            .build();
    ReflectionTestUtils.setField(product, "id", 1L);
    return product;
  }
}
