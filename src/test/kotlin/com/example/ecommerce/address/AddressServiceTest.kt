package com.example.ecommerce.address

import com.example.ecommerce.address.dto.AddressRequest
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.Member
import com.example.ecommerce.member.MemberRepository
import com.example.ecommerce.member.MemberRole
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.BDDMockito.given
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.jupiter.MockitoExtension
import org.springframework.test.util.ReflectionTestUtils
import java.util.Optional

@ExtendWith(MockitoExtension::class)
class AddressServiceTest {
    @Mock
    private lateinit var addressRepository: AddressRepository

    @Mock
    private lateinit var memberRepository: MemberRepository

    @InjectMocks
    private lateinit var addressService: AddressService

    @Test
    fun `addAddress_첫_배송지이면_요청값과_무관하게_기본_배송지로_저장한다`() {
        given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)))
        given(addressRepository.existsByMemberId(10L)).willReturn(false)

        val result = addressService.addAddress(10L, request(isDefault = false))

        assertThat(result.isDefault).isTrue()
    }

    @Test
    fun `addAddress_기본_배송지로_등록하면_기존_기본_배송지를_해제한다`() {
        given(memberRepository.findById(10L)).willReturn(Optional.of(member(10L)))
        given(addressRepository.existsByMemberId(10L)).willReturn(true)
        val existingDefault = address(member(10L), isDefault = true)
        given(addressRepository.findByMemberIdAndIsDefaultTrue(10L)).willReturn(Optional.of(existingDefault))

        addressService.addAddress(10L, request(isDefault = true))

        assertThat(existingDefault.isDefault).isFalse()
    }

    @Test
    fun `updateAddress_존재하지_않는_배송지이면_예외가_발생한다`() {
        given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.empty())

        assertThatThrownBy { addressService.updateAddress(10L, 1L, request(isDefault = false)) }
            .isInstanceOf(BusinessException::class.java)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.ADDRESS_NOT_FOUND)
    }

    @Test
    fun `updateAddress_기본_배송지로_변경하면_기존_기본_배송지를_해제한다`() {
        val target = address(member(10L), isDefault = false)
        val existingDefault = address(member(10L), isDefault = true)
        given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(target))
        given(addressRepository.findByMemberIdAndIsDefaultTrue(10L)).willReturn(Optional.of(existingDefault))

        val result = addressService.updateAddress(10L, 1L, request(isDefault = true))

        assertThat(result.isDefault).isTrue()
        assertThat(existingDefault.isDefault).isFalse()
    }

    @Test
    fun `deleteAddress_정상_요청이면_삭제한다`() {
        val address = address(member(10L), isDefault = false)
        given(addressRepository.findByIdAndMemberId(1L, 10L)).willReturn(Optional.of(address))

        addressService.deleteAddress(10L, 1L)

        verify(addressRepository).delete(address)
    }

    private fun request(isDefault: Boolean): AddressRequest =
        AddressRequest(
            recipientName = "홍길동",
            phone = "010-1234-5678",
            zipCode = "12345",
            address1 = "서울시 강남구",
            address2 = "101동 101호",
            isDefault = isDefault,
        )

    private fun member(id: Long): Member {
        val member =
            Member(email = "test@example.com", password = "encoded", name = "테스터", role = MemberRole.USER)
        ReflectionTestUtils.setField(member, "id", id)
        return member
    }

    private fun address(
        member: Member,
        isDefault: Boolean,
    ): Address {
        val address =
            Address(
                member = member,
                recipientName = "홍길동",
                phone = "010-1234-5678",
                zipCode = "12345",
                address1 = "서울시 강남구",
                address2 = "101동 101호",
                isDefault = isDefault,
            )
        ReflectionTestUtils.setField(address, "id", 1L)
        return address
    }
}
