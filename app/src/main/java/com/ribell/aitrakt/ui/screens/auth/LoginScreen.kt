package com.ribell.aitrakt.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ribell.aitrakt.ui.theme.AiTraktTheme

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    if (uiState is LoginUiState.Success) {
        onLoginSuccess()
    }

    LoginContent(
        uiState = uiState,
        onGoogleSignIn = { viewModel.onGoogleSignIn(context) },
        onTraktAuth = { viewModel.onTraktAuth(context) }
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onGoogleSignIn: () -> Unit,
    onTraktAuth: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = "https://lh3.googleusercontent.com/aida/ADBb0uhN4-_8P8LTFFcrPBDXpDuqleqPXmeX1lTHbO1S8mm2RdVELNsP05AGA_lPNDFnQ5UTzZjRjKBwuUmzDUFhrfHcdeqjtdCH66ZNL8mekwMsAcQ1e0Yeip7DeNramxVREFTKy5RmWl552A10i07PwPVy1venwNiHDaSa82FxMzQ4s8hfZrsY5HVnH_aQfnqR1xIOS3GLVDSiSn13AF2xkh9zrMV81vgplEy0dQfMmgz8CStKzOi8oAuMbBE",
            contentDescription = "AiTrakt Logo",
            modifier = Modifier.size(120.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Welcome to AiTrakt",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Your intelligent media companion. Sign in to sync your library and chat with AI.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        when (uiState) {
            is LoginUiState.Loading -> {
                CircularProgressIndicator()
            }

            is LoginUiState.GoogleSignedIn -> {
                Text(
                    text = "Google Identity linked! Now connect your Trakt.tv account.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onTraktAuth,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Connect Trakt.tv")
                }
            }

            else -> {
                Button(
                    onClick = onGoogleSignIn,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sign in with Google")
                }

                if (uiState is LoginUiState.Error) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = uiState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginPreview() {
    AiTraktTheme {
        LoginContent(
            uiState = LoginUiState.Idle,
            onGoogleSignIn = {},
            onTraktAuth = {}
        )
    }
}
