package com.example.ecommerce.address

import com.example.ecommerce.address.dto.AddressRequest
import com.example.ecommerce.address.dto.AddressResponse
import com.example.ecommerce.security.CustomUserDetails
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/addresses")
class AddressController(
    private val addressService: AddressService,
) {
    @GetMapping
    fun getAddresses(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<List<AddressResponse>> = ResponseEntity.ok(addressService.getAddresses(userDetails.memberId))

    @PostMapping
    fun addAddress(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @Valid @RequestBody request: AddressRequest,
    ): ResponseEntity<AddressResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(addressService.addAddress(userDetails.memberId, request))

    @PutMapping("/{addressId}")
    fun updateAddress(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable addressId: Long,
        @Valid @RequestBody request: AddressRequest,
    ): ResponseEntity<AddressResponse> = ResponseEntity.ok(addressService.updateAddress(userDetails.memberId, addressId, request))

    @DeleteMapping("/{addressId}")
    fun deleteAddress(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
        @PathVariable addressId: Long,
    ): ResponseEntity<Void> {
        addressService.deleteAddress(userDetails.memberId, addressId)
        return ResponseEntity.noContent().build()
    }
}
