package com.example.ecommerce.security

import com.example.ecommerce.member.MemberRepository
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class CustomUserDetailsService(
    private val memberRepository: MemberRepository,
) : UserDetailsService {
    override fun loadUserByUsername(email: String): CustomUserDetails {
        val member =
            memberRepository
                .findByEmail(email)
                .orElseThrow { UsernameNotFoundException("존재하지 않는 이메일입니다: $email") }
        return CustomUserDetails(member)
    }
}
