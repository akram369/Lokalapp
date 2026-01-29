package com.yourapp.passwordlessauth.ui.session

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * A stateless composable screen that displays active session information.
 *
 * @param email The email of the logged-in user.
 * @param sessionStart The timestamp (in millis) when the session began.
 * @param onLogout A callback invoked when the user clicks the "Logout" button.
 */
@Composable
fun SessionScreen(
    email: String,
    sessionStart: Long,
    onLogout: () -> Unit
) {
    var sessionDuration by remember { mutableStateOf("00:00") }

    // This effect runs the timer. It relaunches if sessionStart changes.
    LaunchedEffect(key1 = sessionStart) {
        while (true) {
            val durationMillis = System.currentTimeMillis() - sessionStart
            sessionDuration = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                TimeUnit.MILLISECONDS.toMinutes(durationMillis) % 60,
                TimeUnit.MILLISECONDS.toSeconds(durationMillis) % 60
            )
            delay(1000) // Update every second
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Welcome!")
        Text(email)

        Spacer(modifier = Modifier.height(32.dp))

        Text("Session started at: ${formatTimestamp(sessionStart)}")
        Text("Session duration: $sessionDuration")

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onLogout) {
            Text("Logout")
        }
    }
}

private fun formatTimestamp(millis: Long): String {
    val sdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
    return sdf.format(Date(millis))
}
