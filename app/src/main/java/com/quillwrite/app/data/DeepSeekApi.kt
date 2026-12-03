package com.quillwrite.app.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface DeepSeekApi {
    @POST("chat/completions")
    suspend fun chat(@Body request: ChatRequest): Response<ChatResponse>
}
