package com.example.ecommerce.address.dto

import com.example.ecommerce.address.Address

data class AddressResponse(
    val id: Long,
    val recipientName: String,
    val phone: String,
    val zipCode: String,
    val address1: String,
    val address2: String?,
    val isDefault: Boolean,
) {
    companion object {
        @JvmStatic
        fun from(address: Address): AddressResponse =
            AddressResponse(
                address.id,
                address.recipientName,
                address.phone,
                address.zipCode,
                address.address1,
                address.address2,
                address.isDefault,
            )
    }
}
