package com.oshikatsu.app.data.repository

import com.oshikatsu.app.data.db.OshiDao
import com.oshikatsu.app.data.model.Oshi
import kotlinx.coroutines.flow.Flow

class OshiRepository(private val dao: OshiDao) {
    fun getAll(): Flow<List<Oshi>> = dao.getAll()
    suspend fun getById(id: String): Oshi? = dao.getById(id)
    suspend fun save(oshi: Oshi) = dao.insert(oshi)
    suspend fun update(oshi: Oshi) = dao.update(oshi)
    suspend fun delete(oshi: Oshi) = dao.delete(oshi)
    suspend fun count(): Int = dao.count()
}
