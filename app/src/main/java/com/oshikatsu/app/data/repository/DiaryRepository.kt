package com.oshikatsu.app.data.repository

import com.oshikatsu.app.data.db.DiaryDao
import com.oshikatsu.app.data.model.Diary
import kotlinx.coroutines.flow.Flow

class DiaryRepository(private val dao: DiaryDao) {
    fun getByOshi(oshiId: String): Flow<List<Diary>> = dao.getByOshi(oshiId)
    suspend fun getById(id: String): Diary? = dao.getById(id)
    suspend fun save(diary: Diary) = dao.insert(diary)
    suspend fun update(diary: Diary) = dao.update(diary)
    suspend fun delete(diary: Diary) = dao.delete(diary)
}
