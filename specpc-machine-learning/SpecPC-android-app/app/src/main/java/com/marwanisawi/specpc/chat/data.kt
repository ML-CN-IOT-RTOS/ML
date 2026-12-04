package com.marwanisawi.specpc.chat

data class ChatMessage(
    val id: String,
    val text: String,
    val isUser: Boolean,
    val isLoading: Boolean = false
)

data class HardwareSpecs(
    val cpu: String = "",
    val gpu: String = "",
    val ram: String = "",
    val targetGame: String = ""
)