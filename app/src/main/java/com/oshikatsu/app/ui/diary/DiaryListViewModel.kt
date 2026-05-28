package com.oshikatsu.app.ui.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Diary
import com.oshikatsu.app.data.model.tagList
import com.oshikatsu.app.data.repository.DiaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DiaryListState(
    val oshiName: String? = null,
    val allDiaries: List<Diary> = emptyList(),
    val selectedTag: String? = null,
) {
    val filteredDiaries: List<Diary>
        get() = if (selectedTag == null) allDiaries
        else allDiaries.filter { it.tagList().contains(selectedTag) }
}

class DiaryListViewModel(
    private val oshiId: String,
    private val oshiRepo: OshiRepository,
    private val diaryRepo: DiaryRepository,
) : ViewModel() {

    private val _selectedTag = MutableStateFlow<String?>(null)

    val state: StateFlow<DiaryListState> = combine(
        oshiRepo.getAll(),
        diaryRepo.getByOshi(oshiId),
        _selectedTag,
    ) { oshiList, diaries, tag ->
        DiaryListState(
            oshiName = oshiList.firstOrNull { it.id == oshiId }?.name,
            allDiaries = diaries,
            selectedTag = tag,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiaryListState())

    fun selectTag(tag: String?) { _selectedTag.value = tag }

    fun delete(diary: Diary) {
        viewModelScope.launch { diaryRepo.delete(diary) }
    }
}
