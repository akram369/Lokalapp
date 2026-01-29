package com.yourapp.passwordlessauth.data

data class OtpData(
    val otp: String,
    val expiresAt: Long,
    val attemptsLeft: Int
)