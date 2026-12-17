package com.example.ecommerce.product;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ecommerce.category.Category;
import com.example.ecommerce.category.CategoryRepository;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class ProductRepositoryTest {

  @Autowired private ProductRepository productRepository;
  @Autowired private CategoryRepository categoryRepository;
  @Autowired private EntityManager em;

  @Test
  void search_categoryId로_필터링한다() {
    Category electronics = categoryRepository.save(Category.builder().name("전자기기").build());
    Category fashion = categoryRepository.save(Category.builder().name("패션").build());
    productRepository.save(product("키보드", electronics));
    productRepository.save(product("마우스", electronics));
    productRepository.save(product("청바지", fashion));

    Page<Product> result =
        productRepository.search(electronics.getId(), null, PageRequest.of(0, 10));

    assertThat(result.getContent()).hasSize(2);
    assertThat(result.getContent())
        .allMatch(p -> p.getCategory().getId().equals(electronics.getId()));
  }

  @Test
  void search_keyword로_필터링한다() {
    Category category = categoryRepository.save(Category.builder().name("패션").build());
    productRepository.save(product("데님 청바지", category));
    productRepository.save(product("면 반팔 티셔츠", category));

    Page<Product> result = productRepository.search(null, "청바지", PageRequest.of(0, 10));

    assertThat(result.getContent()).hasSize(1);
    assertThat(result.getContent().get(0).getName()).isEqualTo("데님 청바지");
  }

  @Test
  void search_조건이_없으면_전체_상품을_조회한다() {
    Category category = categoryRepository.save(Category.builder().name("패션").build());
    productRepository.save(product("데님 청바지", category));
    productRepository.save(product("면 반팔 티셔츠", category));

    Page<Product> result = productRepository.search(null, null, PageRequest.of(0, 10));

    assertThat(result.getContent()).hasSize(2);
  }

  @Test
  void search_페이징이_정상적으로_동작한다() {
    Category category = categoryRepository.save(Category.builder().name("전자기기").build());
    for (int i = 0; i < 5; i++) {
      productRepository.save(product("상품" + i, category));
    }

    Page<Product> result = productRepository.search(null, null, PageRequest.of(0, 2));

    assertThat(result.getContent()).hasSize(2);
    assertThat(result.getTotalElements()).isEqualTo(5);
    assertThat(result.getTotalPages()).isEqualTo(3);
  }

  @Test
  void search_카테고리를_함께_조회해_N_1_쿼리가_발생하지_않는다() {
    Category category = categoryRepository.save(Category.builder().name("전자기기").build());
    productRepository.save(product("키보드", category));
    productRepository.save(product("마우스", category));
    em.flush();
    em.clear();

    Statistics statistics =
        em.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
    statistics.clear();

    Page<Product> result = productRepository.search(null, null, PageRequest.of(0, 10));
    result.getContent().forEach(p -> p.getCategory().getName());

    assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
  }

  private Product product(String name, Category category) {
    return Product.builder()
        .name(name)
        .description("설명")
        .price(10000)
        .stock(10)
        .category(category)
        .build();
  }
}
