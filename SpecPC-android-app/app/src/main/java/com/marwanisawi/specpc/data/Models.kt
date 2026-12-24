package com.marwanisawi.specpc.data

import com.marwanisawi.specpc.network.GpuSearchItem
import com.marwanisawi.specpc.network.PredictResponse
import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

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
    val gameSuggestions: List<String> = emptyList(),
    val savedPcs: List<SavedPcSpec> = emptyList(),
    val selectedSavedPcId: String? = null
)

@Serializable
data class SavedPcSpec(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val cpu: String,
    val gpu: String,
    val vramGb: Int,
    val ramGb: Int,
    val isDefault: Boolean = false
)

object SavedPcRepository {
    private const val PREFS_NAME = "specpc_local_storage"
    private const val KEY_SAVED_PCS = "saved_pcs_json"

    private val json = Json { ignoreUnknownKeys = true }
    private var prefs: SharedPreferences? = null

    private val _savedPcs = MutableStateFlow<List<SavedPcSpec>>(value = emptyList())
    val savedPcs: StateFlow<List<SavedPcSpec>> = _savedPcs.asStateFlow()

    fun init(context: Context) {
        if (prefs != null) return
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _savedPcs.value = loadFromPrefs()
    }

    fun savePc(spec: SavedPcSpec) {
        val current = _savedPcs.value.toMutableList()
        val existingIndex = current.indexOfFirst { it.id == spec.id }

        val shouldBeDefault = spec.isDefault || current.isEmpty()
        val normalized = spec.copy(isDefault = shouldBeDefault)

        val updated = current.map {
            if (shouldBeDefault) it.copy(isDefault = false) else it
        }.toMutableList()

        if (existingIndex >= 0) {
            updated[existingIndex] = normalized
        } else {
            updated.add(index = 0, element = normalized)
        }

        if (updated.isNotEmpty() && updated.none { it.isDefault }) {
            updated[0] = updated[0].copy(isDefault = true)
        }

        persist(list = updated)
    }

    fun deletePc(id: String) {
        val updated = _savedPcs.value.filterNot { it.id == id }.toMutableList()
        if (updated.isNotEmpty() && updated.none { it.isDefault }) {
            updated[0] = updated[0].copy(isDefault = true)
        }
        persist(list = updated)
    }

    fun setDefault(id: String) {
        val updated = _savedPcs.value.map { it.copy(isDefault = it.id == id) }
        persist(list = updated)
    }

    private fun persist(list: List<SavedPcSpec>) {
        _savedPcs.value = list
        prefs?.edit()?.putString(KEY_SAVED_PCS, json.encodeToString(list))?.apply()
    }

    private fun loadFromPrefs(): List<SavedPcSpec> {
        val raw = prefs?.getString(KEY_SAVED_PCS, null) ?: return emptyList()
        return runCatching { json.decodeFromString<List<SavedPcSpec>>(raw) }
            .getOrDefault(defaultValue = emptyList())
    }
}