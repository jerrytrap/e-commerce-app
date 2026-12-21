package com.example.ecommerce.address;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

@DataJpaTest
class AddressRepositoryTest {

  @Autowired private AddressRepository addressRepository;
  @Autowired private MemberRepository memberRepository;

  @Test
  void findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc_기본_배송지를_먼저_반환한다() {
    Member member = memberRepository.save(member("test@example.com"));
    addressRepository.save(address(member, false));
    Address defaultAddress = addressRepository.save(address(member, true));

    var result =
        addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(member.getId());

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getId()).isEqualTo(defaultAddress.getId());
  }

  @Test
  void findByIdAndMemberId_다른_회원의_배송지는_조회되지_않는다() {
    Member owner = memberRepository.save(member("test@example.com"));
    Member other = memberRepository.save(member("other@example.com"));
    Address address = addressRepository.save(address(owner, false));

    Optional<Address> result =
        addressRepository.findByIdAndMemberId(address.getId(), other.getId());

    assertThat(result).isEmpty();
  }

  @Test
  void countByMemberId_회원의_배송지_개수를_반환한다() {
    Member member = memberRepository.save(member("test@example.com"));
    addressRepository.save(address(member, true));
    addressRepository.save(address(member, false));

    assertThat(addressRepository.countByMemberId(member.getId())).isEqualTo(2L);
  }

  private Member member(String email) {
    return Member.builder()
        .email(email)
        .password("encoded")
        .name("테스터")
        .role(MemberRole.USER)
        .build();
  }

  private Address address(Member member, boolean isDefault) {
    return Address.builder()
        .member(member)
        .recipientName("홍길동")
        .phone("010-1234-5678")
        .zipCode("12345")
        .address1("서울시 강남구")
        .address2("101동 101호")
        .isDefault(isDefault)
        .build();
  }
}
