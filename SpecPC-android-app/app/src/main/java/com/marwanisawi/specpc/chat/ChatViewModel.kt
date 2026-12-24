package com.marwanisawi.specpc.chat

import androidx.lifecycle.viewModelScope
import com.marwanisawi.specpc.data.ChatMessage
import com.marwanisawi.specpc.data.ChatUiState
import com.marwanisawi.specpc.data.PcSpec
import com.marwanisawi.specpc.data.ServerStatus
import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.network.PredictRequest
import com.marwanisawi.specpc.network.SpecPcApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.UUID
import kotlin.math.roundToInt
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.marwanisawi.specpc.data.SavedPcRepository
import com.marwanisawi.specpc.data.SavedPcSpec

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val api = SpecPcApiClient.service

    private val _uiState = MutableStateFlow(value = ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var cpuSearchJob: Job? = null
    private var gpuSearchJob: Job? = null
    private var gameSearchJob: Job? = null

    init {
        SavedPcRepository.init(context = application)
        observeSavedPcs()
        checkServerAndPreload()
        startStatusPolling()
    }

    private fun observeSavedPcs() {
        viewModelScope.launch {
            SavedPcRepository.savedPcs.collect { pcs ->
                _uiState.update { state ->
                    val shouldAutoFill = state.selectedSavedPcId == null &&
                            state.draftSpec.cpu.isBlank() &&
                            state.draftSpec.gpu.isBlank()
                    val defaultPc = pcs.firstOrNull { it.isDefault } ?: pcs.firstOrNull()

                    if (shouldAutoFill && defaultPc != null) {
                        state.copy(
                            savedPcs = pcs,
                            selectedSavedPcId = defaultPc.id,
                            draftSpec = PcSpec(
                                cpu = defaultPc.cpu,
                                gpu = defaultPc.gpu,
                                vramGb = defaultPc.vramGb,
                                ramGb = defaultPc.ramGb
                            )
                        )
                    } else state.copy(savedPcs = pcs)
                }
            }
        }
    }

    private fun checkServerAndPreload() {
        viewModelScope.launch {
            try {
                val health = api.healthCheck()
                val status =
                    if (health.status == "updating") ServerStatus.UPDATING
                    else ServerStatus.READY
                _uiState.update { it.copy(serverStatus = status) }
                val cpus = api.searchCpus(query = "", limit = 25).results
                val gpus = api.searchGpus(query = "", limit = 25).results
                val games = api.searchGames(query = "", limit = 25).results
                _uiState.update {
                    it.copy(cpuSuggestions = cpus, gpuSuggestions = gpus, gameSuggestions = games)
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(serverStatus = ServerStatus.OFFLINE) }
            }
        }
    }

    fun onBannerClick() = _uiState.update { it.copy(isSpecSheetVisible = true) }
    fun onSheetDismissed() = _uiState.update { it.copy(isSpecSheetVisible = false) }

    fun onSavedPcSelected(pc: SavedPcSpec) {
        _uiState.update {
            it.copy(
                selectedSavedPcId = pc.id,
                draftSpec = it.draftSpec.copy(
                    cpu = pc.cpu,
                    gpu = pc.gpu,
                    vramGb = pc.vramGb,
                    ramGb = pc.ramGb
                )
            )
        }
    }

    fun onCpuQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                selectedSavedPcId = null,
                draftSpec = it.draftSpec.copy(cpu = query)
            )
        }
        cpuSearchJob?.cancel()
        cpuSearchJob = viewModelScope.launch {
            delay(timeMillis = 250)
            runCatching { api.searchCpus(query, limit = 25).results }
                .onSuccess { list -> _uiState.update { it.copy(cpuSuggestions = list) } }
        }
    }

    fun onCpuSelected(cpu: String) {
        _uiState.update { it.copy(draftSpec = it.draftSpec.copy(cpu = cpu)) }
    }

    fun onGpuQueryChanged(query: String) {
        _uiState.update {
            it.copy(
                selectedSavedPcId = null,
                draftSpec = it.draftSpec.copy(gpu = query, vramGb = null)
            )
        }
        gpuSearchJob?.cancel()
        gpuSearchJob = viewModelScope.launch {
            delay(timeMillis = 250)
            runCatching { api.searchGpus(query, limit = 25).results }
                .onSuccess { list -> _uiState.update { it.copy(gpuSuggestions = list) } }
        }
    }

    fun onGpuSelected(item: GpuSearchItem) {
        _uiState.update {
            it.copy(
                draftSpec = it.draftSpec.copy(
                    gpu = item.name,
                    vramGb = item.vramGb.roundToInt()
                )
            )
        }
    }

    fun onRamSelected(ramGb: Int) {
        _uiState.update {
            it.copy(
                selectedSavedPcId = null,
                draftSpec = it.draftSpec.copy(ramGb = ramGb)
            )
        }
    }

    fun onTargetInputChanged(query: String) {
        _uiState.update { it.copy(targetInput = query) }
        gameSearchJob?.cancel()
        gameSearchJob = viewModelScope.launch {
            delay(timeMillis = 250)
            runCatching { api.searchGames(query, limit = 25).results }
                .onSuccess { list -> _uiState.update { it.copy(gameSuggestions = list) } }
        }
    }

    fun onGameSelected(game: String) {
        _uiState.update { it.copy(targetInput = game) }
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
                draftSpec =
                    if (it.selectedSavedPcId != null) it.draftSpec.copy(targetTitle = "")
                    else PcSpec(),
                targetInput = ""
            )
        }

        viewModelScope.launch {
            val forecastMsg = try {
                val response = api.predict(
                    request = PredictRequest(
                        cpu = spec.cpu,
                        gpu = spec.gpu,
                        ramGb = spec.ramGb.toDouble(),
                        game = spec.targetTitle
                    )
                )
                ChatMessage.Ai(
                    id = UUID.randomUUID().toString(),
                    text = "${response.verdict} — ${response.subtitle}",
                    gameTitle = spec.targetTitle,
                    forecast = response
                )
            } catch (e: HttpException) {
                val errorDetail = e.response()?.errorBody()?.string() ?: e.message()
                ChatMessage.Ai(
                    id = UUID.randomUUID().toString(),
                    text = "Could not run forecast (${e.code()}): $errorDetail"
                )
            } catch (e: Exception) {
                ChatMessage.Ai(
                    id = UUID.randomUUID().toString(),
                    text = "Unable to reach SpecPC server. Check your internet connection.\n(${e.localizedMessage})"
                )
            }
            _uiState.update {
                it.copy(isAiTyping = false, messages = it.messages + forecastMsg)
            }
        }
    }

    private fun buildUserSummary(spec: PcSpec): String = buildString {
        append("Forecast request for ${spec.targetTitle}\n")
        append("• CPU: ${spec.cpu}\n")
        append("• GPU: ${spec.gpu}${spec.vramGb?.let { " ($it GB VRAM)" } ?: ""}\n")
        append("• RAM: ${spec.ramGb} GB")
    }

    private fun startStatusPolling() {
        viewModelScope.launch {
            while (true) {
                val nextStatus = try {
                    when (api.healthCheck().status) {
                        "updating" -> ServerStatus.UPDATING
                        "online" -> ServerStatus.READY
                        else -> ServerStatus.OFFLINE
                    }
                } catch (_: Exception) {
                    if (_uiState.value.serverStatus == ServerStatus.READY ||
                        _uiState.value.serverStatus == ServerStatus.UPDATING
                    ) ServerStatus.UPDATING else ServerStatus.OFFLINE
                }
                _uiState.update { it.copy(serverStatus = nextStatus) }
                delay(timeMillis = 15_000)
            }
        }
    }
}