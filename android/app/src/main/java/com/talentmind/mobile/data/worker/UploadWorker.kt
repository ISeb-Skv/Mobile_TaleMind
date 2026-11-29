package com.talentmind.mobile.data.worker

import android.content.Context
import android.net.Uri
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.talentmind.mobile.data.repository.UploadRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class UploadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: UploadRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        // Получаем данные, которые передали при запуске задачи
        val candidateId = inputData.getString("candidateId") ?: return Result.failure()
        val vacancyId = inputData.getString("vacancyId") ?: return Result.failure()
        val consent = inputData.getBoolean("consent", false)
        val fileUriString = inputData.getString("fileUri") ?: return Result.failure()
        val fileUri = Uri.parse(fileUriString)

        return try {
            val result = repository.uploadRecording(candidateId, vacancyId, consent, fileUri)
            if (result.isSuccess) {
                Result.success()
            } else {
                // Если сервер вернул 502 или 401, повторять смысла нет (это ошибка логики/ключа)
                // Но если это сетевая ошибка, WorkManager повторит попытку
                Result.retry()
            }
        } catch (e: Exception) {
            Result.retry() // Повторяем при любой сетевой ошибке
        }
    }
}