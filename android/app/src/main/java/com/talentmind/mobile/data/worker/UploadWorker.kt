package com.talentmind.mobile.data.worker

import android.content.Context
import android.net.Uri
import android.util.Log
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
        Log.d("UploadWorker", "🚀 Воркер запущен!")

        val candidateId = inputData.getString("candidateId") ?: return Result.failure()
        val vacancyId = inputData.getString("vacancyId") ?: return Result.failure()
        val consent = inputData.getBoolean("consent", false)
        val fileUriString = inputData.getString("fileUri") ?: return Result.failure()
        val fileUri = Uri.parse(fileUriString)

        return try {
            val result = repository.uploadRecording(candidateId, vacancyId, consent, fileUri)
            if (result.isSuccess) {
                Log.d("UploadWorker", "✅ Успешно загружено!")
                Result.success()
            } else {
                Log.e("UploadWorker", "❌ Ошибка (502/401), повторять нет смысла: ${result.exceptionOrNull()?.message}")
                // Если сервер вернул 502 (ошибка API TalentMind) - ставим failure, чтобы не спамить запросами
                Result.failure()
            }
        } catch (e: Exception) {
            Log.e("UploadWorker", "❌ Критическая ошибка (сеть): ${e.message}", e)
            // Если это реальная сетевая ошибка (пропал интернет) - WorkManager сам сделает retry
            Result.retry()
        }
    }
}