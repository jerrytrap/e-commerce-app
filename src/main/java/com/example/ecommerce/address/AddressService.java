package com.example.ecommerce.address;

import com.example.ecommerce.address.dto.AddressRequest;
import com.example.ecommerce.address.dto.AddressResponse;
import com.example.ecommerce.exception.BusinessException;
import com.example.ecommerce.exception.ErrorCode;
import com.example.ecommerce.member.Member;
import com.example.ecommerce.member.MemberRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AddressService {

  private static final int MAX_ADDRESS_COUNT = 5;

  private final AddressRepository addressRepository;
  private final MemberRepository memberRepository;

  public List<AddressResponse> getAddresses(Long memberId) {
    return addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(memberId).stream()
        .map(AddressResponse::from)
        .toList();
  }

  public AddressResponse getAddress(Long memberId, Long addressId) {
    return AddressResponse.from(findOwnedAddress(memberId, addressId));
  }

  @Transactional
  public AddressResponse addAddress(Long memberId, AddressRequest request) {
    Member member =
        memberRepository
            .findById(memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));

    long addressCount = addressRepository.countByMemberId(memberId);
    if (addressCount >= MAX_ADDRESS_COUNT) {
      throw new BusinessException(ErrorCode.ADDRESS_LIMIT_EXCEEDED);
    }

    boolean isFirstAddress = addressCount == 0;
    boolean isDefault = isFirstAddress || request.isDefault();

    if (isDefault) {
      unmarkCurrentDefault(memberId);
    }

    Address address =
        Address.builder()
            .member(member)
            .recipientName(request.recipientName())
            .phone(request.phone())
            .zipCode(request.zipCode())
            .address1(request.address1())
            .address2(request.address2())
            .isDefault(isDefault)
            .build();
    addressRepository.save(address);

    return AddressResponse.from(address);
  }

  @Transactional
  public AddressResponse updateAddress(Long memberId, Long addressId, AddressRequest request) {
    Address address = findOwnedAddress(memberId, addressId);
    address.update(
        request.recipientName(),
        request.phone(),
        request.zipCode(),
        request.address1(),
        request.address2());

    if (request.isDefault() && !address.isDefault()) {
      unmarkCurrentDefault(memberId);
      address.markAsDefault();
    }

    return AddressResponse.from(address);
  }

  @Transactional
  public AddressResponse setDefaultAddress(Long memberId, Long addressId) {
    Address address = findOwnedAddress(memberId, addressId);
    if (!address.isDefault()) {
      unmarkCurrentDefault(memberId);
      address.markAsDefault();
    }
    return AddressResponse.from(address);
  }

  @Transactional
  public void deleteAddress(Long memberId, Long addressId) {
    Address address = findOwnedAddress(memberId, addressId);
    boolean wasDefault = address.isDefault();
    addressRepository.delete(address);

    if (wasDefault) {
      addressRepository.findAllByMemberIdOrderByIsDefaultDescCreatedAtDesc(memberId).stream()
          .findFirst()
          .ifPresent(Address::markAsDefault);
    }
  }

  private void unmarkCurrentDefault(Long memberId) {
    addressRepository.findByMemberIdAndIsDefaultTrue(memberId).ifPresent(Address::unmarkAsDefault);
  }

  private Address findOwnedAddress(Long memberId, Long addressId) {
    return addressRepository
        .findByIdAndMemberId(addressId, memberId)
        .orElseThrow(() -> new BusinessException(ErrorCode.ADDRESS_NOT_FOUND));
  }
}
