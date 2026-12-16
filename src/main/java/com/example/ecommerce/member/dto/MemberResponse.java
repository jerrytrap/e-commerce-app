package com.example.ecommerce.member.dto;

import com.example.ecommerce.member.Member;

public record MemberResponse(Long id, String email, String name, String role) {
  public static MemberResponse from(Member member) {
    return new MemberResponse(
        member.getId(), member.getEmail(), member.getName(), member.getRole().name());
  }
}
