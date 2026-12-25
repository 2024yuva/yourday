package com.example.yourday.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class TaskItem(
    val title: String,
    val estimated_minutes: Int
)

data class AgentMessageRequest(
    val message: String
)

data class AgentMessageResponse(
    val reply: String,
    val intent: String,
    val tasks: List<TaskItem>,
    val first_action: String
)

interface ApiService {
    @POST("/api/agent/message")
    suspend fun sendMessage(@Body request: AgentMessageRequest): AgentMessageResponse

    @GET("/api/health")
    suspend fun healthCheck(): Map<String, String>

    companion object {
        private const val BASE_URL = "http://10.0.2.2:8000/" // Android emulator localhost

        fun create(): ApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
