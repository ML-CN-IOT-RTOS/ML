package com.marwanisawi.specpc.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.marwanisawi.specpc.data.ChatMessage
import com.marwanisawi.specpc.data.ChatUiState
import com.marwanisawi.specpc.data.PcSpec
import com.marwanisawi.specpc.data.SpecOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class ChatViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(value = ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onBannerClick() {
        _uiState.update { it.copy(isSpecSheetVisible = true) }
    }

    fun onSheetDismissed() {
        _uiState.update { it.copy(isSpecSheetVisible = false) }
    }


    fun onCpuSelected(cpu: String) {
        _uiState.update { it.copy(draftSpec = it.draftSpec.copy(cpu = cpu)) }
    }

    fun onGpuSelected(gpu: String) {
        _uiState.update { state ->
            state.copy(
                draftSpec = state.draftSpec.copy(
                    gpu = gpu,
                    vramGb = SpecOptions.vramForGpu(gpu)
                )
            )
        }
    }

    fun onRamSelected(ramGb: Int) {
        _uiState.update { it.copy(draftSpec = it.draftSpec.copy(ramGb = ramGb)) }
    }

    fun onTargetInputChanged(value: String) {
        _uiState.update { it.copy(targetInput = value) }
    }

    fun onSpecSubmitted() {
        val current = _uiState.value
        val spec = current.draftSpec.copy(targetTitle = current.targetInput.trim())
        if (!spec.isComplete) {
            _uiState.update { it.copy(isSpecSheetVisible = false) }
            return
        }

        val userMessage = ChatMessage.User(
            id = UUID.randomUUID().toString(),
            text = buildUserSummary(spec),
            specSnapshot = spec
        )

        _uiState.update {
            it.copy(
                isSpecSheetVisible = false,
                messages = it.messages + userMessage,
                isAiTyping = true,
                draftSpec = PcSpec(),
                targetInput = ""
            )
        }

        viewModelScope.launch {
            delay(timeMillis = 1800 + Random.nextLong(until = 600))
            val forecast = ChatMessage.Ai(
                id = UUID.randomUUID().toString(),
                text = generateForecast(spec)
            )
            _uiState.update { it.copy(isAiTyping = false, messages = it.messages + forecast) }
        }
    }

    private fun buildUserSummary(spec: PcSpec): String = buildString {
        append("Forecast request for ${spec.targetTitle}\n")
        append("• CPU: ${spec.cpu}\n")
        append("• GPU: ${spec.gpu}${spec.vramGb?.let { " ($it GB VRAM)" } ?: ""}\n")
        append("• RAM: ${spec.ramGb} GB\n")
    }

    private fun generateForecast(spec: PcSpec): String {
        val fpsEstimate = 60 + Random.nextInt(from = 0, until = 80)
        val tier = when {
            fpsEstimate >= 120 -> "Excellent"
            fpsEstimate >= 90 -> "Very Good"
            fpsEstimate >= 60 -> "Good"
            else -> "Playable"
        }
        return buildString {
            append("Based on the ${spec.gpu} and ${spec.cpu}, ")
            append("${spec.targetTitle} should run at an estimated ")
            append("$fpsEstimate FPS (1080p, High settings) — rated $tier.\n\n")
            append("${spec.ramGb} GB RAM and ${spec.vramGb ?: 0} GB VRAM are ")
            append(
                if (spec.ramGb >= 16) "sufficient for smooth streaming and load times."
                else "below the recommended threshold — expect occasional stutter."
            )
        }
    }
}