package com.example.ecommerce.common

import com.example.ecommerce.cart.Cart
import com.example.ecommerce.cart.CartRepository
import com.example.ecommerce.category.Category
import com.example.ecommerce.category.CategoryRepository
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import com.example.ecommerce.product.Product
import com.example.ecommerce.product.ProductRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class DataInitializer(
    private val categoryRepository: CategoryRepository,
    private val productRepository: ProductRepository,
    private val memberRepository: MemberRepository,
    private val cartRepository: CartRepository,
    private val passwordEncoder: PasswordEncoder,
) : CommandLineRunner {
    @Value("\${ADMIN_EMAIL}")
    private lateinit var adminEmail: String

    @Value("\${ADMIN_PASSWORD}")
    private lateinit var adminPassword: String

    @Transactional
    override fun run(vararg args: String?) {
        if (productRepository.count() > 0) {
            return
        }

        val categories =
            listOf("전자기기", "패션", "식품", "도서", "뷰티")
                .map { Category(name = it) }
                .map { categoryRepository.save(it) }
                .associateBy { it.name }

        val products =
            listOf(
                product("무선 이어폰", "노이즈 캔슬링 지원 블루투스 이어폰", 89000, 50, categories.getValue("전자기기")),
                product("기계식 키보드", "청축 스위치 적용 풀배열 키보드", 120000, 30, categories.getValue("전자기기")),
                product("보조배터리 20000mAh", "고속충전 지원 보조배터리", 35000, 100, categories.getValue("전자기기")),
                product("면 반팔 티셔츠", "100% 면 소재 기본 티셔츠", 19000, 200, categories.getValue("패션")),
                product("데님 청바지", "스트레이트핏 데님 팬츠", 59000, 80, categories.getValue("패션")),
                product("가죽 스니커즈", "천연가죽 캐주얼 스니커즈", 89000, 60, categories.getValue("패션")),
                product("유기농 원두커피", "에티오피아산 원두 200g", 15000, 150, categories.getValue("식품")),
                product("견과류 믹스", "아몬드, 캐슈넛, 호두 혼합 300g", 12000, 120, categories.getValue("식품")),
                product("제주 감귤 5kg", "당도 선별 제주 감귤", 25000, 40, categories.getValue("식품")),
                product("실용주의 프로그래머", "소프트웨어 개발 고전 도서", 32000, 70, categories.getValue("도서")),
                product("클린 코드", "애자일 소프트웨어 장인 정신", 30000, 70, categories.getValue("도서")),
                product("수분크림 50ml", "저자극 고보습 수분크림", 28000, 90, categories.getValue("뷰티")),
                product("선크림 SPF50", "자외선 차단 선크림 50ml", 18000, 110, categories.getValue("뷰티")),
            )
        productRepository.saveAll(products)

        val admin =
            memberRepository.save(
                Member(
                    email = adminEmail,
                    password = passwordEncoder.encode(adminPassword),
                    name = "관리자",
                    role = MemberRole.ADMIN,
                ),
            )
        cartRepository.save(Cart(member = admin))

        val user =
            memberRepository.save(
                Member(
                    email = "user@example.com",
                    password = passwordEncoder.encode("user1234!"),
                    name = "테스트유저",
                    role = MemberRole.USER,
                ),
            )
        cartRepository.save(Cart(member = user))
    }

    private fun product(
        name: String,
        description: String,
        price: Int,
        stock: Int,
        category: Category,
    ): Product = Product(name = name, description = description, price = price, stock = stock, category = category)
}
