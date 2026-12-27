package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcceptedPolicyRecord
import com.example.data.AgentAccount
import com.example.data.AgentRepository
import com.example.data.AlertReport
import com.example.data.AppDatabase
import com.example.data.AppUpdateNotice
import com.example.data.AppointmentRecord
import com.example.data.CallRecord
import com.example.data.Customer
import com.example.data.DateUtils
import com.example.data.FollowUpRecord
import com.example.data.ProposalRecord
import com.example.data.QuotationRecord
import com.example.data.VisitRecord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val currentAgent: AgentAccount? = null,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
)

data class PipelineCounts(
    val namerCall: Int = 0,
    val called: Int = 0,
    val appointments: Int = 0,
    val visited: Int = 0,
    val quotations: Int = 0,
    val proposal: Int = 0,
    val followUp: Int = 0,
    val accepted: Int = 0,
    val unresolvedAlerts: Int = 0,
    val overdueItems: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class AgentViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).appDao()
    val repository = AgentRepository(application, dao)

    private val _authState = MutableStateFlow(AuthUiState())
    val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val activeAgentFlow = MutableStateFlow<AgentAccount?>(null)

    val allAgents: StateFlow<List<AgentAccount>> = repository.observeAllAgents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customers: StateFlow<List<Customer>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeCustomers(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calls: StateFlow<List<CallRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeCalls(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments: StateFlow<List<AppointmentRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeAppointments(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visits: StateFlow<List<VisitRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeVisits(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quotations: StateFlow<List<QuotationRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeQuotations(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val proposals: StateFlow<List<ProposalRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeProposals(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followUps: StateFlow<List<FollowUpRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeFollowUps(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val acceptedPolicies: StateFlow<List<AcceptedPolicyRecord>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeAccepted(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val alerts: StateFlow<List<AlertReport>> = activeAgentFlow.flatMapLatest { agent ->
        if (agent == null) flowOf(emptyList())
        else repository.observeAlerts(agent.id, agent.isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val updateNotices: StateFlow<List<AppUpdateNotice>> = repository.observeUpdateNotices()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val counts: StateFlow<PipelineCounts> = combine(
        combine(customers, calls, appointments, visits) { c, ca, a, v ->
            Triple(listOf(c.size, ca.size, a.size, v.size), ca.count { DateUtils.isPastDate(it.nextCallDate) }, Unit)
        },
        combine(quotations, proposals, followUps, acceptedPolicies) { q, p, f, ac ->
            Pair(listOf(q.size, p.size, f.size, ac.size), f.count { DateUtils.isPastDate(it.followUpDate) })
        },
        alerts,
    ) { firstTriple, secondPair, alertList ->
        val first = firstTriple.first
        val overdueCallbacks = firstTriple.second
        val second = secondPair.first
        val overdueFollowUps = secondPair.second
        PipelineCounts(
            namerCall = first[0],
            called = first[1],
            appointments = first[2],
            visited = first[3],
            quotations = second[0],
            proposal = second[1],
            followUp = second[2],
            accepted = second[3],
            unresolvedAlerts = alertList.count { !it.isResolved },
            overdueItems = overdueFollowUps + overdueCallbacks,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PipelineCounts())

    fun showMessage(msg: String) {
        emitMessage(msg)
    }

    init {
        viewModelScope.launch {
            val savedId = repository.getSavedAgentId()
            val agent = repository.getAgentById(savedId)
            activeAgentFlow.value = agent
            _authState.value = AuthUiState(
                isCheckingSession = false,
                currentAgent = agent,
            )
        }
    }

    fun clearAuthError() {
        _authState.value = _authState.value.copy(errorMessage = null)
    }

    fun updateSearchQuery(q: String) {
        _globalSearchQuery.value = q
    }

    fun register(name: String, phone: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isBusy = true, errorMessage = null)
            repository.registerAgent(name, phone, email, password)
                .onSuccess { agent ->
                    activeAgentFlow.value = agent
                    _authState.value = AuthUiState(isCheckingSession = false, currentAgent = agent)
                    emitMessage("සාදරයෙන් පිළිගනිමු, ${agent.name}!")
                }
                .onFailure { err ->
                    _authState.value = _authState.value.copy(
                        isBusy = false,
                        errorMessage = err.message ?: "ලියාපදිංචි වීමේ දෝෂයකි.",
                    )
                }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = _authState.value.copy(isBusy = true, errorMessage = null)
            repository.loginAgent(email, password)
                .onSuccess { agent ->
                    activeAgentFlow.value = agent
                    _authState.value = AuthUiState(isCheckingSession = false, currentAgent = agent)
                    emitMessage("පිවිසීම සාර්ථකයි!")
                }
                .onFailure { err ->
                    _authState.value = _authState.value.copy(
                        isBusy = false,
                        errorMessage = err.message ?: "පිවිසීමේ දෝෂයකි.",
                    )
                }
        }
    }

    fun logout() {
        repository.clearSession()
        activeAgentFlow.value = null
        _authState.value = AuthUiState(isCheckingSession = false, currentAgent = null)
    }

    private fun currentAgent(): AgentAccount? = activeAgentFlow.value

    private fun emitMessage(msg: String) {
        _toastMessage.tryEmit(msg)
    }

    // --- Namer Call ---
    fun addCustomer(name: String, address: String, phone: String, note: String, onDone: (Customer) -> Unit = {}) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.addCustomer(agent.id, name, address, phone, note)
                .onSuccess { created ->
                    emitMessage("${created.customerCode} - ${created.name} එක් කරන ලදී")
                    onDone(created)
                }
                .onFailure { emitMessage(it.message ?: "දෝෂයකි") }
        }
    }

    fun bulkAddCustomers(entries: List<Pair<String, String>>, onDone: (Int) -> Unit = {}) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.bulkAddCustomers(agent.id, entries)
                .onSuccess { count ->
                    emitMessage("පාරිභෝගිකයින් $count දෙනෙක් එක් කරන ලදී")
                    onDone(count)
                }
                .onFailure { emitMessage(it.message ?: "දෝෂයකි") }
        }
    }

    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            repository.updateCustomer(customer)
            emitMessage("තොරතුරු යාවත්කාලීන කරන ලදී")
        }
    }

    fun deleteCustomer(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomer(id)
            emitMessage("වාර්තාව මකා දමන ලදී")
        }
    }

    // --- Called ---
    fun saveCall(
        customer: Customer,
        callDate: String,
        contactedDate: String,
        nextCallDate: String,
        note: String,
        createAppointmentAutomatically: Boolean = false,
        onAppointmentCreated: (Long) -> Unit = {},
    ) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.saveCall(
                CallRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    callDate = callDate.ifBlank { DateUtils.todayDate() },
                    contactedDate = contactedDate,
                    nextCallDate = nextCallDate,
                    note = note.trim(),
                )
            )
            if (createAppointmentAutomatically) {
                val autoDate = contactedDate.ifBlank { DateUtils.todayDate() }
                val apptId = repository.saveAppointment(
                    AppointmentRecord(
                        agentId = agent.id,
                        customerId = customer.id,
                        customerCode = customer.customerCode,
                        customerName = customer.name,
                        customerPhone = customer.phone,
                        appointmentDate = autoDate,
                        discussionNotes = note.trim(),
                        status = "Scheduled",
                    )
                )
                emitMessage("ඇමතුම සහ Appointment ($autoDate) ස්වයංක්‍රීයව සුරැකුණි")
                onAppointmentCreated(apptId)
            } else {
                emitMessage("ඇමතුම් වාර්තාව සුරැකුණි")
            }
        }
    }

    fun deleteCall(id: Long) {
        viewModelScope.launch {
            repository.deleteCall(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Appointments ---
    fun saveAppointment(
        customer: Customer,
        appointmentDate: String,
        rescheduledDate: String,
        discussionNotes: String,
        status: String,
    ) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.saveAppointment(
                AppointmentRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    appointmentDate = appointmentDate.ifBlank { DateUtils.todayDate() },
                    rescheduledDate = rescheduledDate.trim(),
                    discussionNotes = discussionNotes.trim(),
                    status = status,
                )
            )
            emitMessage("Appointment වාර්තාව සුරැකුණි")
        }
    }

    fun updateAppointment(record: AppointmentRecord) {
        viewModelScope.launch {
            repository.updateAppointment(record)
            emitMessage("Appointment සටහන් යාවත්කාලීන විය")
        }
    }

    fun deleteAppointment(id: Long) {
        viewModelScope.launch {
            repository.deleteAppointment(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Visited ---
    fun saveVisit(
        customer: Customer,
        visitDate: String,
        visitTime: String,
        discussionNotes: String,
    ) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.saveVisit(
                VisitRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    customerAddress = customer.address,
                    visitDate = visitDate.ifBlank { DateUtils.todayDate() },
                    visitTime = visitTime.ifBlank { DateUtils.currentTime() },
                    discussionNotes = discussionNotes.trim(),
                )
            )
            emitMessage("Visited වාර්තාව සුරැකුණි")
        }
    }

    fun deleteVisit(id: Long) {
        viewModelScope.launch {
            repository.deleteVisit(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Quotations ---
    fun saveQuotation(
        customer: Customer,
        quotationNo: String,
        premiumAmount: String,
        givenDate: String,
        note: String,
    ) {
        val agent = currentAgent() ?: return
        if (quotationNo.isBlank()) {
            emitMessage("Quotation No ඇතුළත් කරන්න")
            return
        }
        viewModelScope.launch {
            repository.saveQuotation(
                QuotationRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    quotationNo = quotationNo.trim(),
                    premiumAmount = premiumAmount.trim(),
                    givenDate = givenDate.ifBlank { DateUtils.todayDate() },
                    note = note.trim(),
                )
            )
            emitMessage("Quotation වාර්තාව සුරැකුණි")
        }
    }

    fun deleteQuotation(id: Long) {
        viewModelScope.launch {
            repository.deleteQuotation(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Proposals ---
    fun saveProposal(customer: Customer, proposalDate: String, note: String) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.saveProposal(
                ProposalRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    proposalDate = proposalDate.ifBlank { DateUtils.todayDate() },
                    note = note.trim(),
                )
            )
            emitMessage("Proposal වාර්තාව සුරැකුණි")
        }
    }

    fun deleteProposal(id: Long) {
        viewModelScope.launch {
            repository.deleteProposal(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Follow Ups ---
    fun saveFollowUp(
        customer: Customer,
        firstVisitDate: String,
        followUpDate: String,
        note: String,
    ) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.saveFollowUp(
                FollowUpRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    firstVisitDate = firstVisitDate.trim(),
                    followUpDate = followUpDate.ifBlank { DateUtils.todayDate() },
                    note = note.trim(),
                )
            )
            emitMessage("Follow Up වාර්තාව සුරැකුණි")
        }
    }

    fun deleteFollowUp(id: Long) {
        viewModelScope.launch {
            repository.deleteFollowUp(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Accepted ---
    fun saveAccepted(
        customer: Customer,
        address: String,
        policyNo: String,
        submitDate: String,
        note: String,
    ) {
        val agent = currentAgent() ?: return
        if (policyNo.isBlank()) {
            emitMessage("Policy Number ඇතුළත් කරන්න")
            return
        }
        viewModelScope.launch {
            repository.saveAccepted(
                AcceptedPolicyRecord(
                    agentId = agent.id,
                    customerId = customer.id,
                    customerCode = customer.customerCode,
                    customerName = customer.name,
                    customerPhone = customer.phone,
                    customerAddress = address.trim().ifBlank { customer.address },
                    policyNo = policyNo.trim(),
                    submitDate = submitDate.ifBlank { DateUtils.todayDate() },
                    note = note.trim(),
                )
            )
            emitMessage("Accepted පොලිසිය සුරැකුණි!")
        }
    }

    fun deleteAccepted(id: Long) {
        viewModelScope.launch {
            repository.deleteAccepted(id)
            emitMessage("මකා දමන ලදී")
        }
    }

    // --- Alerts & Admin ---
    fun reportIssue(title: String, description: String, severity: String = "ERROR") {
        val agent = currentAgent() ?: return
        if (title.isBlank() || description.isBlank()) {
            emitMessage("කරුණාකර ගැටළුවේ මාතෘකාව සහ විස්තරය ඇතුළත් කරන්න")
            return
        }
        viewModelScope.launch {
            repository.reportAlert(agent, title, description, severity)
            emitMessage("වාර්තාව පරිපාලක පුවරුවට යොමු කරන ලදී")
        }
    }

    fun toggleAlertResolved(alert: AlertReport) {
        viewModelScope.launch {
            repository.toggleAlertResolved(alert.id, !alert.isResolved)
        }
    }

    fun publishUpdate(versionName: String, title: String, message: String) {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            repository.publishUpdateNotice(agent, versionName, title, message)
                .onSuccess { emitMessage("යාවත්කාලීන නිවේදනය ප්‍රකාශ කළා") }
                .onFailure { emitMessage(it.message ?: "දෝෂයකි") }
        }
    }

    fun deleteUpdateNotice(id: Long) {
        viewModelScope.launch {
            repository.deleteUpdateNotice(id)
        }
    }

    fun scanMissedActivities() {
        val agent = currentAgent() ?: return
        viewModelScope.launch {
            var count = 0
            followUps.value.filter { DateUtils.isPastDate(it.followUpDate) }.forEach { fu ->
                repository.reportAlert(
                    agent = agent,
                    title = "පසු විපරම් මඟහැරී ඇත (${fu.customerCode})",
                    description = "${fu.customerName} (${fu.customerPhone}) — දිනය: ${fu.followUpDate}",
                    severity = "WARNING",
                )
                count++
            }
            calls.value.filter { DateUtils.isPastDate(it.nextCallDate) }.forEach { c ->
                repository.reportAlert(
                    agent = agent,
                    title = "නැවත ඇමතුම මඟහැරී ඇත (${c.customerCode})",
                    description = "${c.customerName} (${c.customerPhone}) — නියමිත දිනය: ${c.nextCallDate}",
                    severity = "WARNING",
                )
                count++
            }
            if (count == 0) {
                emitMessage("මඟහැරුණු ක්‍රියාකාරකම් නොමැත ✓")
            } else {
                emitMessage("මඟහැරුණු ක්‍රියාකාරකම් $count ක් පරිපාලක පුවරුවට එක් කළා")
            }
        }
    }
}
