package com.marwanisawi.specpc.preferences

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.marwanisawi.specpc.data.SavedPcRepository
import com.marwanisawi.specpc.data.SavedPcSpec
import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.network.SpecPcApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.roundToInt

data class PcSpecsUiState(
    val savedPcs: List<SavedPcSpec> = emptyList(),
    val isEditorVisible: Boolean = false,
    val editingId: String? = null,
    val pcName: String = "",
    val cpu: String = "",
    val gpu: String = "",
    val vramGb: Int? = null,
    val ramGb: Int = 16,
    val isDefault: Boolean = false,
    val cpuSuggestions: List<String> = emptyList(),
    val gpuSuggestions: List<GpuSearchItem> = emptyList()
) {
    val canSave: Boolean
        get() = pcName.isNotBlank() && cpu.isNotBlank() && gpu.isNotBlank() && vramGb != null
}

class PcSpecsViewModel(application: Application) : AndroidViewModel(application) {
    private val api = SpecPcApiClient.service

    private val _uiState = MutableStateFlow(PcSpecsUiState())
    val uiState: StateFlow<PcSpecsUiState> = _uiState.asStateFlow()

    private var cpuSearchJob: Job? = null
    private var gpuSearchJob: Job? = null

    init {
        SavedPcRepository.init(application)

        viewModelScope.launch {
            SavedPcRepository.savedPcs.collect { list ->
                _uiState.update { it.copy(savedPcs = list) }
            }
        }

        preloadHardwareSuggestions()
    }

    private fun preloadHardwareSuggestions() {
        viewModelScope.launch {
            runCatching {
                val cpus = api.searchCpus(query = "", limit = 25).results
                val gpus = api.searchGpus(query = "", limit = 25).results
                _uiState.update { it.copy(cpuSuggestions = cpus, gpuSuggestions = gpus) }
            }
        }
    }

    fun onAddNewClick() {
        _uiState.update {
            it.copy(
                isEditorVisible = true,
                editingId = null,
                pcName = "",
                cpu = "",
                gpu = "",
                vramGb = null,
                ramGb = 16,
                isDefault = it.savedPcs.isEmpty()
            )
        }
    }

    fun onEditClick(pc: SavedPcSpec) {
        _uiState.update {
            it.copy(
                isEditorVisible = true,
                editingId = pc.id,
                pcName = pc.name,
                cpu = pc.cpu,
                gpu = pc.gpu,
                vramGb = pc.vramGb,
                ramGb = pc.ramGb,
                isDefault = pc.isDefault
            )
        }
    }

    fun onDismissEditor() {
        _uiState.update { it.copy(isEditorVisible = false) }
    }

    fun onNameChanged(name: String) {
        _uiState.update { it.copy(pcName = name) }
    }

    fun onCpuQueryChanged(query: String) {
        _uiState.update { it.copy(cpu = query) }
        cpuSearchJob?.cancel()
        cpuSearchJob = viewModelScope.launch {
            delay(250)
            runCatching { api.searchCpus(query, limit = 25).results }
                .onSuccess { list -> _uiState.update { it.copy(cpuSuggestions = list) } }
        }
    }

    fun onCpuSelected(cpu: String) {
        _uiState.update { it.copy(cpu = cpu) }
    }

    fun onGpuQueryChanged(query: String) {
        _uiState.update { it.copy(gpu = query, vramGb = null) }
        gpuSearchJob?.cancel()
        gpuSearchJob = viewModelScope.launch {
            delay(250)
            runCatching { api.searchGpus(query, limit = 25).results }
                .onSuccess { list -> _uiState.update { it.copy(gpuSuggestions = list) } }
        }
    }

    fun onGpuSelected(item: GpuSearchItem) {
        _uiState.update {
            it.copy(gpu = item.name, vramGb = item.vramGb.roundToInt())
        }
    }

    fun onRamSelected(ramGb: Int) {
        _uiState.update { it.copy(ramGb = ramGb) }
    }

    fun onDefaultToggled(isDefault: Boolean) {
        _uiState.update { it.copy(isDefault = isDefault) }
    }

    fun onSavePc() {
        val current = _uiState.value
        val vram = current.vramGb ?: return
        if (!current.canSave) return

        val spec = SavedPcSpec(
            id = current.editingId ?: UUID.randomUUID().toString(),
            name = current.pcName.trim(),
            cpu = current.cpu.trim(),
            gpu = current.gpu.trim(),
            vramGb = vram,
            ramGb = current.ramGb,
            isDefault = current.isDefault
        )
        SavedPcRepository.savePc(spec)
        _uiState.update { it.copy(isEditorVisible = false) }
    }

    fun onDeletePc(id: String) {
        SavedPcRepository.deletePc(id)
    }

    fun onSetDefault(id: String) {
        SavedPcRepository.setDefault(id)
    }
}