package com.example.ecommerce.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddressRequest(
    @NotBlank(message = "수령인 이름은 필수입니다.") String recipientName,
    @NotBlank(message = "연락처는 필수입니다.") String phone,
    @NotBlank(message = "우편번호는 필수입니다.") String zipCode,
    @NotBlank(message = "주소는 필수입니다.") String address1,
    String address2,
    @NotNull(message = "기본 배송지 여부는 필수입니다.") Boolean isDefault) {}
