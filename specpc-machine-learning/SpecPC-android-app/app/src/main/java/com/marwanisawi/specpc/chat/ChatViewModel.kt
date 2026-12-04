package com.marwanisawi.specpc.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<ChatMessage>>(value = emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()
    private val _isSheetOpen = MutableStateFlow(value = false)
    val isSheetOpen: StateFlow<Boolean> = _isSheetOpen.asStateFlow()

    init {
        _messages.value = listOf(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                text = "Welcome to SpecPC. Please tap the banner to enter your hardware specifications and target software.",
                isUser = false
            )
        )
    }

    fun openBottomSheet() {
        _isSheetOpen.value = true
    }

    fun closeBottomSheet() {
        _isSheetOpen.value = false
    }

    fun submitHardwareSpecs(specs: HardwareSpecs) {
        viewModelScope.launch {
            val userText = """
                CPU: ${specs.cpu}
                GPU: ${specs.gpu}
                RAM: ${specs.ram} GB
                Target: ${specs.targetGame}
            """.trimIndent()

            val userMessage = ChatMessage(
                id = UUID.randomUUID().toString(),
                text = userText,
                isUser = true
            )
            addMessage(userMessage)

            val loadingId = UUID.randomUUID().toString()
            val loadingMessage = ChatMessage(
                id = loadingId,
                text = "Analyzing performance and predicting temperatures...",
                isUser = false,
                isLoading = true
            )
            addMessage(loadingMessage)

            delay(timeMillis = 2500)

            // 4. Generate the prediction
            val finalResponse = generateMockPrediction(specs)

            // 5. Update the loading message with the final AI response
            _messages.update { currentList ->
                currentList.map { msg ->
                    if (msg.id == loadingId) {
                        msg.copy(
                            text = finalResponse,
                            isLoading = false
                        )
                    } else {
                        msg
                    }
                }
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        _messages.update { currentList ->
            // We simply append to the list.
            // The LazyColumn in ChatUI uses reverseLayout = true, so the UI handles the correct visual ordering.
            currentList + message
        }
    }

    private fun generateMockPrediction(specs: HardwareSpecs): String {
        return """
            Forecast Complete:
            • Expected FPS: 65 - 78 FPS
            • Recommended Settings: High / Ultra
            • Thermal Forecast: Normal (GPU ~75°C)
            
            Based on the ${specs.gpu} and ${specs.cpu}, your system can handle ${specs.targetGame} smoothly. To maintain optimal hardware longevity, consider keeping graphical resolutions conservative and locking the frame rate.
        """.trimIndent()
    }
}