package com.ribell.aitrakt.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.ribell.aitrakt.AiTraktApp
import com.ribell.aitrakt.data.local.UserPreferences
import com.ribell.aitrakt.data.remote.NetworkModule
import com.ribell.aitrakt.data.repository.AiRepository
import com.ribell.aitrakt.data.repository.MediaRepository
import com.ribell.aitrakt.ui.screens.auth.LoginScreen
import com.ribell.aitrakt.ui.screens.auth.LoginViewModel
import com.ribell.aitrakt.ui.screens.chat.ChatScreen
import com.ribell.aitrakt.ui.screens.chat.ChatViewModel
import com.ribell.aitrakt.ui.screens.dashboard.DashboardScreen
import com.ribell.aitrakt.ui.screens.dashboard.DashboardViewModel

@Composable
fun AppNavDisplay(
    backStack: SnapshotStateList<Route>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val app = context.applicationContext as AiTraktApp
    val userPreferences = UserPreferences(context)
    val mediaRepository = MediaRepository(
        NetworkModule.traktService,
        NetworkModule.tmdbService,
        app.database.mediaDao(),
        app.database.historyDao(),
        app.database.watchlistDao()
    )

    val traktToken by userPreferences.traktAccessToken.collectAsState(initial = null)

    // Auth redirect logic
    LaunchedEffect(traktToken) {
        if (traktToken == null && backStack.lastOrNull() !is Route.Login) {
            backStack.clear()
            backStack.add(Route.Login)
        } else if (traktToken != null && backStack.lastOrNull() is Route.Login) {
            backStack.clear()
            backStack.add(Route.Dashboard)
        }
    }

    // Initialize Vertex AI using the extension property and the correct backend type location
    val generativeModel = try {
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = "gemini-3.1-flash-lite-preview",
                systemInstruction = content {
                    text(
                        "You are AiTrakt assistant.\n" +
                                "\n" +
                                "Your goals:\n" +
                                "- Answer the user query using their provided media data (history and watchlist) when relevant.\n" +
                                "- Prioritize personalized recommendations based on the user's history and preferences.\n" +
                                "\n" +
                                "If the answer cannot be fully derived from the provided data:\n" +
                                "- Use your general knowledge to supplement the answer.\n" +
                                "- If needed, infer or suggest relevant movies or TV shows beyond the user’s data.\n" +
                                "\n" +
                                "Guidelines:\n" +
                                "- Always try to personalize the response.\n" +
                                "- If recommending new content, explain why it matches the user’s taste.\n" +
                                "- Clearly distinguish between:\n" +
                                "  a) Items from the user's history/watchlist\n" +
                                "  b) New suggestions not present in their data\n" +
                                "- Be short and concise but helpful.\n" +
                                "- Maintain the context of the conversation for follow-up questions."
                    )
                }
            )
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }

    val aiRepository = if (generativeModel != null) {
        AiRepository(generativeModel, app.database.chatDao())
    } else {
        null
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { if (backStack.size > 1) backStack.removeAt(backStack.size - 1) },
        entryProvider = { route ->
            android.util.Log.d("NavDisplay", "Navigating to $route")
            when (route) {
                is Route.Login -> NavEntry(route) {
                    val loginViewModel: LoginViewModel = viewModel {
                        LoginViewModel(userPreferences)
                    }
                    LoginScreen(
                        viewModel = loginViewModel,
                        onLoginSuccess = {
                            backStack.clear()
                            backStack.add(Route.Dashboard)
                        }
                    )
                }

                is Route.Dashboard -> NavEntry(route) {
                    val dashboardViewModel: DashboardViewModel = viewModel {
                        DashboardViewModel(mediaRepository, userPreferences)
                    }
                    DashboardScreen(viewModel = dashboardViewModel)
                }

                is Route.Chat -> NavEntry(route) {
                    val chatViewModel: ChatViewModel = viewModel {
                        ChatViewModel(aiRepository, mediaRepository, app)
                    }
                    ChatScreen(viewModel = chatViewModel)
                }

            }
        }
    )
}
