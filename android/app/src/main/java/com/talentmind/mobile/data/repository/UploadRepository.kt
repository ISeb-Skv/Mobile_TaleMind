package com.talentmind.mobile.data.repository

import android.content.Context
import com.talentmind.mobile.data.remote.ApiService
import com.talentmind.mobile.data.remote.UploadResponse
import com.talentmind.mobile.data.remote.InterviewDto
import com.talentmind.mobile.util.FileUtils
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

class UploadRepository @Inject constructor(
    private val api: ApiService,
    @ApplicationContext private val context: Context

) {
    suspend fun uploadRecording(
        candidateId: String,
        vacancyId: String,
        consentGranted: Boolean,
        fileUri: Uri
    ): Result<UploadResponse> {
        return try {
            val filePart = FileUtils.uriToMultipart(context, fileUri)
                ?: return Result.failure(Exception("Не удалось прочитать файл"))

            val candidateBody = candidateId.toRequestBody("text/plain".toMediaTypeOrNull())
            val vacancyBody = vacancyId.toRequestBody("text/plain".toMediaTypeOrNull())
            val consentBody = consentGranted.toString().toRequestBody("text/plain".toMediaTypeOrNull())

            val response = api.uploadRecording(candidateBody, vacancyBody, consentBody, filePart)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Ошибка сервера: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Сетевая ошибка: ${e.message}"))
        }
    }

    suspend fun getInterviews(): Result<List<InterviewDto>> {
        return try {
            val response = api.getInterviews()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Ошибка загрузки списка: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Сетевая ошибка: ${e.message}"))
        }
    }
}