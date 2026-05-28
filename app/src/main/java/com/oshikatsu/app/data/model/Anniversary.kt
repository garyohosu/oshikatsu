package com.oshikatsu.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "anniversary")
data class Anniversary(
    @PrimaryKey val id: String,
    val oshiId: String,
    val title: String,
    val date: LocalDate,
    val type: AnniversaryType = AnniversaryType.AUTO,
    val notificationEnabled: Boolean = true,
)

enum class AnniversaryType { AUTO, USER }
