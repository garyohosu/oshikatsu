package com.oshikatsu.app.ui.sharecard

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import com.oshikatsu.app.ui.common.toComposeColor
import java.io.File
import java.io.FileOutputStream

val CARD_TEMPLATES = listOf("シンプル", "キラキラ", "韓国風", "アニメ風", "ダーク")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardScreen(
    oshiId: String,
    oshiRepo: OshiRepository,
    anniversaryRepo: AnniversaryRepository,
    onBack: () -> Unit,
    vm: ShareCardViewModel = viewModel { ShareCardViewModel(oshiId, oshiRepo, anniversaryRepo) },
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var showCopyrightDialog by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("共有カードを作成") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る") }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Template selector
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                itemsIndexed(CARD_TEMPLATES) { index, template ->
                    FilterChip(
                        selected = state.selectedTemplate == index,
                        onClick = { vm.selectTemplate(index) },
                        label = { Text(template) },
                    )
                }
            }

            // Card preview
            state.oshi?.let { oshi ->
                val themeColor = oshi.themeColor.toComposeColor()
                val bgColor = when (state.selectedTemplate) {
                    4 -> Color(0xFF1A1A2E)
                    else -> themeColor.copy(alpha = 0.15f)
                }
                val textColor = when (state.selectedTemplate) {
                    4 -> Color.White
                    else -> Color(0xFF333333)
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (state.selectedTemplate == 1) {
                            Text("✨", fontSize = 24.sp)
                        }

                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(themeColor.copy(alpha = 0.2f))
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
                                Text(oshi.name.take(1), color = themeColor, fontWeight = FontWeight.Bold, fontSize = 28.sp)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Text(oshi.name, style = MaterialTheme.typography.titleLarge, color = textColor, fontWeight = FontWeight.Bold)

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "推し始めて",
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor.copy(alpha = 0.7f),
                        )
                        Text(
                            "今日で ${state.elapsedDays} 日目",
                            style = MaterialTheme.typography.headlineMedium,
                            color = themeColor,
                            fontWeight = FontWeight.ExtraBold,
                        )

                        state.nextAnniversaryTitle?.let { title ->
                            Spacer(Modifier.height(8.dp))
                            Text(
                                title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = textColor.copy(alpha = 0.7f),
                                textAlign = TextAlign.Center,
                            )
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            "推しとき",
                            style = MaterialTheme.typography.labelSmall,
                            color = textColor.copy(alpha = 0.4f),
                        )

                        if (state.selectedTemplate == 1) {
                            Text("✨", fontSize = 24.sp)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            pendingAction = { saveCardToGallery(context, oshi.name, state.elapsedDays, themeColor) }
                            showCopyrightDialog = true
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("保存")
                    }
                    Button(
                        onClick = {
                            pendingAction = { shareCard(context, oshi.name, state.elapsedDays, themeColor) }
                            showCopyrightDialog = true
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("共有")
                    }
                }
            }
        }
    }

    if (showCopyrightDialog) {
        AlertDialog(
            onDismissRequest = { showCopyrightDialog = false; pendingAction = null },
            title = { Text("著作権に関するご注意") },
            text = { Text("登録した画像について、SNS投稿に必要な権利をお持ちであることをご確認の上、投稿してください。アプリは投稿内容に関して責任を負いません。") },
            confirmButton = {
                TextButton(onClick = {
                    pendingAction?.invoke()
                    showCopyrightDialog = false
                    pendingAction = null
                }) { Text("確認しました") }
            },
            dismissButton = {
                TextButton(onClick = { showCopyrightDialog = false; pendingAction = null }) { Text("キャンセル") }
            },
        )
    }
}

private fun saveCardToGallery(context: Context, oshiName: String, days: Long, themeColor: Color) {
    val bitmap = createCardBitmap(oshiName, days, themeColor)
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, "oshikatsu_${oshiName}_${days}days.png")
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
    resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
    }
}

private fun shareCard(context: Context, oshiName: String, days: Long, themeColor: Color) {
    val bitmap = createCardBitmap(oshiName, days, themeColor)
    val file = File(context.cacheDir, "share_card.png")
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "${oshiName}を推し始めて今日で${days}日目！ #推しとき")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "カードを共有"))
}

private fun createCardBitmap(oshiName: String, days: Long, themeColor: Color): Bitmap {
    val size = 800
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

    paint.color = themeColor.copy(alpha = 0.15f).toArgb()
    canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), paint)

    paint.color = themeColor.toArgb()
    paint.textAlign = android.graphics.Paint.Align.CENTER
    paint.textSize = 48f
    canvas.drawText("推し始めて今日で", size / 2f, size / 2f - 60f, paint)

    paint.textSize = 96f
    paint.isFakeBoldText = true
    canvas.drawText("${days}日目", size / 2f, size / 2f + 40f, paint)

    paint.color = android.graphics.Color.BLACK
    paint.alpha = 150
    paint.textSize = 36f
    paint.isFakeBoldText = false
    canvas.drawText(oshiName, size / 2f, size / 2f - 120f, paint)

    paint.textSize = 24f
    paint.alpha = 100
    canvas.drawText("推しとき", size / 2f, size - 40f, paint)

    return bitmap
}
