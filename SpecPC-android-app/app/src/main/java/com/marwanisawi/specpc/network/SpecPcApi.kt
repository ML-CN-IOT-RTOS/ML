package com.marwanisawi.specpc.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@Serializable
data class HealthResponse(
    val status: String,
    val model: String = "",
    @SerialName("cpus_loaded") val cpusLoaded: Int = 0,
    @SerialName("gpus_loaded") val gpusLoaded: Int = 0,
    @SerialName("games_loaded") val gamesLoaded: Int = 0
)

@Serializable
data class StringSearchResponse(
    val results: List<String> = emptyList()
)

@Serializable
data class GpuSearchItem(
    val name: String,
    @SerialName("vram_gb") val vramGb: Double
)

@Serializable
data class GpuSearchResponse(
    val results: List<GpuSearchItem> = emptyList()
)

@Serializable
data class PredictRequest(
    val cpu: String,
    val gpu: String,
    @SerialName("ram_gb") val ramGb: Double,
    val game: String
)

@Serializable
data class ConfidenceDto(
    @SerialName("cant_run") val cantRun: Double,
    val minimum: Double,
    val recommended: Double
)

@Serializable
data class EstimatedFpsDto(
    val medium: Int,
    val max: Int
)

@Serializable
data class ComparisonItemDto(
    val component: String,
    @SerialName("your_pc") val yourPc: String,
    @SerialName("game_min") val gameMin: String,
    val status: String
)

@Serializable
data class PredictResponse(
    @SerialName("verdict_code") val verdictCode: Int,
    val verdict: String,
    val subtitle: String,
    val confidence: ConfidenceDto,
    @SerialName("estimated_fps_1080p") val estimatedFps1080p: EstimatedFpsDto? = null,
    @SerialName("cpu_tier") val cpuTier: String,
    @SerialName("pc_vram_gb") val pcVramGb: Double,
    val comparison: List<ComparisonItemDto> = emptyList()
)

interface SpecPcApiService {
    @GET("/")
    suspend fun healthCheck(): HealthResponse

    @GET("/search/cpus")
    suspend fun searchCpus(
        @Query(value = "q") query: String = "",
        @Query(value = "limit") limit: Int = 50
    ): StringSearchResponse

    @GET("/search/gpus")
    suspend fun searchGpus(
        @Query(value = "q") query: String = "",
        @Query(value = "limit") limit: Int = 50
    ): GpuSearchResponse

    @GET("/search/games")
    suspend fun searchGames(
        @Query(value = "q") query: String = "",
        @Query(value = "limit") limit: Int = 50
    ): StringSearchResponse

    @POST("/predict")
    suspend fun predict(@Body request: PredictRequest): PredictResponse
}

object SpecPcApiClient {
    private const val BASE_URL = "http://92.6.237.240:8000/"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, unit = TimeUnit.SECONDS)
        .readTimeout(25, unit = TimeUnit.SECONDS)
        .writeTimeout(15, unit = TimeUnit.SECONDS)
        .build()

    val service: SpecPcApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(SpecPcApiService::class.java)
    }
}