package com.yourapp.passwordlessauth.viewmodel

/**
 * Represents the different states of the authentication flow.
 * This is an immutable sealed interface to ensure predictable state management.
 */
sealed interface AuthState {
    /** The initial, default state before any authentication action is taken. */
    data object Idle : AuthState

    /** The state after a one-time password (OTP) has been successfully generated and sent. */
    data class OtpSent(
        val email: String,
        val expiresAt: Long, // Timestamp when the OTP will expire
        val attemptsLeft: Int // How many validation attempts are remaining
    ) : AuthState

    /** The state when the user has successfully validated their OTP and is logged in. */
    data class LoggedIn(
        val email: String,
        val sessionStart: Long // Timestamp when the session started
    ) : AuthState

    /** A state representing a recoverable error in the authentication flow. */
    data class Error(val message: String) : AuthState
}
