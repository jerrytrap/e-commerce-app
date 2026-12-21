package com.example.ecommerce.address;

import com.example.ecommerce.address.dto.AddressRequest;
import com.example.ecommerce.address.dto.AddressResponse;
import com.example.ecommerce.security.CustomUserDetails;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

  private final AddressService addressService;

  @GetMapping
  public ResponseEntity<List<AddressResponse>> getAddresses(
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return ResponseEntity.ok(addressService.getAddresses(userDetails.getMemberId()));
  }

  @GetMapping("/{addressId}")
  public ResponseEntity<AddressResponse> getAddress(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long addressId) {
    return ResponseEntity.ok(addressService.getAddress(userDetails.getMemberId(), addressId));
  }

  @PostMapping
  public ResponseEntity<AddressResponse> addAddress(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @Valid @RequestBody AddressRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(addressService.addAddress(userDetails.getMemberId(), request));
  }

  @PutMapping("/{addressId}")
  public ResponseEntity<AddressResponse> updateAddress(
      @AuthenticationPrincipal CustomUserDetails userDetails,
      @PathVariable Long addressId,
      @Valid @RequestBody AddressRequest request) {
    return ResponseEntity.ok(
        addressService.updateAddress(userDetails.getMemberId(), addressId, request));
  }

  @PatchMapping("/{addressId}/default")
  public ResponseEntity<AddressResponse> setDefaultAddress(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long addressId) {
    return ResponseEntity.ok(
        addressService.setDefaultAddress(userDetails.getMemberId(), addressId));
  }

  @DeleteMapping("/{addressId}")
  public ResponseEntity<Void> deleteAddress(
      @AuthenticationPrincipal CustomUserDetails userDetails, @PathVariable Long addressId) {
    addressService.deleteAddress(userDetails.getMemberId(), addressId);
    return ResponseEntity.noContent().build();
  }
}
