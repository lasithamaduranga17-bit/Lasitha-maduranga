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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import com.example.data.CallRecord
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
fun CalledScreen(
    customers: List<Customer>,
    calls: List<CallRecord>,
    onBack: () -> Unit,
    onSaveCall: (
        customer: Customer,
        callDate: String,
        contactedDate: String,
        nextCallDate: String,
        note: String,
        createAppointment: Boolean,
    ) -> Unit,
    onDeleteCall: (Long) -> Unit,
    onNavigateAppointments: () -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.CALLED.title,
                subtitle = "${calls.size} ඇමතුම් වාර්තා",
                accentColor = PipelineStage.CALLED.accent,
                icon = PipelineStage.CALLED.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("ඇමතුමක් එක් කරන්න") },
                containerColor = PipelineStage.CALLED.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("called_add_fab"),
            )
        },
    ) { padding ->
        if (calls.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් ඇමතුම් වාර්තා නොමැත",
                subtitle = "Namer Call හි සිටින පාරිභෝගිකයන්ට ඇමතූ විස්තර මෙහි සටහන් කරන්න.",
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
                items(calls, key = { it.id }) { call ->
                    val overdue = DateUtils.isPastDate(call.nextCallDate)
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
                                    code = call.customerCode,
                                    accent = PipelineStage.CALLED.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = call.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = call.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("දුරකථන: ${call.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                            Text("ඇමතූ දිනය: ${call.callDate}", style = MaterialTheme.typography.bodySmall)
                            if (call.contactedDate.isNotBlank()) {
                                Text(
                                    "සම්බන්ධ වූ දිනය: ${call.contactedDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            if (call.nextCallDate.isNotBlank()) {
                                Text(
                                    text = "නැවත ඇමතීම: ${call.nextCallDate}" + if (overdue) " (ප්‍රමාදයි)" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                                )
                            }
                            if (call.note.isNotBlank()) {
                                Text(
                                    text = call.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(onClick = onNavigateAppointments) {
                                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Appointments")
                                }
                                IconButton(onClick = { onDeleteCall(call.id) }) {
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
        var callDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var contactedDate by remember { mutableStateOf("") }
        var nextCallDate by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var autoCreateAppt by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව ඇමතුම් වාර්තාව") },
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
                        label = "කෝල් කළ දිනය",
                        value = callDate,
                        onDateSelected = { callDate = it },
                        testTag = "call_date_field",
                    )
                    DatePickerField(
                        label = "සම්බන්ධ වූ දිනය",
                        value = contactedDate,
                        onDateSelected = { contactedDate = it },
                        testTag = "contacted_date_field",
                    )
                    DatePickerField(
                        label = "නැවත සම්බන්ධ වන දිනය",
                        value = nextCallDate,
                        onDateSelected = { nextCallDate = it },
                        testTag = "next_call_date_field",
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("සටහන") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = autoCreateAppt,
                            onCheckedChange = { autoCreateAppt = it },
                        )
                        Text(
                            text = "Appointments වෙත ස්වයංක්‍රීයව දිනය යවන්න",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCustomer?.let { c ->
                            onSaveCall(c, callDate, contactedDate, nextCallDate, note, autoCreateAppt)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null,
                    modifier = Modifier.testTag("call_save_button"),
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
