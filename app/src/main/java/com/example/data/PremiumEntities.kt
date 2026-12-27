package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Calendar

enum class PaymentMode(
    val code: String,
    val shortLabel: String,
    val sinhalaLabel: String,
    val stepMonths: Int,
) {
    MONTHLY("MONTHLY", "M", "මාසික", 1),
    QUARTERLY("QUARTERLY", "Q", "කාර්තුමය", 3),
    HALF_YEARLY("HALF_YEARLY", "H", "අර්ධ වාර්ෂික", 6),
    YEARLY("YEARLY", "Y", "වාර්ෂික", 12);

    companion object {
        fun fromCode(code: String): PaymentMode =
            entries.firstOrNull { it.code == code } ?: MONTHLY
    }
}

@Entity(
    tableName = "premium_policies",
    indices = [Index(value = ["agentId"]), Index(value = ["policyNo"])],
)
data class PremiumPolicy(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val policyNo: String,
    val holderName: String,
    val phone: String = "",
    val mode: String = PaymentMode.MONTHLY.code,
    val premiumAmount: Double = 0.0,
    val startMonth: Int = 1,
    val startYear: Int = 2026,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val paymentMode: PaymentMode
        get() = PaymentMode.fromCode(mode)

    fun isDueInMonth(year: Int, month: Int): Boolean {
        if (year < startYear) return false
        if (year == startYear && month < startMonth) return false
        val totalMonthsFromStart = (year - startYear) * 12 + (month - startMonth)
        return totalMonthsFromStart % paymentMode.stepMonths == 0
    }
}

@Entity(
    tableName = "premium_payments",
    indices = [Index(value = ["policyId", "year", "month"], unique = true), Index(value = ["agentId", "year"])],
)
data class PremiumPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val policyId: Long,
    val agentId: Long,
    val year: Int,
    val month: Int,
    val paidAmount: Double = 0.0,
    val paidDate: String = "",
    val note: String = "",
)

data class PolicyYearStatus(
    val policy: PremiumPolicy,
    val year: Int,
    val paymentsByMonth: Map<Int, PremiumPayment>,
    val totalCollected: Double,
    val expectedDueToDate: Double,
    val arrearsAmount: Double,
    val missedMonthsCount: Int,
    val annualExpected: Double,
)

object PremiumCalculator {
    val MONTH_SHORT = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    val MONTH_INITIAL = listOf("J", "F", "M", "A", "M", "J", "J", "A", "S", "O", "N", "D")

    fun computeStatus(
        policy: PremiumPolicy,
        year: Int,
        payments: List<PremiumPayment>,
        todayCal: Calendar = Calendar.getInstance(),
    ): PolicyYearStatus {
        val currentYear = todayCal.get(Calendar.YEAR)
        val currentMonth = todayCal.get(Calendar.MONTH) + 1
        val paymentsMap = payments.associateBy { it.month }

        val maxDueMonth = when {
            year < currentYear -> 12
            year == currentYear -> currentMonth
            else -> 0
        }

        var expectedDueToDate = 0.0
        var annualExpected = 0.0
        var totalCollected = 0.0
        var missedMonths = 0

        for (m in 1..12) {
            val paid = paymentsMap[m]?.paidAmount ?: 0.0
            totalCollected += paid
            val isDue = policy.isDueInMonth(year, m)
            if (isDue) {
                annualExpected += policy.premiumAmount
                if (m <= maxDueMonth) {
                    expectedDueToDate += policy.premiumAmount
                    if (paid + 0.01 < policy.premiumAmount) {
                        missedMonths++
                    }
                }
            }
        }

        val arrears = (expectedDueToDate - totalCollected).coerceAtLeast(0.0)
        return PolicyYearStatus(
            policy = policy,
            year = year,
            paymentsByMonth = paymentsMap,
            totalCollected = totalCollected,
            expectedDueToDate = expectedDueToDate,
            arrearsAmount = arrears,
            missedMonthsCount = missedMonths,
            annualExpected = annualExpected,
        )
    }
}
