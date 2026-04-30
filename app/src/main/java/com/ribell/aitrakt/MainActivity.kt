package com.ribell.aitrakt

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ribell.aitrakt.data.local.UserPreferences
import com.ribell.aitrakt.ui.screens.MainScreen
import com.ribell.aitrakt.ui.screens.auth.LoginViewModel
import com.ribell.aitrakt.ui.theme.AiTraktTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val userPreferences = UserPreferences(applicationContext)
        val loginViewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(userPreferences) as T
            }
        })[LoginViewModel::class.java]

        // Handle Deep Link for Trakt Auth
        intent?.data?.let { uri ->
            if (uri.scheme == "aitrakt" && uri.host == "auth") {
                val code = uri.getQueryParameter("code")
                if (code != null) {
                    loginViewModel.handleTraktCode(code)
                }
            }
        }

        setContent {
            AiTraktTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    MainScreen()
                }
            }
        }
    }
}
