package com.ribell.aitrakt.ui.screens.auth

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.net.toUri
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ribell.aitrakt.BuildConfig
import com.ribell.aitrakt.data.local.UserPreferences
import com.ribell.aitrakt.data.remote.NetworkModule
import com.ribell.aitrakt.data.remote.TokenRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun onGoogleSignIn(context: Context) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val credentialManager = CredentialManager.create(context)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val googleIdTokenCredential =
                        GoogleIdTokenCredential.createFrom(credential.data)
                    val googleIdToken = googleIdTokenCredential.idToken
                    Log.d("LoginViewModel", "Google ID Token: $googleIdToken")

                    userPreferences.saveGoogleUser(
                        googleIdTokenCredential.displayName,
                        googleIdTokenCredential.id
                    )
                    _uiState.value = LoginUiState.GoogleSignedIn
                } else {
                    Log.e("LoginViewModel", "Unexpected credential type: ${credential.type}")
                    _uiState.value =
                        LoginUiState.Error("Unexpected credential type: ${credential.type}")
                }
            } catch (e: GetCredentialException) {
                Log.e("LoginViewModel", "Credential Manager Error: ${e.message}", e)
                _uiState.value = LoginUiState.Error("Google Sign-In failed: ${e.message}")
            } catch (e: Exception) {
                Log.e("LoginViewModel", "Unknown error during Google Sign-In", e)
                _uiState.value = LoginUiState.Error("An unexpected error occurred")
            }
        }
    }

    fun onTraktAuth(context: Context) {
        val authUrl = "https://trakt.tv/oauth/authorize" +
                "?response_type=code" +
                "&client_id=${BuildConfig.TRAKT_CLIENT_ID}" +
                "&redirect_uri=aitrakt://auth"

        val intent = Intent(Intent.ACTION_VIEW, authUrl.toUri())
        context.startActivity(intent)
    }

    fun handleTraktCode(code: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState.Loading
            try {
                val response = NetworkModule.traktAuthService.getAccessToken(
                    TokenRequest(
                        code = code,
                        clientId = BuildConfig.TRAKT_CLIENT_ID,
                        clientSecret = BuildConfig.TRAKT_CLIENT_SECRET,
                        redirectUri = "aitrakt://auth"
                    )
                )
                userPreferences.saveTraktTokens(response.accessToken, response.refreshToken)
                _uiState.value = LoginUiState.Success
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error("Trakt Auth failed: ${e.message}")
            }
        }
    }
}

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data object GoogleSignedIn : LoginUiState
    data object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}
