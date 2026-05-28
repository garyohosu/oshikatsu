package com.oshikatsu.app.data.db

import androidx.room.*
import com.oshikatsu.app.data.model.Diary
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {
    @Query("SELECT * FROM diary WHERE oshiId = :oshiId ORDER BY date DESC, createdAt DESC")
    fun getByOshi(oshiId: String): Flow<List<Diary>>

    @Query("SELECT * FROM diary WHERE id = :id")
    suspend fun getById(id: String): Diary?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(diary: Diary)

    @Update
    suspend fun update(diary: Diary)

    @Delete
    suspend fun delete(diary: Diary)
}
