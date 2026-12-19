package com.example.ecommerce.wishlist;

import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductService;
import com.example.ecommerce.wishlist.dto.WishlistResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishlistService {

  private final WishlistRepository wishlistRepository;
  private final MemberRepository memberRepository;
  private final ProductService productService;

  public List<WishlistResponse> getWishlist(Long memberId) {
    return wishlistRepository.findAllByMemberIdWithProduct(memberId).stream()
        .map(WishlistResponse::from)
        .toList();
  }

  @Transactional
  public void addProduct(Long memberId, Long productId) {
    if (wishlistRepository.existsByMemberIdAndProductId(memberId, productId)) {
      throw new BusinessException(ErrorCode.ALREADY_WISHLISTED);
    }

    Member member =
        memberRepository
            .findById(memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    Product product = productService.findProduct(productId);

    wishlistRepository.save(Wishlist.builder().member(member).product(product).build());
  }

  @Transactional
  public void removeProduct(Long memberId, Long productId) {
    Wishlist wishlist =
        wishlistRepository
            .findByMemberIdAndProductId(memberId, productId)
            .orElseThrow(() -> new BusinessException(ErrorCode.WISHLIST_NOT_FOUND));
    wishlistRepository.delete(wishlist);
  }
}
