package com.oshikatsu.app.data.repository

import com.oshikatsu.app.data.db.AnniversaryDao
import com.oshikatsu.app.data.model.Anniversary
import com.oshikatsu.app.data.model.AnniversaryType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.util.UUID

class AnniversaryRepository(private val dao: AnniversaryDao) {
    fun getByOshi(oshiId: String): Flow<List<Anniversary>> = dao.getByOshi(oshiId)

    suspend fun save(anniversary: Anniversary) = dao.insert(anniversary)

    suspend fun delete(anniversary: Anniversary) = dao.delete(anniversary)

    suspend fun setNotification(id: String, enabled: Boolean) = dao.setNotification(id, enabled)

    suspend fun regenerateAutoAnniversaries(oshiId: String, startDate: LocalDate) {
        dao.deleteAutoByOshi(oshiId)
        val milestones = listOf(7, 30, 50, 100, 200, 365, 500, 730, 1000)
        val today = LocalDate.now()
        val autoList = buildList {
            for (days in milestones) {
                val date = startDate.plusDays(days.toLong())
                add(Anniversary(
                    id = UUID.randomUUID().toString(),
                    oshiId = oshiId,
                    title = "${days}日記念日",
                    date = date,
                    type = AnniversaryType.AUTO,
                ))
            }
            // Annual anniversaries for each year already elapsed + next 3 years
            val elapsed = startDate.until(today).years
            for (y in 1..(elapsed + 3)) {
                val date = startDate.plusYears(y.toLong())
                add(Anniversary(
                    id = UUID.randomUUID().toString(),
                    oshiId = oshiId,
                    title = "${y}周年記念日",
                    date = date,
                    type = AnniversaryType.AUTO,
                ))
            }
        }
        dao.insertAll(autoList)
    }
}
