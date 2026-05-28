package com.oshikatsu.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.oshikatsu.app.data.model.Anniversary
import com.oshikatsu.app.data.model.Diary
import com.oshikatsu.app.data.model.Oshi

@Database(entities = [Oshi::class, Anniversary::class, Diary::class], version = 1)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun oshiDao(): OshiDao
    abstract fun anniversaryDao(): AnniversaryDao
    abstract fun diaryDao(): DiaryDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oshikatsu.db"
                ).build().also { INSTANCE = it }
            }
    }
}
