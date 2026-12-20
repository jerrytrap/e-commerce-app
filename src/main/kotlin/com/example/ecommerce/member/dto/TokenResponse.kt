package com.example.ecommerce.member.dto

data class TokenResponse(
    val accessToken: String,
    val tokenType: String,
) {
    companion object {
        @JvmStatic
        fun of(accessToken: String): TokenResponse = TokenResponse(accessToken, "Bearer")
    }
}
