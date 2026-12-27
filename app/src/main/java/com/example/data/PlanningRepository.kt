package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PlanningRepository(private val dao: AppDao) {
    private suspend fun enqueue(entityType: String, entityId: String, action: String, summary: String) {
        dao.insertSyncItem(
            SyncQueueItem(
                entityType = entityType,
                entityId = entityId,
                action = action,
                summary = summary,
            )
        )
    }

    fun observeIncomeHeader(agentId: Long, year: Int, month: Int): Flow<IncomePlanHeader?> =
        dao.observeIncomeHeader(agentId, year, month)

    fun observeIncomeEntries(agentId: Long, year: Int, month: Int): Flow<List<IncomePlanEntry>> =
        dao.observeIncomeEntries(agentId, year, month)

    fun observeIncomeEntriesForYear(agentId: Long, year: Int): Flow<List<IncomePlanEntry>> =
        dao.observeIncomeEntriesForYear(agentId, year)

    fun observeAllIncomeHeaders(agentId: Long): Flow<List<IncomePlanHeader>> =
        dao.observeAllIncomeHeaders(agentId)

    suspend fun saveIncomeHeader(header: IncomePlanHeader) = withContext(Dispatchers.IO) {
        dao.upsertIncomeHeader(header.copy(updatedAt = System.currentTimeMillis()))
        enqueue("INCOME_HEADER", "${header.year}-${header.month}", "UPDATE", "Income Plan ${header.year}-${header.month}")
    }

    suspend fun saveIncomeEntry(entry: IncomePlanEntry) = withContext(Dispatchers.IO) {
        dao.upsertIncomeEntry(entry)
        enqueue("INCOME_ENTRY", "${entry.year}-${entry.month}-${entry.metricKey}", "UPDATE", "${entry.metricKey} (${entry.year}-${entry.month})")
    }

    fun observeDailySummary(agentId: Long, year: Int, month: Int): Flow<DailyReviewSummary?> =
        dao.observeDailySummary(agentId, year, month)

    fun observeDailyCells(agentId: Long, year: Int, month: Int): Flow<List<DailyActivityCell>> =
        dao.observeDailyCells(agentId, year, month)

    fun observeDailyCellsForYear(agentId: Long, year: Int): Flow<List<DailyActivityCell>> =
        dao.observeDailyCellsForYear(agentId, year)

    suspend fun saveDailySummary(summary: DailyReviewSummary) = withContext(Dispatchers.IO) {
        dao.upsertDailySummary(summary.copy(updatedAt = System.currentTimeMillis()))
        enqueue("DAILY_SUMMARY", "${summary.year}-${summary.month}", "UPDATE", "Daily Review ${summary.year}-${summary.month}")
    }

    suspend fun saveDailyCell(cell: DailyActivityCell) = withContext(Dispatchers.IO) {
        dao.upsertDailyCell(cell)
        enqueue("DAILY_CELL", "${cell.year}-${cell.month}-${cell.day}-${cell.activityKey}", "UPDATE", "${cell.activityKey} (${cell.year}-${cell.month}-${cell.day})")
    }

    suspend fun saveDailyCells(cells: List<DailyActivityCell>) = withContext(Dispatchers.IO) {
        dao.upsertDailyCells(cells)
        if (cells.isNotEmpty()) {
            val first = cells.first()
            enqueue("DAILY_SYNC", "${first.year}-${first.month}", "UPDATE", "Synced ${cells.size} cells (${first.year}-${first.month})")
        }
    }

    fun observeCustomHolidaysForYear(year: Int): Flow<List<CustomHoliday>> =
        dao.observeCustomHolidaysForYear(year)

    suspend fun saveCustomHoliday(year: Int, month: Int, day: Int, name: String) =
        withContext(Dispatchers.IO) {
            val key = SriLankaHolidays.dateKey(year, month, day)
            dao.upsertCustomHoliday(
                CustomHoliday(
                    dateKey = key,
                    year = year,
                    month = month,
                    day = day,
                    name = name.trim(),
                )
            )
            enqueue("HOLIDAY", key, "CREATE", "Holiday $key: ${name.trim()}")
        }

    suspend fun deleteCustomHoliday(dateKey: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomHolidayByDate(dateKey)
        enqueue("HOLIDAY", dateKey, "DELETE", "Removed holiday $dateKey")
    }
}
