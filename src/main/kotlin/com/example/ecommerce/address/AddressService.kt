package com.example.ecommerce.address

import com.example.ecommerce.address.dto.AddressRequest
import com.example.ecommerce.address.dto.AddressResponse
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.MemberRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AddressService(
    private val addressRepository: AddressRepository,
    private val memberRepository: MemberRepository,
) {
    fun getAddresses(memberId: Long): List<AddressResponse> =
        addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(memberId).map(AddressResponse::from)

    @Transactional
    fun addAddress(
        memberId: Long,
        request: AddressRequest,
    ): AddressResponse {
        val member =
            memberRepository
                .findById(memberId)
                .orElseThrow { BusinessException(ErrorCode.MEMBER_NOT_FOUND) }

        val isFirstAddress = !addressRepository.existsByMemberId(memberId)
        val isDefault = isFirstAddress || request.isDefault!!

        if (isDefault) {
            unmarkCurrentDefault(memberId)
        }

        val address =
            Address(
                member = member,
                recipientName = request.recipientName!!,
                phone = request.phone!!,
                zipCode = request.zipCode!!,
                address1 = request.address1!!,
                address2 = request.address2,
                isDefault = isDefault,
            )
        addressRepository.save(address)

        return AddressResponse.from(address)
    }

    @Transactional
    fun updateAddress(
        memberId: Long,
        addressId: Long,
        request: AddressRequest,
    ): AddressResponse {
        val address = findOwnedAddress(memberId, addressId)
        address.update(
            recipientName = request.recipientName!!,
            phone = request.phone!!,
            zipCode = request.zipCode!!,
            address1 = request.address1!!,
            address2 = request.address2,
        )

        if (request.isDefault!! && !address.isDefault) {
            unmarkCurrentDefault(memberId)
            address.markAsDefault()
        }

        return AddressResponse.from(address)
    }

    @Transactional
    fun deleteAddress(
        memberId: Long,
        addressId: Long,
    ) {
        val address = findOwnedAddress(memberId, addressId)
        addressRepository.delete(address)
    }

    private fun unmarkCurrentDefault(memberId: Long) {
        addressRepository.findByMemberIdAndIsDefaultTrue(memberId).ifPresent { it.unmarkAsDefault() }
    }

    private fun findOwnedAddress(
        memberId: Long,
        addressId: Long,
    ): Address =
        addressRepository
            .findByIdAndMemberId(addressId, memberId)
            .orElseThrow { BusinessException(ErrorCode.ADDRESS_NOT_FOUND) }
}
