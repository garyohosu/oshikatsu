package com.oshikatsu.app.ui.oshi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Oshi
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OshiListViewModel(private val oshiRepo: OshiRepository) : ViewModel() {
    val oshiList: StateFlow<List<Oshi>> = oshiRepo.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun delete(oshi: Oshi) {
        viewModelScope.launch { oshiRepo.delete(oshi) }
    }
}
