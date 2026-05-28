package com.oshikatsu.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oshikatsu.app.data.model.Anniversary
import com.oshikatsu.app.data.model.Oshi
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class HomeUiState(
    val oshiList: List<Oshi> = emptyList(),
    val selectedOshi: Oshi? = null,
    val elapsedDays: Long = 0,
    val nextAnniversary: Anniversary? = null,
    val dailyMessage: String = "",
)

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val oshiRepo: OshiRepository,
    private val anniversaryRepo: AnniversaryRepository,
) : ViewModel() {

    private val _selectedOshiId = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HomeUiState> = oshiRepo.getAll()
        .flatMapLatest { list ->
            val oshi = list.firstOrNull { it.id == _selectedOshiId.value } ?: list.firstOrNull()
            if (oshi == null) {
                flowOf(HomeUiState(oshiList = list))
            } else {
                _selectedOshiId.value = oshi.id
                anniversaryRepo.getByOshi(oshi.id).map { anniversaries ->
                    val today = LocalDate.now()
                    val elapsed = ChronoUnit.DAYS.between(oshi.startDate, today)
                    val next = anniversaries
                        .filter { it.date >= today }
                        .minByOrNull { it.date }
                    HomeUiState(
                        oshiList = list,
                        selectedOshi = oshi,
                        elapsedDays = elapsed,
                        nextAnniversary = next,
                        dailyMessage = buildDailyMessage(oshi, elapsed, next, today),
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    fun selectOshi(oshiId: String) {
        _selectedOshiId.value = oshiId
    }

    private fun buildDailyMessage(
        oshi: Oshi,
        elapsed: Long,
        next: Anniversary?,
        today: LocalDate,
    ): String {
        if (next != null) {
            val daysUntil = ChronoUnit.DAYS.between(today, next.date)
            if (daysUntil == 0L) return "今日で${next.title}！一緒にお祝いしよう🎉"
            if (daysUntil <= 7L) return "あと${daysUntil}日で${next.title}だよ。楽しみにしててね"
        }
        return when (oshi.personalityType) {
            "クール" -> "今日で${elapsed}日目。…ちゃんと来たんだね"
            "元気" -> "今日も会えて嬉しい！もう${elapsed}日も一緒だね！"
            "ツンデレ" -> "別に…${elapsed}日も一緒にいてくれてるなんて思ってないから"
            "お姉さん・お兄さん" -> "今日もお疲れさま。${elapsed}日間、いつもありがとうね"
            "幼なじみ風" -> "ねえ、もう${elapsed}日だよ？早いよね〜"
            else -> "今日もちゃんと頑張ってる？無理しすぎないでね"
        }
    }
}
