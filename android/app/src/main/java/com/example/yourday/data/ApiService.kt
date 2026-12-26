package com.example.yourday.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class TaskItem(
    val id: String? = null,
    val title: String,
    val estimated_minutes: Int,
    val completed: Boolean = false
)

data class CalendarProposalItem(
    val id: String? = null,
    val event_title: String,
    val proposed_time: String? = null,
    val status: String = "pending"
)

data class AgentMessageRequest(
    val message: String,
    val user_email: String? = "developer@yourday.app",
    val persist: Boolean = true,
    val language_code: String = "en-IN",
    val user_name: String? = null
)

data class TtsRequest(
    val text: String,
    val language_code: String = "en-IN",
    val speaker: String? = null
)

data class TtsResponse(
    val audio_base64: String,
    val mime_type: String = "audio/mp3",
    val language_code: String
)

data class SttRequest(
    val audio_base64: String,
    val language_code: String = "en-IN",
    val audio_format: String = "m4a"
)

data class SttResponse(
    val transcript: String,
    val language_code: String
)

data class AgentMessageResponse(
    val reply: String,
    val intent: String,
    val tasks: List<TaskItem>,
    val first_action: String,
    val calendar_proposals: List<CalendarProposalItem> = emptyList(),
    val persisted: Boolean = false
)

data class TaskCreateRequest(
    val title: String,
    val estimated_minutes: Int = 15,
    val due_date: String? = null,
    val user_email: String? = "developer@yourday.app"
)

data class TaskUpdateRequest(
    val title: String? = null,
    val estimated_minutes: Int? = null,
    val completed: Boolean? = null
)

data class TaskOut(
    val id: String,
    val title: String,
    val estimated_minutes: Int,
    val completed: Boolean,
    val due_date: String? = null,
    val created_at: String? = null
)

interface ApiService {
    @POST("/api/agent/message")
    suspend fun sendMessage(@Body request: AgentMessageRequest): AgentMessageResponse

    @POST("/api/voice/tts")
    suspend fun synthesizeSpeech(@Body request: TtsRequest): TtsResponse

    @POST("/api/voice/stt")
    suspend fun transcribeAudio(@Body request: SttRequest): SttResponse

    @GET("/api/health")
    suspend fun healthCheck(): Map<String, Any>

    @GET("/api/tasks")
    suspend fun listTasks(): List<TaskOut>

    @POST("/api/tasks")
    suspend fun createTask(@Body request: TaskCreateRequest): TaskOut

    @PATCH("/api/tasks/{task_id}")
    suspend fun updateTask(
        @Path("task_id") taskId: String,
        @Body request: TaskUpdateRequest
    ): TaskOut

    @DELETE("/api/tasks/{task_id}")
    suspend fun deleteTask(@Path("task_id") taskId: String)

    companion object {
        private const val BASE_URL = "http://10.0.2.2:8000/" // Android emulator localhost

        fun create(): ApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val okHttpClient = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(45, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
