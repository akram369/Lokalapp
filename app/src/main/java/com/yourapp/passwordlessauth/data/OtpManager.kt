package com.yourapp.passwordlessauth.data

import kotlin.random.Random

/**
 * A sealed interface to represent the result of an OTP validation attempt.
 */
sealed interface ValidationResult {
    object Success : ValidationResult
    enum class FailureReason {
        INVALID_OTP,
        EXPIRED_OTP,
        MAX_ATTEMPTS_EXCEEDED
    }
    data class Failure(val reason: FailureReason) : ValidationResult
}

/**
 * Manages OTP generation and validation logic.
 * This class is self-contained and does not have any Android dependencies.
 */
class OtpManager {

    private val otpStorage = mutableMapOf<String, OtpData>()

    companion object {
        private const val OTP_LENGTH = 6
        private const val OTP_EXPIRY_MS = 60 * 1000L // 60 seconds
        private const val MAX_ATTEMPTS = 3
    }

    /**
     * Generates a new 6-digit OTP for the given email.
     * This invalidates any previously generated OTP for the same email.
     *
     * @param email The email address to associate with the OTP.
     * @return The newly generated [OtpData].
     */
    fun generateOtp(email: String): OtpData {
        val otp = List(OTP_LENGTH) { Random.nextInt(0, 10) }.joinToString("")
        val newOtpData = OtpData(
            otp = otp,
            expiresAt = System.currentTimeMillis() + OTP_EXPIRY_MS,
            attemptsLeft = MAX_ATTEMPTS
        )
        otpStorage[email] = newOtpData
        return newOtpData
    }

    /**
     * Validates the given OTP for the specified email.
     * It checks for existence, expiry, attempts left, and correctness.
     * The OTP is removed from storage upon success, expiry, or exceeding max attempts.
     *
     * @param email The email address to validate against.
     * @param otp The user-provided OTP.
     * @return A [ValidationResult] indicating success or the reason for failure.
     */
    fun validateOtp(email: String, otp: String): ValidationResult {
        val otpData = otpStorage[email]
            ?: return ValidationResult.Failure(ValidationResult.FailureReason.INVALID_OTP)

        // Check for expiry first
        if (System.currentTimeMillis() > otpData.expiresAt) {
            otpStorage.remove(email)
            return ValidationResult.Failure(ValidationResult.FailureReason.EXPIRED_OTP)
        }

        // Check if attempts have already been exhausted
        if (otpData.attemptsLeft <= 0) {
            otpStorage.remove(email)
            return ValidationResult.Failure(ValidationResult.FailureReason.MAX_ATTEMPTS_EXCEEDED)
        }

        // Check if the OTP matches
        if (otpData.otp == otp) {
            otpStorage.remove(email)
            return ValidationResult.Success
        }

        // If OTP is incorrect, decrement attempts
        val remainingAttempts = otpData.attemptsLeft - 1
        otpStorage[email] = otpData.copy(attemptsLeft = remainingAttempts)

        if (remainingAttempts <= 0) {
            // If that was the last attempt, remove the OTP and fail
            otpStorage.remove(email)
            return ValidationResult.Failure(ValidationResult.FailureReason.MAX_ATTEMPTS_EXCEEDED)
        } else {
            // Otherwise, just fail with invalid OTP
            return ValidationResult.Failure(ValidationResult.FailureReason.INVALID_OTP)
        }
    }
}
