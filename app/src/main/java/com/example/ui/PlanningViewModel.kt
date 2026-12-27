package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcceptedPolicyRecord
import com.example.data.AppDatabase
import com.example.data.AppointmentRecord
import com.example.data.CallRecord
import com.example.data.CustomHoliday
import com.example.data.Customer
import com.example.data.DailyActivities
import com.example.data.DailyActivityCell
import com.example.data.DailyReviewSummary
import com.example.data.DateUtils
import com.example.data.FollowUpRecord
import com.example.data.IncomeMetrics
import com.example.data.IncomePlanEntry
import com.example.data.IncomePlanHeader
import com.example.data.PlanningRepository
import com.example.data.ProposalRecord
import com.example.data.QuotationRecord
import com.example.data.SriLankaHolidays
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
import java.util.Calendar
import java.util.Locale

data class YearMonthKey(val year: Int, val month: Int)

@OptIn(ExperimentalCoroutinesApi::class)
class PlanningViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val repo = PlanningRepository(AppDatabase.getInstance(application).appDao())

    private val initialCal = Calendar.getInstance()
    private val initialYear = initialCal.get(Calendar.YEAR)
        .coerceIn(SriLankaHolidays.MIN_SUPPORTED_YEAR, SriLankaHolidays.MAX_SUPPORTED_YEAR)
    private val initialMonth = initialCal.get(Calendar.MONTH) + 1

    private val _activeAgentId = MutableStateFlow(-1L)
    private val _selectedPeriod = MutableStateFlow(YearMonthKey(initialYear, initialMonth))
    val selectedPeriod: StateFlow<YearMonthKey> = _selectedPeriod.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private val contextFlow = combine(_activeAgentId, _selectedPeriod) { id, period ->
        id to period
    }

    val incomeHeader: StateFlow<IncomePlanHeader?> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(null)
        else repo.observeIncomeHeader(agentId, p.year, p.month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val incomeEntries: StateFlow<List<IncomePlanEntry>> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(emptyList())
        else repo.observeIncomeEntries(agentId, p.year, p.month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val incomeEntriesForYear: StateFlow<List<IncomePlanEntry>> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(emptyList())
        else repo.observeIncomeEntriesForYear(agentId, p.year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailySummary: StateFlow<DailyReviewSummary?> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(null)
        else repo.observeDailySummary(agentId, p.year, p.month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyCells: StateFlow<List<DailyActivityCell>> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(emptyList())
        else repo.observeDailyCells(agentId, p.year, p.month)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyCellsForYear: StateFlow<List<DailyActivityCell>> = contextFlow.flatMapLatest { (agentId, p) ->
        if (agentId <= 0L) flowOf(emptyList())
        else repo.observeDailyCellsForYear(agentId, p.year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customHolidaysForYear: StateFlow<List<CustomHoliday>> = _selectedPeriod.flatMapLatest { p ->
        repo.observeCustomHolidaysForYear(p.year)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun bindAgent(agentId: Long) {
        if (_activeAgentId.value != agentId) {
            _activeAgentId.value = agentId
        }
    }

    fun selectPeriod(year: Int, month: Int) {
        val safeYear = year.coerceIn(SriLankaHolidays.MIN_SUPPORTED_YEAR, SriLankaHolidays.MAX_SUPPORTED_YEAR)
        val safeMonth = month.coerceIn(1, 12)
        _selectedPeriod.value = YearMonthKey(safeYear, safeMonth)
    }

    fun stepMonth(delta: Int) {
        val current = _selectedPeriod.value
        var y = current.year
        var m = current.month + delta
        while (m < 1) {
            m += 12
            y -= 1
        }
        while (m > 12) {
            m -= 12
            y += 1
        }
        if (y in SriLankaHolidays.MIN_SUPPORTED_YEAR..SriLankaHolidays.MAX_SUPPORTED_YEAR) {
            _selectedPeriod.value = YearMonthKey(y, m)
        }
    }

    fun saveIncomeHeader(
        currentIncome: Double,
        plannedLabelA: String,
        plannedAmountA: Double,
        plannedLabelB: String,
        plannedAmountB: Double,
        actualIncome: Double,
    ) {
        val agentId = _activeAgentId.value
        if (agentId <= 0L) return
        val p = _selectedPeriod.value
        val existingId = incomeHeader.value?.id ?: 0L
        viewModelScope.launch {
            repo.saveIncomeHeader(
                IncomePlanHeader(
                    id = existingId,
                    agentId = agentId,
                    year = p.year,
                    month = p.month,
                    currentIncome = currentIncome,
                    plannedLabelA = plannedLabelA.trim(),
                    plannedAmountA = plannedAmountA,
                    plannedLabelB = plannedLabelB.trim(),
                    plannedAmountB = plannedAmountB,
                    actualIncome = actualIncome,
                )
            )
            _toast.tryEmit("Income Planning (${p.year} / ${p.month}) සුරැකුණි")
        }
    }

    fun saveIncomeEntry(entry: IncomePlanEntry) {
        val agentId = _activeAgentId.value
        if (agentId <= 0L) return
        val p = _selectedPeriod.value
        val existingId = incomeEntries.value.firstOrNull { it.metricKey == entry.metricKey }?.id ?: 0L
        viewModelScope.launch {
            repo.saveIncomeEntry(
                entry.copy(
                    id = existingId,
                    agentId = agentId,
                    year = p.year,
                    month = p.month,
                )
            )
            // Automatically keep TOTAL FYP updated if user edited FYP NEW or FYP P
            if (entry.metricKey == IncomeMetrics.FYP_NEW || entry.metricKey == IncomeMetrics.FYP_P) {
                val map = incomeEntries.value.associateBy { it.metricKey }.toMutableMap()
                map[entry.metricKey] = entry
                val fypNew = map[IncomeMetrics.FYP_NEW]
                val fypP = map[IncomeMetrics.FYP_P]
                val totalExistingId = map[IncomeMetrics.TOTAL_FYP]?.id ?: 0L
                val totalEntry = IncomePlanEntry(
                    id = totalExistingId,
                    agentId = agentId,
                    year = p.year,
                    month = p.month,
                    metricKey = IncomeMetrics.TOTAL_FYP,
                    monthPlan = (fypNew?.monthPlan ?: 0.0) + (fypP?.monthPlan ?: 0.0),
                    w1Plan = (fypNew?.w1Plan ?: 0.0) + (fypP?.w1Plan ?: 0.0),
                    w1Act = (fypNew?.w1Act ?: 0.0) + (fypP?.w1Act ?: 0.0),
                    w2Plan = (fypNew?.w2Plan ?: 0.0) + (fypP?.w2Plan ?: 0.0),
                    w2Act = (fypNew?.w2Act ?: 0.0) + (fypP?.w2Act ?: 0.0),
                    w3Plan = (fypNew?.w3Plan ?: 0.0) + (fypP?.w3Plan ?: 0.0),
                    w3Act = (fypNew?.w3Act ?: 0.0) + (fypP?.w3Act ?: 0.0),
                    w4Plan = (fypNew?.w4Plan ?: 0.0) + (fypP?.w4Plan ?: 0.0),
                    w4Act = (fypNew?.w4Act ?: 0.0) + (fypP?.w4Act ?: 0.0),
                )
                repo.saveIncomeEntry(totalEntry)
            }
            _toast.tryEmit("${entry.metricKey.replace('_', ' ')} සුරැකුණි")
        }
    }

    fun saveDailySummary(
        plannerName: String,
        anbpPlan: Double,
        anbpAct: Double,
        nopPlan: Double,
        nopAct: Double,
        fynPlan: Double,
        fynAct: Double,
    ) {
        val agentId = _activeAgentId.value
        if (agentId <= 0L) return
        val p = _selectedPeriod.value
        val existingId = dailySummary.value?.id ?: 0L
        viewModelScope.launch {
            repo.saveDailySummary(
                DailyReviewSummary(
                    id = existingId,
                    agentId = agentId,
                    year = p.year,
                    month = p.month,
                    plannerName = plannerName.trim(),
                    anbpPlan = anbpPlan,
                    anbpAct = anbpAct,
                    nopPlan = nopPlan,
                    nopAct = nopAct,
                    fynPlan = fynPlan,
                    fynAct = fynAct,
                )
            )
            _toast.tryEmit("Daily Review සාරාංශය සුරැකුණි")
        }
    }

    fun saveDailyCell(activityKey: String, day: Int, count: Int) {
        val agentId = _activeAgentId.value
        if (agentId <= 0L) return
        val p = _selectedPeriod.value
        val existingId = dailyCells.value
            .firstOrNull { it.activityKey == activityKey && it.day == day }?.id ?: 0L
        viewModelScope.launch {
            repo.saveDailyCell(
                DailyActivityCell(
                    id = existingId,
                    agentId = agentId,
                    year = p.year,
                    month = p.month,
                    activityKey = activityKey,
                    day = day,
                    count = count.coerceAtLeast(0),
                )
            )
        }
    }

    fun addCustomHoliday(day: Int, name: String) {
        if (name.isBlank()) {
            _toast.tryEmit("නිවාඩු දිනයේ නම ඇතුළත් කරන්න")
            return
        }
        val p = _selectedPeriod.value
        viewModelScope.launch {
            repo.saveCustomHoliday(p.year, p.month, day, name)
            _toast.tryEmit("නිවාඩු දිනය රතුපාටින් සටහන් කළා (${SriLankaHolidays.dateKey(p.year, p.month, day)})")
        }
    }

    fun removeCustomHoliday(dateKey: String) {
        viewModelScope.launch {
            repo.deleteCustomHoliday(dateKey)
            _toast.tryEmit("අතිරේක නිවාඩු දිනය ඉවත් කළා")
        }
    }

    fun syncFromPipeline(
        customers: List<Customer>,
        calls: List<CallRecord>,
        appointments: List<AppointmentRecord>,
        visits: List<VisitRecord>,
        quotations: List<QuotationRecord>,
        proposals: List<ProposalRecord>,
        followUps: List<FollowUpRecord>,
        accepted: List<AcceptedPolicyRecord>,
    ) {
        val agentId = _activeAgentId.value
        if (agentId <= 0L) return
        val p = _selectedPeriod.value
        val prefix = String.format(Locale.US, "%04d-%02d-", p.year, p.month)
        val countsMap = mutableMapOf<Pair<String, Int>, Int>()

        fun bumpFromDateStr(activityKey: String, dateStr: String) {
            if (dateStr.startsWith(prefix) && dateStr.length >= 10) {
                val day = dateStr.substring(8, 10).toIntOrNull() ?: return
                if (day in 1..31) {
                    val k = activityKey to day
                    countsMap[k] = (countsMap[k] ?: 0) + 1
                }
            }
        }

        customers.forEach { bumpFromDateStr(DailyActivities.NAME_CALL, DateUtils.formatMillis(it.createdAt)) }
        calls.forEach { bumpFromDateStr(DailyActivities.CALLED, it.callDate) }
        appointments.forEach { bumpFromDateStr(DailyActivities.APPOINTMENTS, it.appointmentDate) }
        visits.forEach { bumpFromDateStr(DailyActivities.VISITED, it.visitDate) }
        quotations.forEach { bumpFromDateStr(DailyActivities.QUOTATIONS, it.givenDate) }
        proposals.forEach { bumpFromDateStr(DailyActivities.PROPOSAL, it.proposalDate) }
        followUps.forEach { bumpFromDateStr(DailyActivities.FOLLOW_UP, it.followUpDate) }
        accepted.forEach { bumpFromDateStr(DailyActivities.ACCEPTED, it.submitDate) }

        if (countsMap.isEmpty()) {
            _toast.tryEmit("${p.year}-${String.format(Locale.US, "%02d", p.month)} මාසයට Pipeline වාර්තා හමු නොවීය")
            return
        }

        val existingByKey = dailyCells.value.associateBy { it.activityKey to it.day }
        val toSave = countsMap.map { (key, count) ->
            DailyActivityCell(
                id = existingByKey[key]?.id ?: 0L,
                agentId = agentId,
                year = p.year,
                month = p.month,
                activityKey = key.first,
                day = key.second,
                count = count,
            )
        }

        viewModelScope.launch {
            repo.saveDailyCells(toSave)
            _toast.tryEmit("Pipeline දත්ත ${toSave.size} ක් කැලැන්ඩරයට පුරවන ලදී!")
        }
    }
}
