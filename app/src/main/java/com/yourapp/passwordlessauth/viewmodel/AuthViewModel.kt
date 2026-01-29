package com.yourapp.passwordlessauth.viewmodel

import androidx.lifecycle.ViewModel
import com.yourapp.passwordlessauth.analytics.AnalyticsLogger
import com.yourapp.passwordlessauth.data.OtpManager
import com.yourapp.passwordlessauth.data.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel responsible for the authentication business logic.
 * It orchestrates the interactions between the UI, the OtpManager, and the AnalyticsLogger.
 */
class AuthViewModel(
    private val otpManager: OtpManager,
    private val analyticsLogger: AnalyticsLogger
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /**
     * Generates and sends a new OTP to the specified email.
     * Updates the UI state to [AuthState.OtpSent].
     */
    fun sendOtp(email: String) {
        // For simplicity, basic email validation could be added here.
        val otpData = otpManager.generateOtp(email)
        analyticsLogger.logOtpGenerated(email, otpData.otp)
        _authState.value = AuthState.OtpSent(
            email = email,
            expiresAt = otpData.expiresAt,
            attemptsLeft = otpData.attemptsLeft
        )
    }

    /**
     * Verifies the user-provided OTP.
     * - On success, transitions to [AuthState.LoggedIn].
     * - On failure, transitions to [AuthState.Error] with a descriptive message.
     */
    fun verifyOtp(email: String, otp: String) {
        val result = otpManager.validateOtp(email, otp)

        when (result) {
            is ValidationResult.Success -> {
                analyticsLogger.logOtpValidationSuccess(email)
                _authState.value = AuthState.LoggedIn(
                    email = email,
                    sessionStart = System.currentTimeMillis()
                )
            }
            is ValidationResult.Failure -> {
                val reason = when (result.reason) {
                    ValidationResult.FailureReason.INVALID_OTP -> "Invalid OTP. Please try again."
                    ValidationResult.FailureReason.EXPIRED_OTP -> "Your OTP has expired. Please request a new one."
                    ValidationResult.FailureReason.MAX_ATTEMPTS_EXCEEDED -> "You have exceeded the maximum number of attempts."
                }
                analyticsLogger.logOtpValidationFailure(email, reason)
                _authState.value = AuthState.Error(reason)
            }
        }
    }

    /**
     * Logs the user out and resets the authentication state to [AuthState.Idle].
     */
    fun logout() {
        val currentState = _authState.value
        if (currentState is AuthState.LoggedIn) {
            analyticsLogger.logLogout(currentState.email)
        }
        _authState.value = AuthState.Idle
    }
}