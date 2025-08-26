package com.theflyy.leapaidairy.ui.theme

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.theflyy.leapaidairy.data.AppDatabase
import com.theflyy.leapaidairy.data.ChatRepository
import com.theflyy.leapaidairy.model.LocalModelManager

// Leap SDK imports
import ai.liquid.leap.Conversation
import ai.liquid.leap.message.MessageResponse

// Coroutines & Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect

data class UiMessage(val role: String, val content: String)

data class ChatState(
    val messages: List<UiMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val error: String? = null
)

class ChatViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ChatRepository(AppDatabase.get(app).messages())
    private var conversation: Conversation? = null

    val state: StateFlow<ChatState> =
        repo.messages()
            .map { list -> ChatState(messages = list.map { UiMessage(it.role, it.content) }) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ChatState())

    fun clearChat() {
        viewModelScope.launch {
            repo.clear()
            conversation = null
        }
    }

    fun sendUserMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repo.add("user", text)
            startGeneration(text)
        }
    }

    private fun ensureConversation(): Conversation? {
        val runner = LocalModelManager.getRunnerOrNull()
        if (runner == null) return null
        if (conversation == null) {
            conversation = runner.createConversation(systemPrompt = null)
        }
        return conversation
    }

    private fun startGeneration(userText: String) {
        viewModelScope.launch {
            val conv = ensureConversation()
            if (conv == null) {
                repo.add("assistant", "Model not loaded yet. Please wait a moment and try again.")
                return@launch
            }

            val buffer = StringBuilder()

            // Conversation.generateResponse(...) returns Flow<MessageResponse>
            conv.generateResponse(userText)
                .onEach { resp ->
                    when (resp) {
                        is MessageResponse.Chunk -> {
                            // If you want visible streaming, upsert a temp message here.
                            buffer.append(resp.text)
                        }
                        is MessageResponse.ReasoningChunk -> {
                            // Optional: ignore or log reasoning
                        }
                        is MessageResponse.FunctionCalls -> {
                            // Optional: handle function calls
                        }
                        is MessageResponse.Complete -> {
                            // Persist the final assistant message
                            repo.add("assistant", buffer.toString())
                        }
                    }
                }
                .catch { e ->
                    repo.add("assistant", "Error generating reply: ${e.message ?: "unknown"}")
                }
                .collect() // must be inside a coroutine (we're in viewModelScope.launch)
        }
    }
}
