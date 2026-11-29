package com.talentmind.mobile.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.GET

data class TokenResponse(
    val access_token: String,
    val token_type: String
)

data class UploadResponse(
    val interview_id: String,
    val status: String,
    val media_url: String
)

data class InterviewDto(
    val id: String,
    val candidate_id: String,
    val status: String,
    val created_at: String,
    val error_message: String?
)

interface ApiService {
    @FormUrlEncoded
    @POST("auth/token")
    suspend fun login(
        @Field("username") email: String,
        @Field("password") password: String
    ): Response<TokenResponse>

    // Новый метод для загрузки файла
    @Multipart
    @POST("upload")
    suspend fun uploadRecording(
        @Part("candidate_id") candidateId: RequestBody,
        @Part("vacancy_id") vacancyId: RequestBody,
        @Part("consent_granted") consentGranted: RequestBody,
        @Part file: MultipartBody.Part
    ): Response<UploadResponse>

    @GET("interviews")
    suspend fun getInterviews(): Response<List<InterviewDto>>
}