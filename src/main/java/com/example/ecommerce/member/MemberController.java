package com.example.ecommerce.member;

import com.example.ecommerce.member.dto.MemberResponse;
import com.example.ecommerce.security.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {

  @GetMapping("/me")
  public ResponseEntity<MemberResponse> me(@AuthenticationPrincipal CustomUserDetails userDetails) {
    return ResponseEntity.ok(MemberResponse.from(userDetails.getMember()));
  }
}
