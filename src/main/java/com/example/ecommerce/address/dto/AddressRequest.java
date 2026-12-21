package com.example.ecommerce.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record AddressRequest(
    @NotBlank(message = "수령인 이름은 필수입니다.") String recipientName,
    @NotBlank(message = "연락처는 필수입니다.")
        @Pattern(regexp = "^0\\d{1,2}-\\d{3,4}-\\d{4}$", message = "연락처 형식이 올바르지 않습니다.")
        String phone,
    @NotBlank(message = "우편번호는 필수입니다.")
        @Pattern(regexp = "^\\d{5}$", message = "우편번호 형식이 올바르지 않습니다.")
        String zipCode,
    @NotBlank(message = "주소는 필수입니다.") String address1,
    String address2,
    @NotNull(message = "기본 배송지 여부는 필수입니다.") Boolean isDefault) {}
