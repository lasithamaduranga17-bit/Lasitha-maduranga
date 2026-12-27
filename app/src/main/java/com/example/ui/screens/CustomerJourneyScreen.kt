package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcceptedPolicyRecord
import com.example.data.AppointmentRecord
import com.example.data.CallRecord
import com.example.data.Customer
import com.example.data.FollowUpRecord
import com.example.data.ProposalRecord
import com.example.data.QuotationRecord
import com.example.data.VisitRecord
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun CustomerJourneyScreen(
    customer: Customer,
    calls: List<CallRecord>,
    appointments: List<AppointmentRecord>,
    visits: List<VisitRecord>,
    quotations: List<QuotationRecord>,
    proposals: List<ProposalRecord>,
    followUps: List<FollowUpRecord>,
    accepted: List<AcceptedPolicyRecord>,
    onBack: () -> Unit,
    onOpenAppointmentNotes: (Long) -> Unit,
) {
    Scaffold(
        topBar = {
            PipelineTopBar(
                title = customer.name,
                subtitle = "පාරිභෝගික ගමන් මග • ${customer.customerCode}",
                accentColor = MaterialTheme.colorScheme.primary,
                icon = Icons.Rounded.Timeline,
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            CustomerCodeBadge(
                                code = customer.customerCode,
                                accent = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = customer.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "දුරකථන: ${customer.phone}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            if (customer.address.isNotBlank()) {
                                Text(
                                    text = "ලිපිනය: ${customer.address}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                )
                            }
                            if (customer.note.isNotBlank()) {
                                Text(
                                    text = "සටහන: ${customer.note}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                        }
                        PhoneDialButton(phone = customer.phone)
                    }
                }
            }

            item {
                JourneySectionCard(
                    title = "Called (${calls.size})",
                    accent = PipelineStage.CALLED.accent,
                    lines = calls.map {
                        "ඇමතූ දිනය: ${it.callDate} | සම්බන්ධ වූ: ${it.contactedDate.ifBlank { "-" }} | නැවත: ${it.nextCallDate.ifBlank { "-" }}\n${it.note}".trim()
                    },
                )
            }

            item {
                JourneySectionCard(
                    title = "Appointments (${appointments.size})",
                    accent = PipelineStage.APPOINTMENTS.accent,
                    lines = appointments.map {
                        "දිනය: ${it.appointmentDate} (${it.status})" +
                            (if (it.rescheduledDate.isNotBlank()) " → නව දිනය: ${it.rescheduledDate}" else "") +
                            if (it.discussionNotes.isNotBlank()) "\n${it.discussionNotes}" else ""
                    },
                    actionLabel = if (appointments.isNotEmpty()) "සටහන් විවෘත කරන්න" else null,
                    onAction = if (appointments.isNotEmpty()) {
                        { onOpenAppointmentNotes(appointments.first().id) }
                    } else null,
                )
            }

            item {
                JourneySectionCard(
                    title = "Visited (${visits.size})",
                    accent = PipelineStage.VISITED.accent,
                    lines = visits.map {
                        "${it.visitDate} • ${it.visitTime}\n${it.discussionNotes}".trim()
                    },
                )
            }

            item {
                JourneySectionCard(
                    title = "Quotations (${quotations.size})",
                    accent = PipelineStage.QUOTATIONS.accent,
                    lines = quotations.map {
                        "No: ${it.quotationNo} | රු. ${it.premiumAmount.ifBlank { "-" }} | ${it.givenDate}\n${it.note}".trim()
                    },
                )
            }

            item {
                JourneySectionCard(
                    title = "Proposal (${proposals.size})",
                    accent = PipelineStage.PROPOSAL.accent,
                    lines = proposals.map { "${it.proposalDate}\n${it.note}".trim() },
                )
            }

            item {
                JourneySectionCard(
                    title = "Follow Up (${followUps.size})",
                    accent = PipelineStage.FOLLOW_UP.accent,
                    lines = followUps.map {
                        "පළමු: ${it.firstVisitDate.ifBlank { "-" }} | Follow Up: ${it.followUpDate}\n${it.note}".trim()
                    },
                )
            }

            item {
                JourneySectionCard(
                    title = "Accepted (${accepted.size})",
                    accent = PipelineStage.ACCEPTED.accent,
                    lines = accepted.map {
                        "Policy No: ${it.policyNo} | Submit: ${it.submitDate}\n${it.note}".trim()
                    },
                )
            }
        }
    }
}

@Composable
private fun JourneySectionCard(
    title: String,
    accent: Color,
    lines: List<String>,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accent.copy(alpha = if (lines.isEmpty()) 0.16f else 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                )
                if (actionLabel != null && onAction != null) {
                    androidx.compose.material3.TextButton(onClick = onAction) {
                        Text(actionLabel)
                    }
                }
            }
            if (lines.isEmpty()) {
                Text(
                    text = "තවමත් වාර්තා නොමැත.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                lines.forEachIndexed { idx, line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                    if (idx < lines.lastIndex) {
                        Spacer(modifier = Modifier.width(1.dp))
                        androidx.compose.material3.HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}
