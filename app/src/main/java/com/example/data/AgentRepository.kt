package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.Locale

const val ADMIN_EMAIL = "lasithamaduranga17@gmail.com"
const val APP_VERSION_NAME = "1.0.0"

class AgentRepository(
    context: Context,
    private val dao: AppDao,
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        "agent_activity_session",
        Context.MODE_PRIVATE,
    )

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

    fun getSavedAgentId(): Long = prefs.getLong("active_agent_id", -1L)

    fun saveSession(agentId: Long) {
        prefs.edit().putLong("active_agent_id", agentId).apply()
    }

    fun clearSession() {
        prefs.edit().remove("active_agent_id").apply()
    }

    suspend fun getAgentById(id: Long): AgentAccount? = withContext(Dispatchers.IO) {
        if (id <= 0L) null else dao.getAgentById(id)
    }

    suspend fun registerAgent(
        name: String,
        phone: String,
        email: String,
        password: String,
    ): Result<AgentAccount> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        val cleanEmail = email.trim().lowercase(Locale.ROOT)
        if (cleanName.isBlank()) return@withContext Result.failure(IllegalArgumentException("කරුණාකර සම්පූර්ණ නම ඇතුළත් කරන්න."))
        if (cleanPhone.filter { it.isDigit() }.length < 9) {
            return@withContext Result.failure(IllegalArgumentException("වලංගු දුරකථන අංකයක් ඇතුළත් කරන්න."))
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
            return@withContext Result.failure(IllegalArgumentException("වලංගු ඊමේල් ලිපිනයක් ඇතුළත් කරන්න."))
        }
        if (password.length <= 4) {
            return@withContext Result.failure(IllegalArgumentException("මුරපදයට අක්ෂර/අංක 4කට වඩා ඇතුළත් කරන්න."))
        }
        val existing = dao.getAgentByEmail(cleanEmail)
        if (existing != null) {
            return@withContext Result.failure(IllegalArgumentException("මෙම ඊමේල් ලිපිනය දැනටමත් ලියාපදිංචි කර ඇත."))
        }
        val (hash, salt) = PasswordHasher.hash(password)
        val isAdmin = cleanEmail == ADMIN_EMAIL
        val account = AgentAccount(
            name = cleanName,
            phone = cleanPhone,
            email = cleanEmail,
            passwordHash = hash,
            passwordSalt = salt,
            isAdmin = isAdmin,
        )
        val id = dao.insertAgent(account)
        val saved = account.copy(id = id)
        saveSession(id)
        Result.success(saved)
    }

    suspend fun loginAgent(email: String, password: String): Result<AgentAccount> =
        withContext(Dispatchers.IO) {
            val cleanEmail = email.trim().lowercase(Locale.ROOT)
            val account = dao.getAgentByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalArgumentException("ගිණුම හමු නොවීය. කරුණාකර ලියාපදිංචි වන්න."))
            if (!PasswordHasher.verify(password, account.passwordHash, account.passwordSalt)) {
                return@withContext Result.failure(IllegalArgumentException("මුරපදය වැරදියි."))
            }
            saveSession(account.id)
            Result.success(account)
        }

    fun observeAllAgents(): Flow<List<AgentAccount>> = dao.observeAllAgents()

    fun observeCustomers(agentId: Long, isAdmin: Boolean): Flow<List<Customer>> =
        dao.observeCustomers(agentId, isAdmin)

    fun observeCalls(agentId: Long, isAdmin: Boolean): Flow<List<CallRecord>> =
        dao.observeCalls(agentId, isAdmin)

    fun observeAppointments(agentId: Long, isAdmin: Boolean): Flow<List<AppointmentRecord>> =
        dao.observeAppointments(agentId, isAdmin)

    fun observeAppointmentById(id: Long): Flow<AppointmentRecord?> =
        dao.observeAppointmentById(id)

    fun observeVisits(agentId: Long, isAdmin: Boolean): Flow<List<VisitRecord>> =
        dao.observeVisits(agentId, isAdmin)

    fun observeQuotations(agentId: Long, isAdmin: Boolean): Flow<List<QuotationRecord>> =
        dao.observeQuotations(agentId, isAdmin)

    fun observeProposals(agentId: Long, isAdmin: Boolean): Flow<List<ProposalRecord>> =
        dao.observeProposals(agentId, isAdmin)

    fun observeFollowUps(agentId: Long, isAdmin: Boolean): Flow<List<FollowUpRecord>> =
        dao.observeFollowUps(agentId, isAdmin)

    fun observeAccepted(agentId: Long, isAdmin: Boolean): Flow<List<AcceptedPolicyRecord>> =
        dao.observeAccepted(agentId, isAdmin)

    fun observeAlerts(agentId: Long, isAdmin: Boolean): Flow<List<AlertReport>> =
        dao.observeAlerts(agentId, isAdmin)

    fun observeUpdateNotices(): Flow<List<AppUpdateNotice>> = dao.observeUpdateNotices()

    suspend fun generateNextCustomerCode(): String = withContext(Dispatchers.IO) {
        val next = (dao.getMaxCustomerId() ?: 0L) + 1L
        String.format(Locale.US, "NC-%04d", next)
    }

    suspend fun addCustomer(
        agentId: Long,
        name: String,
        address: String,
        phone: String,
        note: String,
    ): Result<Customer> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim()
        if (cleanName.isBlank()) return@withContext Result.failure(IllegalArgumentException("නම ඇතුළත් කරන්න."))
        if (cleanPhone.isBlank()) return@withContext Result.failure(IllegalArgumentException("දුරකථන අංකය ඇතුළත් කරන්න."))
        val code = generateNextCustomerCode()
        val customer = Customer(
            agentId = agentId,
            customerCode = code,
            name = cleanName,
            address = address.trim(),
            phone = cleanPhone,
            note = note.trim(),
        )
        val id = dao.insertCustomer(customer)
        enqueue("NAMER_CALL", "$id", "CREATE", "$code - $cleanName")
        Result.success(customer.copy(id = id))
    }

    suspend fun bulkAddCustomers(
        agentId: Long,
        entries: List<Pair<String, String>>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        var added = 0
        for ((rawName, rawPhone) in entries) {
            val cleanName = rawName.trim()
            val cleanPhone = rawPhone.trim()
            if (cleanName.isNotBlank() && cleanPhone.isNotBlank()) {
                val code = generateNextCustomerCode()
                dao.insertCustomer(
                    Customer(
                        agentId = agentId,
                        customerCode = code,
                        name = cleanName,
                        address = "",
                        phone = cleanPhone,
                        note = "Bulk added",
                    )
                )
                added++
            }
        }
        if (added == 0) {
            Result.failure(IllegalArgumentException("අවම වශයෙන් එක් වලංගු නමක් සහ දුරකථන අංකයක් ඇතුළත් කරන්න."))
        } else {
            Result.success(added)
        }
    }

    suspend fun updateCustomer(customer: Customer) {
        dao.updateCustomer(customer)
        enqueue("NAMER_CALL", "${customer.id}", "UPDATE", "${customer.customerCode} - ${customer.name}")
    }
    suspend fun deleteCustomer(id: Long) {
        dao.deleteCustomer(id)
        enqueue("NAMER_CALL", "$id", "DELETE", "Customer #$id")
    }

    suspend fun saveCall(record: CallRecord) {
        val id = dao.insertCall(record)
        enqueue("CALLED", "$id", "CREATE", "${record.customerCode} - ${record.customerName}")
    }
    suspend fun deleteCall(id: Long) {
        dao.deleteCall(id)
        enqueue("CALLED", "$id", "DELETE", "Call #$id")
    }

    suspend fun saveAppointment(record: AppointmentRecord): Long {
        val id = dao.insertAppointment(record)
        enqueue("APPOINTMENT", "$id", "CREATE", "${record.customerCode} - ${record.appointmentDate}")
        return id
    }
    suspend fun updateAppointment(record: AppointmentRecord) {
        dao.updateAppointment(record)
        enqueue("APPOINTMENT", "${record.id}", "UPDATE", "${record.customerCode} - ${record.status}")
    }
    suspend fun deleteAppointment(id: Long) {
        dao.deleteAppointment(id)
        enqueue("APPOINTMENT", "$id", "DELETE", "Appointment #$id")
    }

    suspend fun saveVisit(record: VisitRecord) {
        val id = dao.insertVisit(record)
        enqueue("VISITED", "$id", "CREATE", "${record.customerCode} - ${record.visitDate}")
    }
    suspend fun deleteVisit(id: Long) {
        dao.deleteVisit(id)
        enqueue("VISITED", "$id", "DELETE", "Visit #$id")
    }

    suspend fun saveQuotation(record: QuotationRecord) {
        val id = dao.insertQuotation(record)
        enqueue("QUOTATION", "$id", "CREATE", "${record.quotationNo} - ${record.customerName}")
    }
    suspend fun deleteQuotation(id: Long) {
        dao.deleteQuotation(id)
        enqueue("QUOTATION", "$id", "DELETE", "Quotation #$id")
    }

    suspend fun saveProposal(record: ProposalRecord) {
        val id = dao.insertProposal(record)
        enqueue("PROPOSAL", "$id", "CREATE", "${record.customerCode} - ${record.proposalDate}")
    }
    suspend fun deleteProposal(id: Long) {
        dao.deleteProposal(id)
        enqueue("PROPOSAL", "$id", "DELETE", "Proposal #$id")
    }

    suspend fun saveFollowUp(record: FollowUpRecord) {
        val id = dao.insertFollowUp(record)
        enqueue("FOLLOW_UP", "$id", "CREATE", "${record.customerCode} - ${record.followUpDate}")
    }
    suspend fun deleteFollowUp(id: Long) {
        dao.deleteFollowUp(id)
        enqueue("FOLLOW_UP", "$id", "DELETE", "FollowUp #$id")
    }

    suspend fun saveAccepted(record: AcceptedPolicyRecord) {
        val id = dao.insertAccepted(record)
        enqueue("ACCEPTED", "$id", "CREATE", "Policy ${record.policyNo} - ${record.customerName}")
    }
    suspend fun deleteAccepted(id: Long) {
        dao.deleteAccepted(id)
        enqueue("ACCEPTED", "$id", "DELETE", "Accepted #$id")
    }

    suspend fun reportAlert(
        agent: AgentAccount,
        title: String,
        description: String,
        severity: String = "WARNING",
    ) {
        dao.insertAlert(
            AlertReport(
                agentId = agent.id,
                agentName = agent.name,
                agentEmail = agent.email,
                title = title.trim(),
                description = description.trim(),
                severity = severity,
            )
        )
    }

    suspend fun toggleAlertResolved(id: Long, resolved: Boolean) =
        dao.updateAlertResolved(id, resolved)

    suspend fun publishUpdateNotice(
        agent: AgentAccount,
        versionName: String,
        title: String,
        message: String,
    ): Result<Unit> {
        if (!agent.isAdmin) {
            return Result.failure(SecurityException("ප්‍රධාන පරිපාලක ගිණුමට ($ADMIN_EMAIL) පමණක් යාවත්කාලීන ප්‍රකාශ කළ හැක."))
        }
        if (title.isBlank() || message.isBlank()) {
            return Result.failure(IllegalArgumentException("මාතෘකාව සහ පණිවිඩය ඇතුළත් කරන්න."))
        }
        dao.insertUpdateNotice(
            AppUpdateNotice(
                versionName = versionName.trim().ifBlank { APP_VERSION_NAME },
                title = title.trim(),
                message = message.trim(),
                publishedBy = agent.email,
            )
        )
        return Result.success(Unit)
    }

    suspend fun deleteUpdateNotice(id: Long) = dao.deleteUpdateNotice(id)
}
