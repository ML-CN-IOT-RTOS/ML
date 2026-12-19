package com.marwanisawi.specpc.data

sealed interface ChatMessage {
    val id: String

    data class User(
        override val id: String,
        val text: String,
        val specSnapshot: PcSpec? = null
    ) : ChatMessage

    data class Ai(
        override val id: String,
        val text: String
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
    val cpus = listOf(
        "Intel Core i5-12400F",
        "Intel Core i7-13700K",
        "Intel Core i9-14900K",
        "AMD Ryzen 5 5600X",
        "AMD Ryzen 7 7800X3D",
        "AMD Ryzen 9 7950X"
    )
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
    val gpus: List<String> = gpuVramMap.keys.toList()
    fun vramForGpu(gpu: String): Int? = gpuVramMap[gpu] ?: 8

    val ramOptionsGb = listOf(4, 8, 16, 32, 64)
}

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isSpecSheetVisible: Boolean = false,
    val isAiTyping: Boolean = false,
    val draftSpec: PcSpec = PcSpec(),
    val targetInput: String = ""
)