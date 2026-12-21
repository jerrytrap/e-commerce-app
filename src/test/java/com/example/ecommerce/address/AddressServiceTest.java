package com.example.ecommerce.address;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.example.ecommerce.address.dto.AddressRequest;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import com.example.ecommerce.member.MemberRole;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AddressServiceTest {

  @Mock private AddressRepository addressRepository;
  @Mock private MemberRepository memberRepository;

  @InjectMocks private AddressService addressService;

  @Test
  void addAddress_첫_배송지이면_요청값과_무관하게_기본_배송지로_저장한다() {
    given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)));
    given(addressRepository.countByMemberId(10L)).willReturn(0L);

    var result = addressService.addAddress(10L, request(false));

    assertThat(result.isDefault()).isTrue();
  }

  @Test
  void addAddress_기본_배송지로_등록하면_기존_기본_배송지를_해제한다() {
    given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)));
    given(addressRepository.countByMemberId(10L)).willReturn(1L);
    Address existingDefault = address(member(10L), true);
    given(addressRepository.findByMemberIdAndIsDefaultTrue(10L))
        .willReturn(Optional.of(existingDefault));

    addressService.addAddress(10L, request(true));

    assertThat(existingDefault.isDefault()).isFalse();
  }

  @Test
  void addAddress_배송지가_이미_5개이면_예외가_발생한다() {
    given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)));
    given(addressRepository.countByMemberId(10L)).willReturn(5L);

    assertThatThrownBy(() -> addressService.addAddress(10L, request(false)))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_LIMIT_EXCEEDED);
  }

  @Test
  void getAddress_본인_소유의_배송지를_조회한다() {
    Address address = address(member(10L), true);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(address));

    var result = addressService.getAddress(10L, 1L);

    assertThat(result.id()).isEqualTo(address.getId());
  }

  @Test
  void getAddress_다른_회원의_배송지이면_예외가_발생한다() {
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.getAddress(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void setDefaultAddress_다른_배송지를_기본으로_지정하면_기존_기본_배송지를_해제한다() {
    Address target = address(member(10L), false);
    Address existingDefault = address(member(10L), true);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(target));
    given(addressRepository.findByMemberIdAndIsDefaultTrue(10L))
        .willReturn(Optional.of(existingDefault));

    var result = addressService.setDefaultAddress(10L, 1L);

    assertThat(result.isDefault()).isTrue();
    assertThat(existingDefault.isDefault()).isFalse();
  }

  @Test
  void setDefaultAddress_이미_기본_배송지이면_그대로_유지된다() {
    Address target = address(member(10L), true);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(target));

    var result = addressService.setDefaultAddress(10L, 1L);

    assertThat(result.isDefault()).isTrue();
    verify(addressRepository, never()).findByMemberIdAndIsDefaultTrue(10L);
  }

  @Test
  void setDefaultAddress_다른_회원의_배송지이면_예외가_발생한다() {
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.setDefaultAddress(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void updateAddress_존재하지_않는_배송지이면_예외가_발생한다() {
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.updateAddress(10L, 1L, request(false)))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void updateAddress_다른_회원의_배송지이면_예외가_발생한다() {
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.updateAddress(10L, 1L, request(false)))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void updateAddress_기본_배송지로_변경하면_기존_기본_배송지를_해제한다() {
    Address target = address(member(10L), false);
    Address existingDefault = address(member(10L), true);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(target));
    given(addressRepository.findByMemberIdAndIsDefaultTrue(10L))
        .willReturn(Optional.of(existingDefault));

    var result = addressService.updateAddress(10L, 1L, request(true));

    assertThat(result.isDefault()).isTrue();
    assertThat(existingDefault.isDefault()).isFalse();
  }

  @Test
  void deleteAddress_정상_요청이면_삭제한다() {
    Address address = address(member(10L), false);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(address));

    addressService.deleteAddress(10L, 1L);

    verify(addressRepository).delete(address);
  }

  @Test
  void deleteAddress_다른_회원의_배송지이면_예외가_발생한다() {
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> addressService.deleteAddress(10L, 1L))
        .isInstanceOf(BusinessException.class)
        .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND);
  }

  @Test
  void deleteAddress_마지막_배송지를_삭제하면_예외없이_종료된다() {
    Address defaultAddress = address(member(10L), true);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(defaultAddress));
    given(addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(10L))
        .willReturn(List.of());

    addressService.deleteAddress(10L, 1L);

    verify(addressRepository).delete(defaultAddress);
  }

  @Test
  void deleteAddress_기본_배송지를_삭제하면_남은_배송지_중_하나를_기본으로_승격한다() {
    Address defaultAddress = address(member(10L), true);
    Address remaining = address(member(10L), false);
    given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(defaultAddress));
    given(addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(10L))
        .willReturn(List.of(remaining));

    addressService.deleteAddress(10L, 1L);

    assertThat(remaining.isDefault()).isTrue();
  }

  private AddressRequest request(boolean isDefault) {
    return new AddressRequest("홍길동", "010-1234-5678", "12345", "서울시 강남구", "101동 101호", isDefault);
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

  private Address address(Member member, boolean isDefault) {
    Address address =
        Address.builder()
            .member(member)
            .recipientName("홍길동")
            .phone("010-1234-5678")
            .zipCode("12345")
            .address1("서울시 강남구")
            .address2("101동 101호")
            .isDefault(isDefault)
            .build();
    ReflectionTestUtils.setField(address, "id", 1L);
    return address;
  }
}
