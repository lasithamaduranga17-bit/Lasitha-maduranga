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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.Customer
import com.example.data.DateUtils
import com.example.data.FollowUpRecord
import com.example.data.ProposalRecord
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.CustomerPickerField
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun ProposalScreen(
    customers: List<Customer>,
    proposals: List<ProposalRecord>,
    onBack: () -> Unit,
    onSaveProposal: (customer: Customer, date: String, note: String) -> Unit,
    onDeleteProposal: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.PROPOSAL.title,
                subtitle = "${proposals.size} යෝජනා පෝරම",
                accentColor = PipelineStage.PROPOSAL.accent,
                icon = PipelineStage.PROPOSAL.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව Proposal") },
                containerColor = PipelineStage.PROPOSAL.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("proposal_add_fab"),
            )
        },
    ) { padding ->
        if (proposals.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් Proposals නොමැත",
                subtitle = "පාරිභෝගිකයාගේ නම, දුරකථන අංකය, දිනය සහ සටහන මෙහි එක් කරන්න.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
            ) {
                items(proposals, key = { it.id }) { p ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CustomerCodeBadge(
                                    code = p.customerCode,
                                    accent = PipelineStage.PROPOSAL.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = p.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = p.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("දුරකථන: ${p.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "දිනය: ${p.proposalDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PipelineStage.PROPOSAL.accent,
                            )
                            if (p.note.isNotBlank()) {
                                Text(
                                    text = p.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                IconButton(onClick = { onDeleteProposal(p.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
        var proposalDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Proposal") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CustomerPickerField(
                        customers = customers,
                        selectedCustomer = selectedCustomer,
                        onCustomerSelected = { selectedCustomer = it },
                    )
                    DatePickerField(
                        label = "දිනය",
                        value = proposalDate,
                        onDateSelected = { proposalDate = it },
                        testTag = "proposal_date_field",
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("සටහන") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCustomer?.let { c ->
                            onSaveProposal(c, proposalDate, note)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null,
                    modifier = Modifier.testTag("proposal_save_button"),
                ) {
                    Text("සුරකින්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("අවලංගු කරන්න")
                }
            },
        )
    }
}

@Composable
fun FollowUpScreen(
    customers: List<Customer>,
    followUps: List<FollowUpRecord>,
    onBack: () -> Unit,
    onSaveFollowUp: (
        customer: Customer,
        firstVisitDate: String,
        followUpDate: String,
        note: String,
    ) -> Unit,
    onDeleteFollowUp: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.FOLLOW_UP.title,
                subtitle = "${followUps.size} පසු විපරම්",
                accentColor = PipelineStage.FOLLOW_UP.accent,
                icon = PipelineStage.FOLLOW_UP.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව Follow Up") },
                containerColor = PipelineStage.FOLLOW_UP.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("followup_add_fab"),
            )
        },
    ) { padding ->
        if (followUps.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් Follow Up වාර්තා නොමැත",
                subtitle = "පළමු හමුවීමේ දිනය සහ පසු විපරම් දිනය මෙහි සටහන් කරන්න.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 96.dp),
            ) {
                items(followUps, key = { it.id }) { fu ->
                    val overdue = DateUtils.isPastDate(fu.followUpDate)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CustomerCodeBadge(
                                    code = fu.customerCode,
                                    accent = PipelineStage.FOLLOW_UP.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = fu.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = fu.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("දුරකථන: ${fu.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                            if (fu.firstVisitDate.isNotBlank()) {
                                Text(
                                    "පළමු හමුවූ දිනය: ${fu.firstVisitDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            Text(
                                text = "Follow Up දිනය: ${fu.followUpDate}" + if (overdue) " (ප්‍රමාදයි)" else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (overdue) MaterialTheme.colorScheme.error else PipelineStage.FOLLOW_UP.accent,
                            )
                            if (fu.note.isNotBlank()) {
                                Text(
                                    text = fu.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                IconButton(onClick = { onDeleteFollowUp(fu.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
        var firstVisitDate by remember { mutableStateOf("") }
        var followUpDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Follow Up") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CustomerPickerField(
                        customers = customers,
                        selectedCustomer = selectedCustomer,
                        onCustomerSelected = { selectedCustomer = it },
                    )
                    DatePickerField(
                        label = "පළමු හමුවූ දිනය",
                        value = firstVisitDate,
                        onDateSelected = { firstVisitDate = it },
                        testTag = "first_visit_date_field",
                    )
                    DatePickerField(
                        label = "Follow Up දිනය",
                        value = followUpDate,
                        onDateSelected = { followUpDate = it },
                        testTag = "followup_date_field",
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("සටහන") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCustomer?.let { c ->
                            onSaveFollowUp(c, firstVisitDate, followUpDate, note)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null,
                    modifier = Modifier.testTag("followup_save_button"),
                ) {
                    Text("සුරකින්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("අවලංගු කරන්න")
                }
            },
        )
    }
}
