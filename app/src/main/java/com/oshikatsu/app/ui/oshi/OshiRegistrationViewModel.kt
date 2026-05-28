package com.oshikatsu.app.ui.oshi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Oshi
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID

data class OshiRegistrationState(
    val name: String = "",
    val category: String = "アイドル",
    val startDate: LocalDate? = null,
    val nickname: String = "あなた",
    val personalityType: String = "優しい",
    val personalityNote: String = "",
    val themeColor: Long = 0xFFE91E63L,
    val imageUri: String? = null,
    val showErrors: Boolean = false,
)

class OshiRegistrationViewModel(
    private val oshiId: String?,
    private val oshiRepo: OshiRepository,
    private val anniversaryRepo: AnniversaryRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OshiRegistrationState())
    val state: StateFlow<OshiRegistrationState> = _state

    init {
        if (oshiId != null) {
            viewModelScope.launch {
                oshiRepo.getById(oshiId)?.let { oshi ->
                    _state.value = OshiRegistrationState(
                        name = oshi.name,
                        category = oshi.category,
                        startDate = oshi.startDate,
                        nickname = oshi.nickname,
                        personalityType = oshi.personalityType,
                        personalityNote = oshi.personalityNote,
                        themeColor = oshi.themeColor,
                        imageUri = oshi.imageUri,
                    )
                }
            }
        }
    }

    fun setName(v: String) { _state.value = _state.value.copy(name = v) }
    fun setCategory(v: String) { _state.value = _state.value.copy(category = v) }
    fun setStartDate(v: LocalDate) { _state.value = _state.value.copy(startDate = v) }
    fun setNickname(v: String) { _state.value = _state.value.copy(nickname = v) }
    fun setPersonalityType(v: String) { _state.value = _state.value.copy(personalityType = v) }
    fun setThemeColor(v: Long) { _state.value = _state.value.copy(themeColor = v) }
    fun setImageUri(v: String) { _state.value = _state.value.copy(imageUri = v) }

    fun save(onSaved: () -> Unit) {
        val s = _state.value
        if (s.name.isBlank() || s.startDate == null) {
            _state.value = s.copy(showErrors = true)
            return
        }
        viewModelScope.launch {
            val id = oshiId ?: UUID.randomUUID().toString()
            val oshi = Oshi(
                id = id,
                name = s.name,
                category = s.category,
                startDate = s.startDate,
                nickname = s.nickname,
                personalityType = s.personalityType,
                personalityNote = s.personalityNote,
                themeColor = s.themeColor,
                imageUri = s.imageUri,
            )
            oshiRepo.save(oshi)
            anniversaryRepo.regenerateAutoAnniversaries(id, s.startDate)
            onSaved()
        }
    }
}
