package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcceptedPolicyRecord
import com.example.data.AppDatabase
import com.example.data.DateUtils
import com.example.data.PaymentMode
import com.example.data.PolicyYearStatus
import com.example.data.PremiumCalculator
import com.example.data.PremiumPayment
import com.example.data.PremiumPolicy
import com.example.data.PremiumRepository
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
import java.util.Calendar

data class PremiumPortfolioSummary(
    val totalCollected: Double = 0.0,
    val totalDueToDate: Double = 0.0,
    val totalArrears: Double = 0.0,
    val annualExpected: Double = 0.0,
    val policiesWithArrears: Int = 0,
    val totalPolicies: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PremiumViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val repo = PremiumRepository(AppDatabase.getInstance(application).appDao())

    private val _agentInfo = MutableStateFlow(Pair(-1L, false))
    private val _selectedYear = MutableStateFlow(Calendar.getInstance().get(Calendar.YEAR))
    val selectedYear: StateFlow<Int> = _selectedYear.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private val policiesFlow: StateFlow<List<PremiumPolicy>> = _agentInfo.flatMapLatest { (id, isAdmin) ->
        if (id <= 0L) flowOf(emptyList())
        else repo.observePolicies(id, isAdmin)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val paymentsFlow: StateFlow<List<PremiumPayment>> =
        combine(_agentInfo, _selectedYear) { (id, isAdmin), year -> Triple(id, isAdmin, year) }
            .flatMapLatest { (id, isAdmin, year) ->
                if (id <= 0L) flowOf(emptyList())
                else repo.observePaymentsForYear(id, isAdmin, year)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val policyStatuses: StateFlow<List<PolicyYearStatus>> =
        combine(policiesFlow, paymentsFlow, _selectedYear) { policies, payments, year ->
            val byPolicy = payments.groupBy { it.policyId }
            policies.map { policy ->
                PremiumCalculator.computeStatus(
                    policy = policy,
                    year = year,
                    payments = byPolicy[policy.id].orEmpty(),
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val portfolioSummary: StateFlow<PremiumPortfolioSummary> =
        policyStatuses.combine(_selectedYear) { statuses, _ ->
            PremiumPortfolioSummary(
                totalCollected = statuses.sumOf { it.totalCollected },
                totalDueToDate = statuses.sumOf { it.expectedDueToDate },
                totalArrears = statuses.sumOf { it.arrearsAmount },
                annualExpected = statuses.sumOf { it.annualExpected },
                policiesWithArrears = statuses.count { it.arrearsAmount > 0.01 },
                totalPolicies = statuses.size,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PremiumPortfolioSummary())

    fun bindAgent(agentId: Long, isAdmin: Boolean) {
        val next = agentId to isAdmin
        if (_agentInfo.value != next) {
            _agentInfo.value = next
        }
    }

    fun selectYear(year: Int) {
        // Supports any valid 4-digit year with no 10-year cap
        _selectedYear.value = year.coerceIn(1990, 2200)
    }

    fun stepYear(delta: Int) {
        selectYear(_selectedYear.value + delta)
    }

    fun savePolicy(
        existingId: Long = 0L,
        policyNo: String,
        holderName: String,
        phone: String,
        mode: PaymentMode,
        premiumAmount: Double,
        startMonth: Int,
        startYear: Int,
        note: String,
    ) {
        val (agentId, _) = _agentInfo.value
        if (agentId <= 0L) return
        if (policyNo.isBlank() || holderName.isBlank()) {
            _toast.tryEmit("Policy No සහ නම ඇතුළත් කරන්න")
            return
        }
        viewModelScope.launch {
            repo.savePolicy(
                PremiumPolicy(
                    id = existingId,
                    agentId = agentId,
                    policyNo = policyNo.trim(),
                    holderName = holderName.trim(),
                    phone = phone.trim(),
                    mode = mode.code,
                    premiumAmount = premiumAmount.coerceAtLeast(0.0),
                    startMonth = startMonth.coerceIn(1, 12),
                    startYear = startYear.coerceIn(1990, 2200),
                    note = note.trim(),
                )
            )
            _toast.tryEmit("Policy ${policyNo.trim()} සුරැකුණි")
        }
    }

    fun deletePolicy(policyId: Long) {
        viewModelScope.launch {
            repo.deletePolicy(policyId)
            _toast.tryEmit("පොලිසි වාර්තාව මකා දමන ලදී")
        }
    }

    fun savePayment(
        policyId: Long,
        month: Int,
        amount: Double,
        paidDate: String,
        note: String,
    ) {
        val (agentId, _) = _agentInfo.value
        if (agentId <= 0L) return
        val year = _selectedYear.value
        val existingId = paymentsFlow.value
            .firstOrNull { it.policyId == policyId && it.year == year && it.month == month }?.id ?: 0L
        viewModelScope.launch {
            repo.savePayment(
                PremiumPayment(
                    id = existingId,
                    policyId = policyId,
                    agentId = agentId,
                    year = year,
                    month = month,
                    paidAmount = amount.coerceAtLeast(0.0),
                    paidDate = paidDate.ifBlank { DateUtils.todayDate() },
                    note = note.trim(),
                )
            )
            _toast.tryEmit(
                if (amount > 0.0) "${PremiumCalculator.MONTH_SHORT[month - 1]} $year වාරිකය සුරැකුණි"
                else "${PremiumCalculator.MONTH_SHORT[month - 1]} $year ගෙවීම ඉවත් කළා"
            )
        }
    }

    fun clearPayment(policyId: Long, month: Int) {
        val year = _selectedYear.value
        viewModelScope.launch {
            repo.clearPayment(policyId, year, month)
            _toast.tryEmit("${PremiumCalculator.MONTH_SHORT[month - 1]} $year ගෙවීම ඉවත් කළා")
        }
    }

    fun importFromAccepted(acceptedList: List<AcceptedPolicyRecord>) {
        val (agentId, _) = _agentInfo.value
        if (agentId <= 0L) return
        val existingNos = policiesFlow.value.map { it.policyNo.lowercase() }.toSet()
        val missing = acceptedList.filter { it.policyNo.isNotBlank() && it.policyNo.lowercase() !in existingNos }
        if (missing.isEmpty()) {
            _toast.tryEmit("නව Accepted පොලිසි නොමැත (සියල්ල දැනටමත් ඇතුළත්)")
            return
        }
        viewModelScope.launch {
            missing.forEach { acc ->
                val parsedYear = acc.submitDate.take(4).toIntOrNull() ?: _selectedYear.value
                val parsedMonth = acc.submitDate.drop(5).take(2).toIntOrNull() ?: 1
                repo.savePolicy(
                    PremiumPolicy(
                        agentId = agentId,
                        policyNo = acc.policyNo.trim(),
                        holderName = acc.customerName.trim(),
                        phone = acc.customerPhone.trim(),
                        mode = PaymentMode.MONTHLY.code,
                        premiumAmount = 0.0,
                        startMonth = parsedMonth.coerceIn(1, 12),
                        startYear = parsedYear.coerceIn(1990, 2200),
                        note = "Accepted පිටුවෙන් ගෙන්වන ලදී — වාරික මුදල යාවත්කාලීන කරන්න",
                    )
                )
            }
            _toast.tryEmit("Accepted පොලිසි ${missing.size} ක් එක් කළා! වාරික මුදල සංස්කරණය කරන්න.")
        }
    }
}
