package com.oshikatsu.app.ui.diary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.model.Diary
import com.oshikatsu.app.data.model.MOOD_TAGS
import com.oshikatsu.app.data.model.tagList
import com.oshikatsu.app.data.repository.DiaryRepository
import com.oshikatsu.app.data.repository.OshiRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryListScreen(
    oshiId: String,
    oshiRepo: OshiRepository,
    diaryRepo: DiaryRepository,
    onBack: () -> Unit,
    onAddDiary: () -> Unit,
    onEditDiary: (String) -> Unit,
    vm: DiaryListViewModel = viewModel { DiaryListViewModel(oshiId, oshiRepo, diaryRepo) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<Diary?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.oshiName?.let { "「${it}」の日記" } ?: "思い出日記") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddDiary) {
                Icon(Icons.Default.Add, contentDescription = "日記を追加")
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Tag filter
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = state.selectedTag == null,
                        onClick = { vm.selectTag(null) },
                        label = { Text("すべて") },
                    )
                }
                items(MOOD_TAGS) { tag ->
                    FilterChip(
                        selected = state.selectedTag == tag,
                        onClick = { vm.selectTag(if (state.selectedTag == tag) null else tag) },
                        label = { Text(tag) },
                    )
                }
            }

            if (state.filteredDiaries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("最初の思い出を記録しよう！", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onAddDiary) { Text("日記を書く") }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.filteredDiaries, key = { it.id }) { diary ->
                        DiaryItem(
                            diary = diary,
                            onEdit = { onEditDiary(diary.id) },
                            onDelete = { deleteTarget = diary },
                        )
                    }
                }
            }
        }
    }

    deleteTarget?.let { diary ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("日記を削除しますか？") },
            text = { Text("「${diary.title}」を削除します。この操作は元に戻せません。") },
            confirmButton = {
                TextButton(onClick = { vm.delete(diary); deleteTarget = null }) {
                    Text("削除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("キャンセル") } },
        )
    }
}

@Composable
private fun DiaryItem(diary: Diary, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 2.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(diary.title, style = MaterialTheme.typography.titleLarge)
                    Text(diary.date.toString(), style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
                IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "編集") }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "削除", tint = MaterialTheme.colorScheme.error)
                }
            }

            if (diary.content.isNotBlank()) {
                Text(
                    text = diary.content.take(100) + if (diary.content.length > 100) "…" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            diary.imageUri?.let { uri ->
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                )
            }

            val tags = diary.tagList()
            if (tags.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    tags.forEach { tag ->
                        AssistChip(onClick = {}, label = { Text(tag, style = MaterialTheme.typography.labelSmall) })
                    }
                }
            }
        }
    }
}
