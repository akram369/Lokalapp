package com.yourapp.passwordlessauth.ui.otp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/**
 * A stateless composable screen for the user to enter the received OTP.
 *
 * @param email The email address the OTP was sent to.
 * @param attemptsLeft The number of validation attempts remaining.
 * @param onVerify A callback invoked when the user clicks the "Verify OTP" button.
 */
@Composable
fun OtpScreen(
    email: String,
    attemptsLeft: Int,
    onVerify: (otp: String) -> Unit
) {
    var otp by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Enter the OTP sent to: $email")

        Spacer(modifier = Modifier.height(8.dp))

        Text("Attempts left: $attemptsLeft")

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = {
                // Restrict to 6 digits
                if (it.length <= 6) {
                    otp = it
                }
            },
            label = { Text("6-Digit OTP") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onVerify(otp) },
            enabled = otp.length == 6 // Enable only when OTP is 6 digits
        ) {
            Text("Verify OTP")
        }
    }
}
