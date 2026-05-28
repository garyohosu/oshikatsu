package com.oshikatsu.app.ui.oshi

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import com.oshikatsu.app.ui.common.DEFAULT_THEME_COLORS
import com.oshikatsu.app.ui.common.toComposeColor

val OSHI_CATEGORIES = listOf("アイドル", "アニメ・漫画", "ゲーム", "俳優・声優", "配信者", "オリジナル", "その他")
val PERSONALITY_TYPES = listOf("優しい", "クール", "元気", "ツンデレ", "お姉さん・お兄さん", "幼なじみ風", "自由入力")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OshiRegistrationScreen(
    oshiId: String?,
    oshiRepo: OshiRepository,
    anniversaryRepo: AnniversaryRepository,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: OshiRegistrationViewModel = viewModel { OshiRegistrationViewModel(oshiId, oshiRepo, anniversaryRepo) },
) {
    val state by vm.state.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let { vm.setImageUri(it.toString()) }
    }
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showPersonalityMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (oshiId == null) "推しを登録する" else "推しを編集する") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "戻る")
                    }
                },
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // Image picker
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable { imagePicker.launch("image/*") },
                contentAlignment = Alignment.Center,
            ) {
                if (state.imageUri != null) {
                    AsyncImage(
                        model = state.imageUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(Icons.Default.AddAPhoto, contentDescription = "画像を選択", modifier = Modifier.size(32.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Name
            OutlinedTextField(
                value = state.name,
                onValueChange = vm::setName,
                label = { Text("推しの名前 *") },
                modifier = Modifier.fillMaxWidth(),
                isError = state.showErrors && state.name.isBlank(),
                supportingText = { if (state.showErrors && state.name.isBlank()) Text("名前を入力してください") },
            )

            Spacer(Modifier.height(12.dp))

            // Category
            ExposedDropdownMenuBox(
                expanded = showCategoryMenu,
                onExpandedChange = { showCategoryMenu = it },
            ) {
                OutlinedTextField(
                    value = state.category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("カテゴリ *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                )
                ExposedDropdownMenu(expanded = showCategoryMenu, onDismissRequest = { showCategoryMenu = false }) {
                    OSHI_CATEGORIES.forEach { cat ->
                        DropdownMenuItem(text = { Text(cat) }, onClick = { vm.setCategory(cat); showCategoryMenu = false })
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Start date
            OutlinedTextField(
                value = state.startDate?.toString() ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("推し始めた日 *") },
                modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = if (state.showErrors && state.startDate == null)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                supportingText = { if (state.showErrors && state.startDate == null) Text("日付を選択してください") },
            )

            Spacer(Modifier.height(12.dp))

            // Nickname
            OutlinedTextField(
                value = state.nickname,
                onValueChange = vm::setNickname,
                label = { Text("あなたの呼ばれたい名前") },
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(12.dp))

            // Personality
            ExposedDropdownMenuBox(
                expanded = showPersonalityMenu,
                onExpandedChange = { showPersonalityMenu = it },
            ) {
                OutlinedTextField(
                    value = state.personalityType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("話し方イメージ") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showPersonalityMenu) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                )
                ExposedDropdownMenu(expanded = showPersonalityMenu, onDismissRequest = { showPersonalityMenu = false }) {
                    PERSONALITY_TYPES.forEach { p ->
                        DropdownMenuItem(text = { Text(p) }, onClick = { vm.setPersonalityType(p); showPersonalityMenu = false })
                    }
                }
            }

            // Theme color picker
            Spacer(Modifier.height(16.dp))
            Text("テーマカラー", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DEFAULT_THEME_COLORS.forEach { colorLong ->
                    val color = colorLong.toComposeColor()
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (state.themeColor == colorLong) 3.dp else 0.dp,
                                color = Color.Black.copy(alpha = 0.4f),
                                shape = CircleShape,
                            )
                            .clickable { vm.setThemeColor(colorLong) },
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Save button
            Button(
                onClick = {
                    vm.save(onSaved)
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (oshiId == null) "登録する" else "保存する")
            }

            // Disclaimer
            Spacer(Modifier.height(12.dp))
            Text(
                text = "実在する人物や既存作品のキャラクターを登録する場合、生成される会話はファン向け演出であり、本人・公式とは無関係です。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            )

            Spacer(Modifier.height(32.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.startDate
                ?.toEpochDay()
                ?.let { (it + 719528) * 86400000 }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val days = millis / 86400000 - 719528
                        vm.setStartDate(java.time.LocalDate.ofEpochDay(days))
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
