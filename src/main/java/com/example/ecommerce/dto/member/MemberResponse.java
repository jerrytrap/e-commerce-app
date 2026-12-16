package com.example.ecommerce.dto.member;

import com.example.ecommerce.domain.Member;

public record MemberResponse(
	Long id,
	String email,
	String name,
	String role
) {
	public static MemberResponse from(Member member) {
		return new MemberResponse(member.getId(), member.getEmail(), member.getName(), member.getRole().name());
	}
}
