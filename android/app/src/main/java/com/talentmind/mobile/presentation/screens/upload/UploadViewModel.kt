package com.talentmind.mobile.presentation.screens.upload

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.talentmind.mobile.data.worker.UploadWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

data class UploadUiState(
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel // <-- Обязательно должно быть
class UploadViewModel @Inject constructor( // <-- И это тоже
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadUiState())
    val uiState: StateFlow<UploadUiState> = _uiState

    fun enqueueUpload(candidateId: String, vacancyId: String, consent: Boolean, uri: Uri) {
        if (candidateId.isBlank() || vacancyId.isBlank()) {
            _uiState.value = UploadUiState(error = "Выберите кандидата и вакансию")
            return
        }
        if (!consent) {
            _uiState.value = UploadUiState(error = "Необходимо согласие кандидата")
            return
        }

        val data = Data.Builder()
            .putString("candidateId", candidateId)
            .putString("vacancyId", vacancyId)
            .putBoolean("consent", consent)
            .putString("fileUri", uri.toString())
            .build()

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val uploadRequest = OneTimeWorkRequestBuilder<UploadWorker>()
            .setInputData(data)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(context).enqueue(uploadRequest)

        _uiState.value = UploadUiState(isSuccess = true)
    }
}