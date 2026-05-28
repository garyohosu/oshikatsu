package com.oshikatsu.app.ui.anniversary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Anniversary
import com.oshikatsu.app.data.model.AnniversaryType
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class AnniversaryListState(
    val oshiName: String? = null,
    val anniversaries: List<Anniversary> = emptyList(),
)

class AnniversaryListViewModel(
    private val oshiId: String,
    private val oshiRepo: OshiRepository,
    private val anniversaryRepo: AnniversaryRepository,
) : ViewModel() {

    val state: StateFlow<AnniversaryListState> = combine(
        oshiRepo.getAll(),
        anniversaryRepo.getByOshi(oshiId),
    ) { oshiList, anniversaries ->
        AnniversaryListState(
            oshiName = oshiList.firstOrNull { it.id == oshiId }?.name,
            anniversaries = anniversaries,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnniversaryListState())

    fun delete(ann: Anniversary) {
        viewModelScope.launch { anniversaryRepo.delete(ann) }
    }

    fun toggleNotification(ann: Anniversary) {
        viewModelScope.launch {
            anniversaryRepo.setNotification(ann.id, !ann.notificationEnabled)
        }
    }

    fun addUserAnniversary(title: String, date: LocalDate) {
        viewModelScope.launch {
            anniversaryRepo.save(
                Anniversary(
                    id = UUID.randomUUID().toString(),
                    oshiId = oshiId,
                    title = title,
                    date = date,
                    type = AnniversaryType.USER,
                )
            )
        }
    }
}
