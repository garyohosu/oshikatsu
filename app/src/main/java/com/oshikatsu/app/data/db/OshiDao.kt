package com.oshikatsu.app.data.db

import androidx.room.*
import com.oshikatsu.app.data.model.Oshi
import kotlinx.coroutines.flow.Flow

@Dao
interface OshiDao {
    @Query("SELECT * FROM oshi ORDER BY createdAt ASC")
    fun getAll(): Flow<List<Oshi>>

    @Query("SELECT * FROM oshi WHERE id = :id")
    suspend fun getById(id: String): Oshi?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(oshi: Oshi)

    @Update
    suspend fun update(oshi: Oshi)

    @Delete
    suspend fun delete(oshi: Oshi)

    @Query("SELECT COUNT(*) FROM oshi")
    suspend fun count(): Int
}
