package com.oshikatsu.app.ui.oshi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.model.Oshi
import com.oshikatsu.app.data.repository.OshiRepository
import com.oshikatsu.app.ui.common.toComposeColor
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OshiListScreen(
    oshiRepo: OshiRepository,
    onBack: () -> Unit,
    onAddOshi: () -> Unit,
    onEditOshi: (String) -> Unit,
    vm: OshiListViewModel = viewModel { OshiListViewModel(oshiRepo) },
) {
    val oshiList by vm.oshiList.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<Oshi?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("推し一覧") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddOshi) {
                Icon(Icons.Default.Add, contentDescription = "推しを追加")
            }
        }
    ) { padding ->
        if (oshiList.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("まだ推しが登録されていません", style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onAddOshi) { Text("推しを登録する") }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(oshiList, key = { it.id }) { oshi ->
                    OshiListItem(
                        oshi = oshi,
                        onEdit = { onEditOshi(oshi.id) },
                        onDelete = { deleteTarget = oshi },
                    )
                }
            }
        }
    }

    deleteTarget?.let { oshi ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("${oshi.name}を削除しますか？") },
            text = { Text("記念日・日記・チャット履歴も削除されます。この操作は元に戻せません。") },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(oshi)
                    deleteTarget = null
                }) { Text("削除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("キャンセル") }
            },
        )
    }
}

@Composable
private fun OshiListItem(
    oshi: Oshi,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val themeColor = oshi.themeColor.toComposeColor()
    val elapsed = ChronoUnit.DAYS.between(oshi.startDate, LocalDate.now())

    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(themeColor.copy(alpha = 0.15f))
                    .border(2.dp, themeColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (oshi.imageUri != null) {
                    AsyncImage(
                        model = oshi.imageUri,
                        contentDescription = oshi.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(oshi.name.take(1), color = themeColor, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(oshi.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${elapsed}日目 ・ ${oshi.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "編集", tint = themeColor)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "削除", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
