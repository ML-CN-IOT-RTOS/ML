package com.marwanisawi.specpc.data

import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.network.PredictResponse

sealed interface ChatMessage {
    val id: String

    data class User(
        override val id: String,
        val text: String,
        val specSnapshot: PcSpec? = null
    ) : ChatMessage

    data class Ai(
        override val id: String,
        val text: String,
        val gameTitle: String? = null,
        val forecast: PredictResponse? = null
    ) : ChatMessage
}

data class PcSpec(
    val cpu: String = "",
    val gpu: String = "",
    val ramGb: Int = 16,
    val vramGb: Int? = null,
    val targetTitle: String = ""
) {
    val isComplete: Boolean
        get() = cpu.isNotBlank() && gpu.isNotBlank() && ramGb > 0 && targetTitle.isNotBlank()
}

object SpecOptions {
    private val gpuVramMap = mapOf(
        "NVIDIA GTX 1060" to 6,
        "NVIDIA GTX 1660 Super" to 6,
        "NVIDIA RTX 2060" to 6,
        "NVIDIA RTX 3060" to 12,
        "NVIDIA RTX 3060 Ti" to 8,
        "NVIDIA RTX 3070" to 8,
        "NVIDIA RTX 4060" to 8,
        "NVIDIA RTX 4070" to 12,
        "NVIDIA RTX 4070 Super" to 12,
        "NVIDIA RTX 4080" to 16,
        "NVIDIA RTX 4090" to 24,
        "AMD RX 6600" to 8,
        "AMD RX 6700 XT" to 12,
        "AMD RX 7600" to 8,
        "AMD RX 7800 XT" to 16
    )

    val ramOptionsGb = listOf(4, 8, 16, 32, 64)
}
enum class ServerStatus { CONNECTING, READY, UPDATING, OFFLINE }
data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isSpecSheetVisible: Boolean = false,
    val isAiTyping: Boolean = false,
    val serverStatus: ServerStatus = ServerStatus.CONNECTING,
    val draftSpec: PcSpec = PcSpec(),
    val targetInput: String = "",
    val cpuSuggestions: List<String> = emptyList(),
    val gpuSuggestions: List<GpuSearchItem> = emptyList(),
    val gameSuggestions: List<String> = emptyList()
)