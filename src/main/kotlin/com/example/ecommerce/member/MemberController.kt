package com.example.ecommerce.member

import com.example.ecommerce.member.dto.MemberResponse
import com.example.ecommerce.security.CustomUserDetails
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/members")
class MemberController {
    @GetMapping("/me")
    fun me(
        @AuthenticationPrincipal userDetails: CustomUserDetails,
    ): ResponseEntity<MemberResponse> = ResponseEntity.ok(MemberResponse.from(userDetails.member))
}
