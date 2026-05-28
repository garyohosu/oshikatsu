package com.oshikatsu.app.ui.diary

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.model.MOOD_TAGS
import com.oshikatsu.app.data.repository.DiaryRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEditScreen(
    oshiId: String,
    diaryId: String?,
    diaryRepo: DiaryRepository,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: DiaryEditViewModel = viewModel { DiaryEditViewModel(oshiId, diaryId, diaryRepo) },
) {
    val state by vm.state.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { vm.setImageUri(it.toString()) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (diaryId == null) "日記を書く" else "日記を編集する") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る") }
                },
                actions = {
                    TextButton(
                        onClick = { vm.save(onSaved) },
                        enabled = state.title.isNotBlank(),
                    ) { Text("保存") }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Date picker
            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(state.date.toString())
            }

            Spacer(Modifier.height(8.dp))

            // Title
            OutlinedTextField(
                value = state.title,
                onValueChange = vm::setTitle,
                label = { Text("タイトル *") },
                modifier = Modifier.fillMaxWidth(),
                isError = state.showErrors && state.title.isBlank(),
            )

            Spacer(Modifier.height(8.dp))

            // Content
            OutlinedTextField(
                value = state.content,
                onValueChange = vm::setContent,
                label = { Text("本文") },
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                maxLines = 20,
            )

            Spacer(Modifier.height(12.dp))

            // Image
            OutlinedButton(
                onClick = { imagePicker.launch("image/*") },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Default.AddAPhoto, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (state.imageUri != null) "画像を変更" else "写真を追加")
            }

            state.imageUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            // Mood tags
            Text("気分タグ", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MOOD_TAGS.chunked(3).forEach { chunk ->
                    Column(modifier = Modifier.weight(1f)) {
                        chunk.forEach { tag ->
                            FilterChip(
                                selected = state.selectedTags.contains(tag),
                                onClick = { vm.toggleTag(tag) },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // AI reference
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("AIチャットで参照を許可", style = MaterialTheme.typography.bodyMedium)
                    Text("この日記の内容をAIとの会話に反映します", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
                Switch(checked = state.aiReferenceEnabled, onCheckedChange = vm::setAiReference)
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = (state.date.toEpochDay() + 719528) * 86400000
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        vm.setDate(java.time.LocalDate.ofEpochDay(millis / 86400000 - 719528))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("キャンセル") } },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
