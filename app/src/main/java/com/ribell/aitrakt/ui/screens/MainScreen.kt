package com.ribell.aitrakt.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.ribell.aitrakt.ui.navigation.AppNavDisplay
import com.ribell.aitrakt.ui.navigation.Route

@Composable
fun MainScreen() {
    val backStack = remember { mutableStateListOf<Route>(Route.Dashboard) }
    val currentRoute = backStack.lastOrNull() ?: Route.Dashboard

    NavigationSuiteScaffold(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        navigationSuiteItems = {
            item(
                selected = currentRoute is Route.Dashboard,
                onClick = {
                    if (currentRoute !is Route.Dashboard) {
                        backStack.clear()
                        backStack.add(Route.Dashboard)
                    }
                },
                icon = { Icon(Icons.Rounded.Dashboard, contentDescription = "Dashboard") },
                label = { Text("Dashboard") }
            )
            item(
                selected = currentRoute is Route.Chat,
                onClick = {
                    if (currentRoute !is Route.Chat) {
                        backStack.clear()
                        backStack.add(Route.Chat)
                    }
                },
                icon = { Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Chat") },
                label = { Text("AI Chat") }
            )
        }
    ) {
        AppNavDisplay(
            backStack = backStack,
            modifier = Modifier.fillMaxSize()
        )
    }
}
