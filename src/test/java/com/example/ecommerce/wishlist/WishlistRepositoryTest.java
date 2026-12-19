package com.example.ecommerce.wishlist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.category.CategoryRepository;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class WishlistRepositoryTest {

  @Autowired private WishlistRepository wishlistRepository;
  @Autowired private MemberRepository memberRepository;
  @Autowired private CategoryRepository categoryRepository;
  @Autowired private ProductRepository productRepository;
  @Autowired private EntityManager em;

  @Test
  void save_같은_회원이_같은_상품을_중복으로_찜할_수_없다() {
    Member member = memberRepository.save(member());
    Product product = productRepository.save(product());
    wishlistRepository.save(Wishlist.builder().member(member).product(product).build());

    assertThatThrownBy(
            () -> {
              wishlistRepository.save(Wishlist.builder().member(member).product(product).build());
              em.flush();
            })
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void findAllByMemberIdWithProduct_상품_정보와_함께_조회한다() {
    Member member = memberRepository.save(member());
    Product product = productRepository.save(product());
    wishlistRepository.save(Wishlist.builder().member(member).product(product).build());

    var result = wishlistRepository.findAllByMemberIdWithProduct(member.getId());

    assertThat(result).hasSize(1);
    assertThat(result.get(0).getProduct().getName()).isEqualTo("키보드");
  }

  @Test
  void findAllByMemberIdWithProduct_상품을_함께_조회해_N_1_쿼리가_발생하지_않는다() {
    Member member = memberRepository.save(member());
    Category category = categoryRepository.save(Category.builder().name("전자기기").build());
    Product product1 = productRepository.save(product(category));
    Product product2 = productRepository.save(product(category));
    wishlistRepository.save(Wishlist.builder().member(member).product(product1).build());
    wishlistRepository.save(Wishlist.builder().member(member).product(product2).build());
    em.flush();
    em.clear();

    Statistics statistics =
        em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
    statistics.clear();

    var result = wishlistRepository.findAllByMemberIdWithProduct(member.getId());
    result.forEach(w -> w.getProduct().getName());

    assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
  }

  private Member member() {
    return Member.builder()
        .email("test@example.com")
        .password("encoded")
        .name("테스터")
        .role(MemberRole.USER)
        .build();
  }

  private Product product() {
    Category category = categoryRepository.save(Category.builder().name("전자기기").build());
    return product(category);
  }

  private Product product(Category category) {
    return Product.builder()
        .name("키보드")
        .description("설명")
        .price(10000)
        .stock(10)
        .category(category)
        .build();
  }
}
