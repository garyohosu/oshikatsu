package com.oshikatsu.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.oshikatsu.app.data.db.AppDatabase
import com.oshikatsu.app.data.repository.AnniversaryRepository
import com.oshikatsu.app.data.repository.DiaryRepository
import com.oshikatsu.app.data.repository.OshiRepository
import com.oshikatsu.app.ui.anniversary.AnniversaryListScreen
import com.oshikatsu.app.ui.diary.DiaryEditScreen
import com.oshikatsu.app.ui.diary.DiaryListScreen
import com.oshikatsu.app.ui.home.HomeScreen
import com.oshikatsu.app.ui.oshi.OshiListScreen
import com.oshikatsu.app.ui.oshi.OshiRegistrationScreen
import com.oshikatsu.app.ui.sharecard.ShareCardScreen

@Composable
fun MainNavigation() {
    val context = LocalContext.current
    val db = AppDatabase.get(context)
    val oshiRepo = OshiRepository(db.oshiDao())
    val anniversaryRepo = AnniversaryRepository(db.anniversaryDao())
    val diaryRepo = DiaryRepository(db.diaryDao())

    val backStack = rememberNavBackStack(Home)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                HomeScreen(
                    oshiRepo = oshiRepo,
                    anniversaryRepo = anniversaryRepo,
                    onNavigateToOshiList = { backStack.add(OshiList) },
                    onNavigateToChat = {},
                    onNavigateToDiary = { id -> backStack.add(DiaryList(id)) },
                    onNavigateToShareCard = { id -> backStack.add(ShareCard(id)) },
                    onNavigateToAnniversary = { id -> backStack.add(AnniversaryList(id)) },
                )
            }
            entry<OshiList> {
                OshiListScreen(
                    oshiRepo = oshiRepo,
                    onBack = { backStack.removeLastOrNull() },
                    onAddOshi = { backStack.add(OshiRegistration()) },
                    onEditOshi = { id -> backStack.add(OshiRegistration(oshiId = id)) },
                )
            }
            entry<OshiRegistration> { key ->
                OshiRegistrationScreen(
                    oshiId = key.oshiId,
                    oshiRepo = oshiRepo,
                    anniversaryRepo = anniversaryRepo,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = {
                        backStack.removeLastOrNull()
                        if (backStack.isEmpty()) backStack.add(Home)
                    },
                )
            }
            entry<AnniversaryList> { key ->
                AnniversaryListScreen(
                    oshiId = key.oshiId,
                    oshiRepo = oshiRepo,
                    anniversaryRepo = anniversaryRepo,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
            entry<DiaryList> { key ->
                DiaryListScreen(
                    oshiId = key.oshiId,
                    oshiRepo = oshiRepo,
                    diaryRepo = diaryRepo,
                    onBack = { backStack.removeLastOrNull() },
                    onAddDiary = { backStack.add(DiaryEdit(oshiId = key.oshiId)) },
                    onEditDiary = { dId -> backStack.add(DiaryEdit(oshiId = key.oshiId, diaryId = dId)) },
                )
            }
            entry<DiaryEdit> { key ->
                DiaryEditScreen(
                    oshiId = key.oshiId,
                    diaryId = key.diaryId,
                    diaryRepo = diaryRepo,
                    onBack = { backStack.removeLastOrNull() },
                    onSaved = { backStack.removeLastOrNull() },
                )
            }
            entry<ShareCard> { key ->
                ShareCardScreen(
                    oshiId = key.oshiId,
                    oshiRepo = oshiRepo,
                    anniversaryRepo = anniversaryRepo,
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        }
    )
}
