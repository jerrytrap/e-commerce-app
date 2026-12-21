package com.example.ecommerce.address.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class AddressRequest(
    @field:NotBlank(message = "수령인 이름은 필수입니다.")
    val recipientName: String?,
    @field:NotBlank(message = "연락처는 필수입니다.")
    val phone: String?,
    @field:NotBlank(message = "우편번호는 필수입니다.")
    val zipCode: String?,
    @field:NotBlank(message = "주소는 필수입니다.")
    val address1: String?,
    val address2: String?,
    @field:NotNull(message = "기본 배송지 여부는 필수입니다.")
    val isDefault: Boolean?,
)
