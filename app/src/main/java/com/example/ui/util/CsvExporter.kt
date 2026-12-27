package com.example.ui.util

import android.content.Context
import android.net.Uri
import com.example.data.AcceptedPolicyRecord
import com.example.data.AppointmentRecord
import com.example.data.CallRecord
import com.example.data.Customer
import com.example.data.FollowUpRecord
import com.example.data.PolicyYearStatus
import com.example.data.ProposalRecord
import com.example.data.QuotationRecord
import com.example.data.VisitRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

object CsvExporter {

    private fun esc(value: String): String {
        val safe = if (value.startsWith("=") || value.startsWith("@") || value.startsWith("\t") || value.startsWith("\r")) {
            "'$value"
        } else {
            value
        }
        return "\"" + safe.replace("\"", "\"\"") + "\""
    }

    private fun row(vararg cols: String): String = cols.joinToString(",") { esc(it) }

    fun buildFullReportCsv(
        agentName: String,
        customers: List<Customer>,
        calls: List<CallRecord>,
        appointments: List<AppointmentRecord>,
        visits: List<VisitRecord>,
        quotations: List<QuotationRecord>,
        proposals: List<ProposalRecord>,
        followUps: List<FollowUpRecord>,
        accepted: List<AcceptedPolicyRecord>,
        premiumYear: Int,
        premiumStatuses: List<PolicyYearStatus>,
    ): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel on Windows displays Sinhala text correctly
        sb.append('\uFEFF')

        sb.appendLine(row("Agent Activity Report", agentName))
        sb.appendLine()

        // Stage 1: Namer Call
        sb.appendLine(row("1. NAMER CALL (CUSTOMERS)", "Count: ${customers.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Address", "Note"))
        customers.forEach {
            sb.appendLine(row(it.customerCode, it.name, it.phone, it.address, it.note))
        }
        sb.appendLine()

        // Stage 2: Called
        sb.appendLine(row("2. CALLED", "Count: ${calls.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Call Date", "Contacted Date", "Next Call Date", "Note"))
        calls.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.callDate, it.contactedDate, it.nextCallDate, it.note))
        }
        sb.appendLine()

        // Stage 3: Appointments
        sb.appendLine(row("3. APPOINTMENTS", "Count: ${appointments.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Date", "Rescheduled", "Status", "Discussion Notes"))
        appointments.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.appointmentDate, it.rescheduledDate, it.status, it.discussionNotes))
        }
        sb.appendLine()

        // Stage 4: Visited
        sb.appendLine(row("4. VISITED", "Count: ${visits.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Visit Date", "Visit Time", "Discussion Notes"))
        visits.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.visitDate, it.visitTime, it.discussionNotes))
        }
        sb.appendLine()

        // Stage 5: Quotations
        sb.appendLine(row("5. QUOTATIONS", "Count: ${quotations.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Quotation No", "Premium (Rs.)", "Given Date", "Note"))
        quotations.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.quotationNo, it.premiumAmount, it.givenDate, it.note))
        }
        sb.appendLine()

        // Stage 6: Proposal
        sb.appendLine(row("6. PROPOSAL", "Count: ${proposals.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Proposal Date", "Note"))
        proposals.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.proposalDate, it.note))
        }
        sb.appendLine()

        // Stage 7: Follow Up
        sb.appendLine(row("7. FOLLOW UP", "Count: ${followUps.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "First Visit", "Follow Up Date", "Note"))
        followUps.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.firstVisitDate, it.followUpDate, it.note))
        }
        sb.appendLine()

        // Stage 8: Accepted
        sb.appendLine(row("8. ACCEPTED POLICIES", "Count: ${accepted.size}"))
        sb.appendLine(row("Code", "Name", "Phone", "Address", "Policy No", "Submit Date", "Note"))
        accepted.forEach {
            sb.appendLine(row(it.customerCode, it.customerName, it.customerPhone, it.customerAddress, it.policyNo, it.submitDate, it.note))
        }
        sb.appendLine()

        // Policy Premium Card (selected year)
        sb.appendLine(row("POLICY PREMIUM CARD ($premiumYear)", "Count: ${premiumStatuses.size}"))
        sb.appendLine(
            row(
                "Policy No", "Customer Name", "Mode", "Premium (Rs.)",
                "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
                "JUL", "AUG", "SEP", "OCT", "NOV", "DEC",
                "Total Collected", "Arrears (Due)"
            )
        )
        premiumStatuses.forEach { st ->
            val monthValues = (1..12).map { m ->
                val paid = st.paymentsByMonth[m]?.paidAmount ?: 0.0
                if (paid > 0.0) String.format(java.util.Locale.US, "%.2f", paid) else ""
            }.toTypedArray()
            sb.appendLine(
                row(
                    st.policy.policyNo,
                    st.policy.holderName,
                    st.policy.paymentMode.shortLabel,
                    String.format(java.util.Locale.US, "%.2f", st.policy.premiumAmount),
                    *monthValues,
                    String.format(java.util.Locale.US, "%.2f", st.totalCollected),
                    String.format(java.util.Locale.US, "%.2f", st.arrearsAmount),
                )
            )
        }

        return sb.toString()
    }

    suspend fun writeCsvToUri(context: Context, uri: Uri, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                        writer.write(content)
                        writer.flush()
                    }
                } ?: error("Cannot open output file")
            }
        }
}
