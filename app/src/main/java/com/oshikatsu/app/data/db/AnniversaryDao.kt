package com.oshikatsu.app.data.db

import androidx.room.*
import com.oshikatsu.app.data.model.Anniversary
import kotlinx.coroutines.flow.Flow

@Dao
interface AnniversaryDao {
    @Query("SELECT * FROM anniversary WHERE oshiId = :oshiId ORDER BY date ASC")
    fun getByOshi(oshiId: String): Flow<List<Anniversary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Anniversary>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(anniversary: Anniversary)

    @Delete
    suspend fun delete(anniversary: Anniversary)

    @Query("UPDATE anniversary SET notificationEnabled = :enabled WHERE id = :id")
    suspend fun setNotification(id: String, enabled: Boolean)

    @Query("DELETE FROM anniversary WHERE oshiId = :oshiId AND type = 'AUTO'")
    suspend fun deleteAutoByOshi(oshiId: String)
}
