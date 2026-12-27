package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Agent Accounts ---
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAgent(account: AgentAccount): Long

    @Query("SELECT * FROM agent_accounts WHERE email = :email LIMIT 1")
    suspend fun getAgentByEmail(email: String): AgentAccount?

    @Query("SELECT * FROM agent_accounts WHERE id = :id LIMIT 1")
    suspend fun getAgentById(id: Long): AgentAccount?

    @Query("SELECT * FROM agent_accounts ORDER BY createdAt DESC")
    fun observeAllAgents(): Flow<List<AgentAccount>>

    // --- Customers (Namer Call) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Query("DELETE FROM customers WHERE id = :id")
    suspend fun deleteCustomer(id: Long)

    @Query("SELECT * FROM customers WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY id DESC")
    fun observeCustomers(agentId: Long, isAdmin: Boolean): Flow<List<Customer>>

    @Query("SELECT MAX(id) FROM customers")
    suspend fun getMaxCustomerId(): Long?

    // --- Called ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(record: CallRecord): Long

    @Update
    suspend fun updateCall(record: CallRecord)

    @Query("DELETE FROM call_records WHERE id = :id")
    suspend fun deleteCall(id: Long)

    @Query("SELECT * FROM call_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeCalls(agentId: Long, isAdmin: Boolean): Flow<List<CallRecord>>

    // --- Appointments ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(record: AppointmentRecord): Long

    @Update
    suspend fun updateAppointment(record: AppointmentRecord)

    @Query("DELETE FROM appointment_records WHERE id = :id")
    suspend fun deleteAppointment(id: Long)

    @Query("SELECT * FROM appointment_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeAppointments(agentId: Long, isAdmin: Boolean): Flow<List<AppointmentRecord>>

    @Query("SELECT * FROM appointment_records WHERE id = :id LIMIT 1")
    fun observeAppointmentById(id: Long): Flow<AppointmentRecord?>

    // --- Visited ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(record: VisitRecord): Long

    @Update
    suspend fun updateVisit(record: VisitRecord)

    @Query("DELETE FROM visit_records WHERE id = :id")
    suspend fun deleteVisit(id: Long)

    @Query("SELECT * FROM visit_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeVisits(agentId: Long, isAdmin: Boolean): Flow<List<VisitRecord>>

    // --- Quotations ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(record: QuotationRecord): Long

    @Update
    suspend fun updateQuotation(record: QuotationRecord)

    @Query("DELETE FROM quotation_records WHERE id = :id")
    suspend fun deleteQuotation(id: Long)

    @Query("SELECT * FROM quotation_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeQuotations(agentId: Long, isAdmin: Boolean): Flow<List<QuotationRecord>>

    // --- Proposals ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProposal(record: ProposalRecord): Long

    @Update
    suspend fun updateProposal(record: ProposalRecord)

    @Query("DELETE FROM proposal_records WHERE id = :id")
    suspend fun deleteProposal(id: Long)

    @Query("SELECT * FROM proposal_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeProposals(agentId: Long, isAdmin: Boolean): Flow<List<ProposalRecord>>

    // --- Follow Ups ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUp(record: FollowUpRecord): Long

    @Update
    suspend fun updateFollowUp(record: FollowUpRecord)

    @Query("DELETE FROM follow_up_records WHERE id = :id")
    suspend fun deleteFollowUp(id: Long)

    @Query("SELECT * FROM follow_up_records WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeFollowUps(agentId: Long, isAdmin: Boolean): Flow<List<FollowUpRecord>>

    // --- Accepted Policies ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccepted(record: AcceptedPolicyRecord): Long

    @Update
    suspend fun updateAccepted(record: AcceptedPolicyRecord)

    @Query("DELETE FROM accepted_policies WHERE id = :id")
    suspend fun deleteAccepted(id: Long)

    @Query("SELECT * FROM accepted_policies WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeAccepted(agentId: Long, isAdmin: Boolean): Flow<List<AcceptedPolicyRecord>>

    // --- Alerts & Error Reports ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertReport): Long

    @Query("UPDATE alert_reports SET isResolved = :resolved WHERE id = :id")
    suspend fun updateAlertResolved(id: Long, resolved: Boolean)

    @Query("SELECT * FROM alert_reports WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY createdAt DESC")
    fun observeAlerts(agentId: Long, isAdmin: Boolean): Flow<List<AlertReport>>

    // --- App Update Notices ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUpdateNotice(notice: AppUpdateNotice): Long

    @Query("SELECT * FROM app_update_notices ORDER BY publishedAt DESC LIMIT 5")
    fun observeUpdateNotices(): Flow<List<AppUpdateNotice>>

    @Query("DELETE FROM app_update_notices WHERE id = :id")
    suspend fun deleteUpdateNotice(id: Long)

    // --- My Income Planning ---
    @Query("SELECT * FROM income_plan_headers WHERE agentId = :agentId AND year = :year AND month = :month LIMIT 1")
    fun observeIncomeHeader(agentId: Long, year: Int, month: Int): Flow<IncomePlanHeader?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncomeHeader(header: IncomePlanHeader)

    @Query("SELECT * FROM income_plan_entries WHERE agentId = :agentId AND year = :year AND month = :month")
    fun observeIncomeEntries(agentId: Long, year: Int, month: Int): Flow<List<IncomePlanEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncomeEntry(entry: IncomePlanEntry)

    @Query("SELECT * FROM income_plan_entries WHERE agentId = :agentId AND year = :year")
    fun observeIncomeEntriesForYear(agentId: Long, year: Int): Flow<List<IncomePlanEntry>>

    @Query("SELECT * FROM income_plan_headers WHERE agentId = :agentId ORDER BY year DESC, month DESC")
    fun observeAllIncomeHeaders(agentId: Long): Flow<List<IncomePlanHeader>>

    // --- Daily Activity Review ---
    @Query("SELECT * FROM daily_review_summaries WHERE agentId = :agentId AND year = :year AND month = :month LIMIT 1")
    fun observeDailySummary(agentId: Long, year: Int, month: Int): Flow<DailyReviewSummary?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailySummary(summary: DailyReviewSummary)

    @Query("SELECT * FROM daily_activity_cells WHERE agentId = :agentId AND year = :year AND month = :month")
    fun observeDailyCells(agentId: Long, year: Int, month: Int): Flow<List<DailyActivityCell>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCell(cell: DailyActivityCell)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyCells(cells: List<DailyActivityCell>)

    @Query("SELECT * FROM daily_activity_cells WHERE agentId = :agentId AND year = :year")
    fun observeDailyCellsForYear(agentId: Long, year: Int): Flow<List<DailyActivityCell>>

    // --- Custom Holidays (10-year Sri Lanka holiday updates) ---
    @Query("SELECT * FROM custom_holidays WHERE year = :year ORDER BY dateKey ASC")
    fun observeCustomHolidaysForYear(year: Int): Flow<List<CustomHoliday>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomHoliday(holiday: CustomHoliday)

    @Query("DELETE FROM custom_holidays WHERE dateKey = :dateKey")
    suspend fun deleteCustomHolidayByDate(dateKey: String)

    // --- Policy Premium Card (unlimited years) ---
    @Query("SELECT * FROM premium_policies WHERE (:isAdmin = 1 OR agentId = :agentId) ORDER BY id ASC")
    fun observePremiumPolicies(agentId: Long, isAdmin: Boolean): Flow<List<PremiumPolicy>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPremiumPolicy(policy: PremiumPolicy): Long

    @Query("DELETE FROM premium_policies WHERE id = :policyId")
    suspend fun deletePremiumPolicy(policyId: Long)

    @Query("DELETE FROM premium_payments WHERE policyId = :policyId")
    suspend fun deletePaymentsForPolicy(policyId: Long)

    @Query("SELECT * FROM premium_payments WHERE (:isAdmin = 1 OR agentId = :agentId) AND year = :year")
    fun observePremiumPaymentsForYear(agentId: Long, isAdmin: Boolean, year: Int): Flow<List<PremiumPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPremiumPayment(payment: PremiumPayment)

    @Query("DELETE FROM premium_payments WHERE policyId = :policyId AND year = :year AND month = :month")
    suspend fun deletePremiumPayment(policyId: Long, year: Int, month: Int)

    // --- Offline Sync Outbox Queue ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyncItem(item: SyncQueueItem)

    @Query("SELECT * FROM sync_queue WHERE status = 'PENDING' ORDER BY createdAt DESC")
    fun observePendingSyncItems(): Flow<List<SyncQueueItem>>

    @Query("SELECT * FROM sync_queue ORDER BY createdAt DESC LIMIT 50")
    fun observeRecentSyncItems(): Flow<List<SyncQueueItem>>

    @Query("SELECT COUNT(*) FROM sync_queue WHERE status = 'PENDING'")
    fun observePendingSyncCount(): Flow<Int>

    @Query("UPDATE sync_queue SET status = :status, syncedAt = :syncedAt WHERE id IN (:ids)")
    suspend fun markSyncItems(ids: List<Long>, status: String, syncedAt: Long)

    @Query("DELETE FROM sync_queue WHERE status = 'SYNCED'")
    suspend fun clearSyncedItems()
}
