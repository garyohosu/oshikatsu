package com.oshikatsu.app.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Diary
import com.oshikatsu.app.data.model.tagList
import com.oshikatsu.app.data.model.toTagString
import com.oshikatsu.app.data.repository.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class DiaryEditState(
    val title: String = "",
    val content: String = "",
    val date: LocalDate = LocalDate.now(),
    val imageUri: String? = null,
    val selectedTags: List<String> = emptyList(),
    val aiReferenceEnabled: Boolean = true,
    val showErrors: Boolean = false,
)

class DiaryEditViewModel(
    private val oshiId: String,
    private val diaryId: String?,
    private val diaryRepo: DiaryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(DiaryEditState())
    val state: StateFlow<DiaryEditState> = _state

    init {
        if (diaryId != null) {
            viewModelScope.launch {
                diaryRepo.getById(diaryId)?.let { diary ->
                    _state.value = DiaryEditState(
                        title = diary.title,
                        content = diary.content,
                        date = diary.date,
                        imageUri = diary.imageUri,
                        selectedTags = diary.tagList(),
                        aiReferenceEnabled = diary.aiReferenceEnabled,
                    )
                }
            }
        }
    }

    fun setTitle(v: String) { _state.value = _state.value.copy(title = v) }
    fun setContent(v: String) { _state.value = _state.value.copy(content = v) }
    fun setDate(v: LocalDate) { _state.value = _state.value.copy(date = v) }
    fun setImageUri(v: String) { _state.value = _state.value.copy(imageUri = v) }
    fun setAiReference(v: Boolean) { _state.value = _state.value.copy(aiReferenceEnabled = v) }
    fun toggleTag(tag: String) {
        val current = _state.value.selectedTags.toMutableList()
        if (current.contains(tag)) current.remove(tag) else current.add(tag)
        _state.value = _state.value.copy(selectedTags = current)
    }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.value = s.copy(showErrors = true)
            return
        }
        viewModelScope.launch {
            val diary = Diary(
                id = diaryId ?: UUID.randomUUID().toString(),
                oshiId = oshiId,
                date = s.date,
                title = s.title,
                content = s.content,
                imageUri = s.imageUri,
                tags = s.selectedTags.toTagString(),
                aiReferenceEnabled = s.aiReferenceEnabled,
            )
            if (diaryId == null) diaryRepo.save(diary) else diaryRepo.update(diary)
            onSaved()
        }
    }
}
