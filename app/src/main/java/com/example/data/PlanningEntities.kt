package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

object IncomeMetrics {
    const val NOP = "NOP"
    const val ANBP = "ANBP"
    const val FP = "FP"
    const val FYP_NEW = "FYP_NEW"
    const val FYP_P = "FYP_P"
    const val TOTAL_FYP = "TOTAL_FYP"
    const val RENEWAL = "RENEWAL"
    const val REVIVAL = "REVIVAL"
    const val GWP = "GWP"

    val ORDERED_ROWS: List<Pair<String, String>> = listOf(
        NOP to "NOP",
        ANBP to "ANBP",
        FP to "FP",
        FYP_NEW to "FYP NEW",
        FYP_P to "FYP P",
        TOTAL_FYP to "TOTAL FYP",
        RENEWAL to "RENEWAL",
        REVIVAL to "REVIVAL",
        GWP to "GWP",
    )
}

object DailyActivities {
    const val NAME_CALL = "NAME_CALL"
    const val CALLED = "CALLED"
    const val APPOINTMENTS = "APPOINTMENTS"
    const val VISITED = "VISITED"
    const val QUOTATIONS = "QUOTATIONS"
    const val PROPOSAL = "PROPOSAL"
    const val FOLLOW_UP = "FOLLOW_UP"
    const val ACCEPTED = "ACCEPTED"
    const val REFERRALS = "REFERRALS"

    val ORDERED_ROWS: List<Pair<String, String>> = listOf(
        NAME_CALL to "Name call",
        CALLED to "Called",
        APPOINTMENTS to "Appointments",
        VISITED to "Visited",
        QUOTATIONS to "Quotations",
        PROPOSAL to "Proposal",
        FOLLOW_UP to "Follow Up",
        ACCEPTED to "Accepted",
        REFERRALS to "Referrals",
    )
}

@Entity(
    tableName = "income_plan_headers",
    indices = [Index(value = ["agentId", "year", "month"], unique = true)],
)
data class IncomePlanHeader(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val year: Int,
    val month: Int,
    val currentIncome: Double = 0.0,
    val plannedLabelA: String = "",
    val plannedAmountA: Double = 0.0,
    val plannedLabelB: String = "",
    val plannedAmountB: Double = 0.0,
    val actualIncome: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "income_plan_entries",
    indices = [Index(value = ["agentId", "year", "month", "metricKey"], unique = true)],
)
data class IncomePlanEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val year: Int,
    val month: Int,
    val metricKey: String,
    val monthPlan: Double = 0.0,
    val w1Plan: Double = 0.0,
    val w1Act: Double = 0.0,
    val w2Plan: Double = 0.0,
    val w2Act: Double = 0.0,
    val w3Plan: Double = 0.0,
    val w3Act: Double = 0.0,
    val w4Plan: Double = 0.0,
    val w4Act: Double = 0.0,
) {
    val monthAct: Double
        get() = w1Act + w2Act + w3Act + w4Act

    val achievementPercent: Double
        get() = if (monthPlan > 0.0) (monthAct / monthPlan) * 100.0 else 0.0
}

@Entity(
    tableName = "daily_review_summaries",
    indices = [Index(value = ["agentId", "year", "month"], unique = true)],
)
data class DailyReviewSummary(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val year: Int,
    val month: Int,
    val plannerName: String = "",
    val anbpPlan: Double = 0.0,
    val anbpAct: Double = 0.0,
    val nopPlan: Double = 0.0,
    val nopAct: Double = 0.0,
    val fynPlan: Double = 0.0,
    val fynAct: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "daily_activity_cells",
    indices = [Index(value = ["agentId", "year", "month", "activityKey", "day"], unique = true)],
)
data class DailyActivityCell(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val year: Int,
    val month: Int,
    val activityKey: String,
    val day: Int,
    val count: Int = 0,
)

@Entity(
    tableName = "custom_holidays",
    indices = [Index(value = ["dateKey"], unique = true)],
)
data class CustomHoliday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String, // YYYY-MM-DD
    val year: Int,
    val month: Int,
    val day: Int,
    val name: String,
)
