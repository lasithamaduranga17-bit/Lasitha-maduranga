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
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AcceptedPolicyRecord
import com.example.data.Customer
import com.example.data.DateUtils
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.CustomerPickerField
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun AcceptedScreen(
    customers: List<Customer>,
    policies: List<AcceptedPolicyRecord>,
    onBack: () -> Unit,
    onSaveAccepted: (
        customer: Customer,
        address: String,
        policyNo: String,
        submitDate: String,
        note: String,
    ) -> Unit,
    onDeleteAccepted: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.ACCEPTED.title,
                subtitle = "${policies.size} අනුමත පොලිසි",
                accentColor = PipelineStage.ACCEPTED.accent,
                icon = PipelineStage.ACCEPTED.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව පොලිසියක්") },
                containerColor = PipelineStage.ACCEPTED.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("accepted_add_fab"),
            )
        },
    ) { padding ->
        if (policies.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් අනුමත පොලිසි නොමැත",
                subtitle = "පොලිසි අංකය (Policy No), ලිපිනය සහ Submit Date මෙහි සටහන් කරන්න.",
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
                items(policies, key = { it.id }) { policy ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, PipelineStage.ACCEPTED.accent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CustomerCodeBadge(
                                    code = policy.customerCode,
                                    accent = PipelineStage.ACCEPTED.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = policy.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Accepted",
                                    tint = PipelineStage.ACCEPTED.accent,
                                )
                                PhoneDialButton(phone = policy.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = PipelineStage.ACCEPTED.accent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Text(
                                    text = "Policy No: ${policy.policyNo}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PipelineStage.ACCEPTED.accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("දුරකථන: ${policy.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                            if (policy.customerAddress.isNotBlank()) {
                                Text(
                                    "ලිපිනය: ${policy.customerAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                "Submit Date: ${policy.submitDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            if (policy.note.isNotBlank()) {
                                Text(
                                    text = policy.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                IconButton(onClick = { onDeleteAccepted(policy.id) }) {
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
        var address by remember { mutableStateOf("") }
        var policyNo by remember { mutableStateOf("") }
        var submitDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Accepted පොලිසිය") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CustomerPickerField(
                        customers = customers,
                        selectedCustomer = selectedCustomer,
                        onCustomerSelected = { c ->
                            selectedCustomer = c
                            if (address.isBlank()) address = c.address
                        },
                    )
                    OutlinedTextField(
                        value = policyNo,
                        onValueChange = { policyNo = it },
                        label = { Text("Policy Number *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("accepted_policy_no_input"),
                    )
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it },
                        label = { Text("ලිපිනය") },
                        modifier = Modifier.fillMaxWidth().testTag("accepted_address_input"),
                    )
                    DatePickerField(
                        label = "Submit Date",
                        value = submitDate,
                        onDateSelected = { submitDate = it },
                        testTag = "accepted_submit_date_field",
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
                            onSaveAccepted(c, address, policyNo, submitDate, note)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null && policyNo.isNotBlank(),
                    modifier = Modifier.testTag("accepted_save_button"),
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
