package com.yourapp.passwordlessauth.analytics

import timber.log.Timber

class TimberLogger : AnalyticsLogger {

    override fun logOtpGenerated(email: String, otp: String) {
        Timber.d("OTP generated for email: $email, OTP: $otp")
    }

    override fun logOtpValidationSuccess(email: String) {
        Timber.d("OTP validation success for email: $email")
    }

    override fun logOtpValidationFailure(email: String, reason: String) {
        Timber.e("OTP validation failure for email: $email, reason: $reason")
    }

    override fun logLogout(email: String) {
        Timber.d("User logged out: $email")
    }
}