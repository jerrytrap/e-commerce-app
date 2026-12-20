package com.example.ecommerce.member.dto

import com.example.ecommerce.member.Member

data class MemberResponse(
    val id: Long,
    val email: String,
    val name: String,
    val role: String,
) {
    companion object {
        @JvmStatic
        fun from(member: Member): MemberResponse = MemberResponse(member.id, member.email, member.name, member.role.name)
    }
}
