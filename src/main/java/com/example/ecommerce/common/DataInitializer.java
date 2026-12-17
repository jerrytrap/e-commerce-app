package com.example.ecommerce.common;

import com.example.ecommerce.cart.Cart;
import com.example.ecommerce.cart.CartRepository;
import com.example.ecommerce.category.Category;
import com.example.ecommerce.category.CategoryRepository;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import com.example.ecommerce.product.Product;
import com.example.ecommerce.product.ProductRepository;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

  private final CategoryRepository categoryRepository;
  private final ProductRepository productRepository;
  private final MemberRepository memberRepository;
  private final CartRepository cartRepository;
  private final PasswordEncoder passwordEncoder;

  @Value("${ADMIN_EMAIL:admin@example.com}")
  private String adminEmail;

  @Value("${ADMIN_PASSWORD:admin1234!}")
  private String adminPassword;

  @Override
  @Transactional
  public void run(String... args) {
    if (productRepository.count() > 0) {
      return;
    }

    Map<String, Category> categories =
        List.of("전자기기", "패션", "식품", "도서", "뷰티").stream()
            .map(name -> Category.builder().name(name).build())
            .map(categoryRepository::save)
            .collect(Collectors.toMap(Category::getName, c -> c));

    List<Product> products =
        List.of(
            product("무선 이어폰", "노이즈 캔슬링 지원 블루투스 이어폰", 89000, 50, categories.get("전자기기")),
            product("기계식 키보드", "청축 스위치 적용 풀배열 키보드", 120000, 30, categories.get("전자기기")),
            product("보조배터리 20000mAh", "고속충전 지원 보조배터리", 35000, 100, categories.get("전자기기")),
            product("면 반팔 티셔츠", "100% 면 소재 기본 티셔츠", 19000, 200, categories.get("패션")),
            product("데님 청바지", "스트레이트핏 데님 팬츠", 59000, 80, categories.get("패션")),
            product("가죽 스니커즈", "천연가죽 캐주얼 스니커즈", 89000, 60, categories.get("패션")),
            product("유기농 원두커피", "에티오피아산 원두 200g", 15000, 150, categories.get("식품")),
            product("견과류 믹스", "아몬드, 캐슈넛, 호두 혼합 300g", 12000, 120, categories.get("식품")),
            product("제주 감귤 5kg", "당도 선별 제주 감귤", 25000, 40, categories.get("식품")),
            product("실용주의 프로그래머", "소프트웨어 개발 고전 도서", 32000, 70, categories.get("도서")),
            product("클린 코드", "애자일 소프트웨어 장인 정신", 30000, 70, categories.get("도서")),
            product("수분크림 50ml", "저자극 고보습 수분크림", 28000, 90, categories.get("뷰티")),
            product("선크림 SPF50", "자외선 차단 선크림 50ml", 18000, 110, categories.get("뷰티")));
    productRepository.saveAll(products);

    Member admin =
        memberRepository.save(
            Member.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .name("관리자")
                .role(MemberRole.ADMIN)
                .build());
    cartRepository.save(Cart.builder().member(admin).build());

    Member user =
        memberRepository.save(
            Member.builder()
                .email("user@example.com")
                .password(passwordEncoder.encode("user1234!"))
                .name("테스트유저")
                .role(MemberRole.USER)
                .build());
    cartRepository.save(Cart.builder().member(user).build());
  }

  private Product product(
      String name, String description, int price, int stock, Category category) {
    return Product.builder()
        .name(name)
        .description(description)
        .price(price)
        .stock(stock)
        .category(category)
        .build();
  }
}
