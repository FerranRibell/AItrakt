package com.ribell.aitrakt.ui.screens.chat

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ribell.aitrakt.data.repository.AiRepository
import com.ribell.aitrakt.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(
    private val aiRepository: AiRepository?,
    private val mediaRepository: MediaRepository,
    application: Application
) : ViewModel() {

    val voiceToTextParser = VoiceToTextParser(application)

    val messages = aiRepository?.messages?.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    ) ?: MutableStateFlow(emptyList())

    private val _isSending = MutableStateFlow(false)
    val isSending = _isSending.asStateFlow()

    fun sendMessage(text: String) {
        if (aiRepository == null) return
        viewModelScope.launch {
            _isSending.value = true
            val history = mediaRepository.history.first()
            val watchlist = mediaRepository.watchlist.first()

            val contextData =
                "History: ${history.joinToString { "${it.media?.title} / ${it.media?.episodeTitle}" }}\n" +
                        "Watchlist: ${watchlist.joinToString { "${it.second?.title} / ${it.second?.episodeTitle}" }}"

            aiRepository.sendMessage(text, contextData)
            _isSending.value = false
        }
    }
}
