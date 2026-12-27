package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PremiumRepository(private val dao: AppDao) {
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

    fun observePolicies(agentId: Long, isAdmin: Boolean): Flow<List<PremiumPolicy>> =
        dao.observePremiumPolicies(agentId, isAdmin)

    fun observePaymentsForYear(agentId: Long, isAdmin: Boolean, year: Int): Flow<List<PremiumPayment>> =
        dao.observePremiumPaymentsForYear(agentId, isAdmin, year)

    suspend fun savePolicy(policy: PremiumPolicy): Long = withContext(Dispatchers.IO) {
        val id = dao.upsertPremiumPolicy(policy)
        val action = if (policy.id == 0L) "CREATE" else "UPDATE"
        enqueue("PREMIUM_POLICY", "$id", action, "${policy.policyNo} - ${policy.holderName}")
        id
    }

    suspend fun deletePolicy(policyId: Long) = withContext(Dispatchers.IO) {
        dao.deletePaymentsForPolicy(policyId)
        dao.deletePremiumPolicy(policyId)
        enqueue("PREMIUM_POLICY", "$policyId", "DELETE", "Policy #$policyId removed")
    }

    suspend fun savePayment(payment: PremiumPayment) = withContext(Dispatchers.IO) {
        if (payment.paidAmount <= 0.0) {
            dao.deletePremiumPayment(payment.policyId, payment.year, payment.month)
            enqueue("PREMIUM_PAYMENT", "${payment.policyId}-${payment.year}-${payment.month}", "DELETE", "Cleared ${payment.year}-${payment.month}")
        } else {
            dao.upsertPremiumPayment(payment)
            enqueue("PREMIUM_PAYMENT", "${payment.policyId}-${payment.year}-${payment.month}", "UPDATE", "Paid Rs.${payment.paidAmount} (${payment.year}-${payment.month})")
        }
    }

    suspend fun clearPayment(policyId: Long, year: Int, month: Int) = withContext(Dispatchers.IO) {
        dao.deletePremiumPayment(policyId, year, month)
        enqueue("PREMIUM_PAYMENT", "$policyId-$year-$month", "DELETE", "Cleared $year-$month")
    }
}
