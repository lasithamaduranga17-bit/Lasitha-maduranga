package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "agent_accounts",
    indices = [Index(value = ["email"], unique = true)]
)
data class AgentAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val email: String,
    val passwordHash: String,
    val passwordSalt: String,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "customers",
    indices = [Index(value = ["customerCode"], unique = true), Index(value = ["agentId"])]
)
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerCode: String,
    val name: String,
    val address: String,
    val phone: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "call_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class CallRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val callDate: String,
    val contactedDate: String = "",
    val nextCallDate: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "appointment_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class AppointmentRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val appointmentDate: String,
    val rescheduledDate: String = "",
    val discussionNotes: String = "",
    val status: String = "Scheduled",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "visit_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class VisitRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val visitDate: String,
    val visitTime: String,
    val discussionNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quotation_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class QuotationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val quotationNo: String,
    val premiumAmount: String,
    val givenDate: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "proposal_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class ProposalRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val proposalDate: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "follow_up_records", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class FollowUpRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val firstVisitDate: String,
    val followUpDate: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "accepted_policies", indices = [Index(value = ["agentId"]), Index(value = ["customerId"])])
data class AcceptedPolicyRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val customerId: Long,
    val customerCode: String,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val policyNo: String,
    val submitDate: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "alert_reports", indices = [Index(value = ["agentId"])])
data class AlertReport(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val agentId: Long,
    val agentName: String,
    val agentEmail: String,
    val title: String,
    val description: String,
    val severity: String = "WARNING",
    val isResolved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "app_update_notices")
data class AppUpdateNotice(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val versionName: String,
    val title: String,
    val message: String,
    val publishedBy: String,
    val publishedAt: Long = System.currentTimeMillis(),
)
