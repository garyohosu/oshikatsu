package com.oshikatsu.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "diary")
data class Diary(
    @PrimaryKey val id: String,
    val oshiId: String,
    val date: LocalDate,
    val title: String,
    val content: String,
    val imageUri: String? = null,
    val tags: String = "",  // comma-separated
    val aiReferenceEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

val MOOD_TAGS = listOf("最高", "尊い", "泣いた", "笑った", "沼った", "散財した")

fun Diary.tagList(): List<String> = if (tags.isBlank()) emptyList() else tags.split(",")
fun List<String>.toTagString(): String = joinToString(",")
