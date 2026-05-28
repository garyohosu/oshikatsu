package com.oshikatsu.app

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Home : NavKey
@Serializable data object OshiList : NavKey
@Serializable data class OshiRegistration(val oshiId: String? = null) : NavKey
@Serializable data class AnniversaryList(val oshiId: String) : NavKey
@Serializable data class DiaryList(val oshiId: String) : NavKey
@Serializable data class DiaryEdit(val oshiId: String, val diaryId: String? = null) : NavKey
@Serializable data class ShareCard(val oshiId: String) : NavKey
