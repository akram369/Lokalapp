package com.yourapp.passwordlessauth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yourapp.passwordlessauth.analytics.TimberLogger
import com.yourapp.passwordlessauth.data.OtpManager
import com.yourapp.passwordlessauth.ui.login.LoginScreen
import com.yourapp.passwordlessauth.ui.otp.OtpScreen
import com.yourapp.passwordlessauth.ui.session.SessionScreen
import com.yourapp.passwordlessauth.viewmodel.AuthState
import com.yourapp.passwordlessauth.viewmodel.AuthViewModel

/**
 * A simple ViewModel factory that provides the required dependencies to the AuthViewModel.
 */
class AuthViewModelFactory : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            // In a real app, you would use a dependency injection framework like Hilt or Koin
            // to provide these dependencies.
            return AuthViewModel(OtpManager(), TimberLogger()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

/**
 * The main composable that observes the authentication state and navigates between screens.
 * It acts as the central hub for the authentication flow.
 */
@Composable
fun PasswordlessAuthScreen() {
    val viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())
    val state by viewModel.authState.collectAsState()

    when (val currentState = state) {
        is AuthState.Idle -> {
            LoginScreen(onSendOtp = { email -> viewModel.sendOtp(email) })
        }
        is AuthState.OtpSent -> {
            OtpScreen(
                email = currentState.email,
                attemptsLeft = currentState.attemptsLeft,
                onVerify = { otp -> viewModel.verifyOtp(currentState.email, otp) }
            )
        }
        is AuthState.LoggedIn -> {
            SessionScreen(
                email = currentState.email,
                sessionStart = currentState.sessionStart,
                onLogout = { viewModel.logout() }
            )
        }
        is AuthState.Error -> {
            // When an error occurs, show the login screen again with the error message.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = currentState.message, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(16.dp))
                // The user is taken back to the login screen to try again.
                LoginScreen(onSendOtp = { email -> viewModel.sendOtp(email) })
            }
        }
    }
}
