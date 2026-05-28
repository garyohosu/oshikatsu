package com.oshikatsu.app.ui.sharecard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Oshi
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ShareCardState(
    val oshi: Oshi? = null,
    val elapsedDays: Long = 0,
    val nextAnniversaryTitle: String? = null,
    val selectedTemplate: Int = 0,
)

class ShareCardViewModel(
    private val oshiId: String,
    private val oshiRepo: OshiRepository,
    private val anniversaryRepo: AnniversaryRepository,
) : ViewModel() {

    private val _selectedTemplate = MutableStateFlow(0)

    val state: StateFlow<ShareCardState> = combine(
        oshiRepo.getAll(),
        anniversaryRepo.getByOshi(oshiId),
        _selectedTemplate,
    ) { oshiList, anniversaries, template ->
        val oshi = oshiList.firstOrNull { it.id == oshiId }
        val today = LocalDate.now()
        val elapsed = oshi?.let { ChronoUnit.DAYS.between(it.startDate, today) } ?: 0L
        val next = anniversaries.filter { it.date == today }.firstOrNull()
            ?: anniversaries.filter { it.date > today }.minByOrNull { it.date }
        ShareCardState(
            oshi = oshi,
            elapsedDays = elapsed,
            nextAnniversaryTitle = next?.title,
            selectedTemplate = template,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShareCardState())

    fun selectTemplate(index: Int) { _selectedTemplate.value = index }
}
