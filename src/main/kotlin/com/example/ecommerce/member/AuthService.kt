package com.example.ecommerce.member

import com.example.ecommerce.cart.Cart
import com.example.ecommerce.cart.CartRepository
import com.example.ecommerce.exception.BusinessException
import com.example.ecommerce.exception.ErrorCode
import com.example.ecommerce.member.dto.LoginRequest
import com.example.ecommerce.member.dto.MemberResponse
import com.example.ecommerce.member.dto.SignupRequest
import com.example.ecommerce.member.dto.TokenResponse
import com.example.ecommerce.security.JwtTokenProvider
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class AuthService(
    private val memberRepository: MemberRepository,
    private val cartRepository: CartRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtTokenProvider: JwtTokenProvider,
) {
    @Transactional
    fun signup(request: SignupRequest): MemberResponse {
        if (memberRepository.existsByEmail(request.email!!)) {
            throw BusinessException(ErrorCode.DUPLICATE_EMAIL)
        }

        val member =
            Member(
                email = request.email,
                password = passwordEncoder.encode(request.password),
                name = request.name!!,
                role = MemberRole.USER,
            )
        memberRepository.save(member)

        cartRepository.save(Cart(member = member))

        return MemberResponse.from(member)
    }

    fun login(request: LoginRequest): TokenResponse {
        val member =
            memberRepository
                .findByEmail(request.email!!)
                .orElseThrow { BusinessException(ErrorCode.INVALID_CREDENTIALS) }

        if (!passwordEncoder.matches(request.password, member.password)) {
            throw BusinessException(ErrorCode.INVALID_CREDENTIALS)
        }

        val accessToken = jwtTokenProvider.generateAccessToken(member.email, member.role.name)
        return TokenResponse.of(accessToken)
    }
}
