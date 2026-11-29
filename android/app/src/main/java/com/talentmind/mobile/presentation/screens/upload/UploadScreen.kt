package com.talentmind.mobile.presentation.screens.upload

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    viewModel: UploadViewModel = hiltViewModel(),
    onUploadSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var candidateId by remember { mutableStateOf("") }
    var vacancyId by remember { mutableStateOf("") }
    var consent by remember { mutableStateOf(false) }

    // Лаунчер для выбора файла
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedFileUri = uri
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onUploadSuccess()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Новая запись") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Выбор кандидата
            OutlinedTextField(
                value = candidateId,
                onValueChange = { candidateId = it },
                label = { Text("ID Кандидата (напр. cand_1042)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Выбор вакансии
            OutlinedTextField(
                value = vacancyId,
                onValueChange = { vacancyId = it },
                label = { Text("ID Вакансии (напр. sales-manager)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка выбора файла
            Button(
                onClick = { filePickerLauncher.launch("audio/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (selectedFileUri == null) "Выбрать аудиофайл" else "Файл выбран ✓")
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Чекбокс согласия
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Checkbox(
                    checked = consent,
                    onCheckedChange = { consent = it }
                )
                Text("Кандидат дал согласие на анализ записи")
            }
            Spacer(modifier = Modifier.height(24.dp))

            // Кнопка отправки в очередь
            Button(
                onClick = {
                    selectedFileUri?.let {
                        viewModel.enqueueUpload(candidateId, vacancyId, consent, it)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedFileUri != null
            ) {
                Text("Отправить в очередь")
            }

            uiState.error?.let {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}