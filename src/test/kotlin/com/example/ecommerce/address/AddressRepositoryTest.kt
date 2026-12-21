package com.example.ecommerce.address

import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest

@DataJpaTest
class AddressRepositoryTest {
    @Autowired
    private lateinit var addressRepository: AddressRepository

    @Autowired
    private lateinit var memberRepository: MemberRepository

    @Test
    fun `findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc_기본_배송지를_먼저_반환한다`() {
        val member = memberRepository.save(member())
        addressRepository.save(address(member, isDefault = false))
        val defaultAddress = addressRepository.save(address(member, isDefault = true))

        val result = addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(member.id)

        assertThat(result).hasSize(2)
        assertThat(result[0].id).isEqualTo(defaultAddress.id)
    }

    @Test
    fun `findByIdAndMemberId_다른_회원의_배송지는_조회되지_않는다`() {
        val owner = memberRepository.save(member())
        val other = memberRepository.save(member("other@example.com"))
        val address = addressRepository.save(address(owner, isDefault = false))

        val result = addressRepository.findByIdAndMemberId(address.id, other.id)

        assertThat(result).isEmpty()
    }

    @Test
    fun `existsByMemberId_배송지가_있으면_true를_반환한다`() {
        val member = memberRepository.save(member())
        addressRepository.save(address(member, isDefault = true))

        assertThat(addressRepository.existsByMemberId(member.id)).isTrue()
    }

    private fun member(email: String = "test@example.com"): Member =
        Member(email = email, password = "encoded", name = "테스터", role = MemberRole.USER)

    private fun address(
        member: Member,
        isDefault: Boolean,
    ): Address =
        Address(
            member = member,
            recipientName = "홍길동",
            phone = "010-1234-5678",
            zipCode = "12345",
            address1 = "서울시 강남구",
            address2 = "101동 101호",
            isDefault = isDefault,
        )
}
