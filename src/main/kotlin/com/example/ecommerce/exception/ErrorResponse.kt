package com.example.ecommerce.exception

data class ErrorResponse(
    val status: Int,
    val code: String,
    val message: String,
) {
    companion object {
        @JvmStatic
        fun of(errorCode: ErrorCode): ErrorResponse = ErrorResponse(errorCode.status.value(), errorCode.name, errorCode.message)

        @JvmStatic
        fun of(
            errorCode: ErrorCode,
            message: String,
        ): ErrorResponse = ErrorResponse(errorCode.status.value(), errorCode.name, message)
    }
}
