package com.oshikatsu.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "oshi")
data class Oshi(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val startDate: LocalDate,
    val birthday: LocalDate? = null,
    val imageUri: String? = null,
    val themeColor: Long = 0xFFE91E63,
    val personalityType: String = "優しい",
    val personalityNote: String = "",
    val nickname: String = "あなた",
    val createdAt: Long = System.currentTimeMillis(),
)
