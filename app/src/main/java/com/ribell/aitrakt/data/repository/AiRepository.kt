package com.ribell.aitrakt.data.repository

import com.google.firebase.ai.Chat
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.content
import com.ribell.aitrakt.data.local.dao.ChatDao
import com.ribell.aitrakt.data.local.entities.ChatMessageEntity
import com.ribell.aitrakt.model.ChatMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

class AiRepository(
    private val generativeModel: GenerativeModel,
    private val chatDao: ChatDao
) {
    // In-memory chat session to handle multi-turn efficiently
    private var activeChatSession: Chat? = null

    val messages: Flow<List<ChatMessage>> = chatDao.getAllMessages().map { entities ->
        entities.map { entity ->
            ChatMessage(
                id = entity.id,
                text = entity.text,
                isUser = entity.isUser,
                timestamp = entity.timestamp
            )
        }
    }

    private suspend fun getChatSession(): Chat {
        val currentSession = activeChatSession
        if (currentSession != null) return currentSession

        // If no active session, resume from database history
        val historyEntities = chatDao.getAllMessages().first()
        val history = historyEntities.map { entity ->
            content(role = if (entity.isUser) "user" else "model") {
                text(entity.text)
            }
        }

        val newSession = generativeModel.startChat(history)
        activeChatSession = newSession
        return newSession
    }

    suspend fun sendMessage(text: String, contextData: String) {
        // 1. Get or initialize the multi-turn session
        val chat = getChatSession()
        val isFirstMessage = chat.history.isEmpty()

        // 2. Save new user message to local DB for UI persistence
        val userMessage = ChatMessageEntity(
            id = UUID.randomUUID().toString(),
            text = text,
            isUser = true,
            timestamp = System.currentTimeMillis()
        )
        chatDao.insertMessage(userMessage)

        // 3. Send message through the active session
        try {
            // Include user context data only for the very first message of the session
            val inputPrompt = if (isFirstMessage) {
                "User Data Context:\n$contextData\n\nUser Query: $text"
            } else {
                text
            }

            val response = chat.sendMessage(inputPrompt)
            val aiResponseText = response.text ?: "I'm sorry, I couldn't process that."

            // 4. Save AI response to local DB
            val aiMessage = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                text = aiResponseText,
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
            chatDao.insertMessage(aiMessage)
        } catch (e: Exception) {
            val errorMessage = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                text = "Error: ${e.message}",
                isUser = false,
                timestamp = System.currentTimeMillis()
            )
            chatDao.insertMessage(errorMessage)
        }
    }

    suspend fun clearChat() {
        activeChatSession = null
        chatDao.clearChat()
    }
}
