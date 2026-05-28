package com.oshikatsu.app.ui.anniversary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.oshikatsu.app.data.model.Anniversary
import com.oshikatsu.app.data.model.AnniversaryType
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnniversaryListScreen(
    oshiId: String,
    oshiRepo: OshiRepository,
    anniversaryRepo: AnniversaryRepository,
    onBack: () -> Unit,
    vm: AnniversaryListViewModel = viewModel { AnniversaryListViewModel(oshiId, oshiRepo, anniversaryRepo) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newDate by remember { mutableStateOf<LocalDate?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.oshiName?.let { "「${it}」の記念日" } ?: "記念日") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "記念日を追加")
            }
        },
    ) { padding ->
        val today = LocalDate.now()
        val past = state.anniversaries.filter { it.date < today }.sortedByDescending { it.date }
        val future = state.anniversaries.filter { it.date >= today }.sortedBy { it.date }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (future.isNotEmpty()) {
                item { SectionHeader("これからの記念日") }
                items(future, key = { it.id }) { ann ->
                    AnniversaryItem(
                        ann = ann,
                        today = today,
                        onDelete = if (ann.type == AnniversaryType.USER) ({ vm.delete(ann) }) else null,
                        onToggleNotification = { vm.toggleNotification(ann) },
                    )
                }
            }
            if (past.isNotEmpty()) {
                item { SectionHeader("過去の記念日") }
                items(past, key = { it.id }) { ann ->
                    AnniversaryItem(
                        ann = ann,
                        today = today,
                        onDelete = if (ann.type == AnniversaryType.USER) ({ vm.delete(ann) }) else null,
                        onToggleNotification = { vm.toggleNotification(ann) },
                    )
                }
            }
            if (state.anniversaries.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("記念日がありません", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; newTitle = ""; newDate = null },
            title = { Text("記念日を追加") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("記念日のタイトル") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(newDate?.toString() ?: "日付を選択")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTitle.isNotBlank() && newDate != null) {
                        vm.addUserAnniversary(newTitle, newDate!!)
                        showAddDialog = false; newTitle = ""; newDate = null
                    }
                }) { Text("追加") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("キャンセル") }
            },
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val days = millis / 86400000 - 719528
                        newDate = LocalDate.ofEpochDay(days)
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

@Composable
private fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
private fun AnniversaryItem(
    ann: Anniversary,
    today: LocalDate,
    onDelete: (() -> Unit)?,
    onToggleNotification: () -> Unit,
) {
    val isPast = ann.date < today
    val daysLabel = if (isPast) {
        "${ChronoUnit.DAYS.between(ann.date, today)}日前"
    } else if (ann.date == today) {
        "今日！"
    } else {
        "あと${ChronoUnit.DAYS.between(today, ann.date)}日"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = if (ann.date == today) 4.dp else 1.dp,
        color = if (ann.date == today) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    ann.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = if (isPast) Color.Gray else MaterialTheme.colorScheme.onSurface,
                    ),
                )
                Text(
                    "${ann.date}  $daysLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                )
            }
            Switch(
                checked = ann.notificationEnabled,
                onCheckedChange = { onToggleNotification() },
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            if (onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "削除", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
