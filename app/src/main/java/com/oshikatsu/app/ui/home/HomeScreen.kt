package com.oshikatsu.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import com.oshikatsu.app.ui.common.toComposeColor
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun HomeScreen(
    oshiRepo: OshiRepository,
    anniversaryRepo: AnniversaryRepository,
    onNavigateToOshiList: () -> Unit,
    onNavigateToChat: (String) -> Unit,
    onNavigateToDiary: (String) -> Unit,
    onNavigateToShareCard: (String) -> Unit,
    onNavigateToAnniversary: (String) -> Unit,
    vm: HomeViewModel = viewModel { HomeViewModel(oshiRepo, anniversaryRepo) },
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val oshi = state.selectedOshi

    if (oshi == null) {
        EmptyHomeContent(onNavigateToOshiList)
        return
    }

    val themeColor = oshi.themeColor.toComposeColor()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("推しとき", style = MaterialTheme.typography.titleLarge, color = themeColor)
            IconButton(onClick = onNavigateToOshiList) {
                Icon(Icons.Default.People, contentDescription = "推し一覧", tint = themeColor)
            }
        }

        // Oshi switcher (multi-oshi)
        if (state.oshiList.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.oshiList) { o ->
                    val isSelected = o.id == oshi.id
                    Text(
                        text = o.name,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) themeColor else Color.Transparent)
                            .border(1.dp, themeColor, RoundedCornerShape(16.dp))
                            .clickable { vm.selectOshi(o.id) }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        color = if (isSelected) Color.White else themeColor,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        Spacer(Modifier.height(16.dp))

        // Oshi image
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(themeColor.copy(alpha = 0.15f))
                .border(3.dp, themeColor, CircleShape),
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
                Text(
                    text = oshi.name.take(1),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = themeColor,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Oshi name
        Text(oshi.name, style = MaterialTheme.typography.titleLarge)

        Spacer(Modifier.height(8.dp))

        // Elapsed days
        Text(
            text = "推し始めて今日で",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        )
        Text(
            text = "${state.elapsedDays}日目",
            style = MaterialTheme.typography.headlineLarge,
            color = themeColor,
            fontWeight = FontWeight.ExtraBold,
        )

        Spacer(Modifier.height(4.dp))

        // Next anniversary
        state.nextAnniversary?.let { ann ->
            val today = LocalDate.now()
            val daysUntil = ChronoUnit.DAYS.between(today, ann.date)
            Surface(
                color = themeColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clickable { onNavigateToAnniversary(oshi.id) }
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = if (daysUntil == 0L) "🎉 今日は${ann.title}！"
                    else "次の記念日まであと${daysUntil}日（${ann.title}）",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = themeColor,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Daily message bubble
        if (state.dailyMessage.isNotBlank()) {
            Surface(
                color = themeColor.copy(alpha = 0.08f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) {
                Text(
                    text = "「${state.dailyMessage}」",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Action buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            HomeActionButton(
                icon = Icons.AutoMirrored.Filled.Chat,
                label = "チャット",
                color = themeColor,
                onClick = { onNavigateToChat(oshi.id) },
            )
            HomeActionButton(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                label = "日記",
                color = themeColor,
                onClick = { onNavigateToDiary(oshi.id) },
            )
            HomeActionButton(
                icon = Icons.Default.Share,
                label = "カード",
                color = themeColor,
                onClick = { onNavigateToShareCard(oshi.id) },
            )
            HomeActionButton(
                icon = Icons.Default.CalendarMonth,
                label = "記念日",
                color = themeColor,
                onClick = { onNavigateToAnniversary(oshi.id) },
            )
        }

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun HomeActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Surface(
            color = color.copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.padding(14.dp).size(26.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@Composable
private fun EmptyHomeContent(onNavigateToOshiList: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("推しを登録して始めよう！", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onNavigateToOshiList) {
                Text("推しを登録する")
            }
        }
    }
}
