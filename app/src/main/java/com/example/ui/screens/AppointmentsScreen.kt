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
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentRecord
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
fun AppointmentsScreen(
    customers: List<Customer>,
    appointments: List<AppointmentRecord>,
    onBack: () -> Unit,
    onSaveAppointment: (
        customer: Customer,
        appointmentDate: String,
        rescheduledDate: String,
        notes: String,
        status: String,
    ) -> Unit,
    onOpenNotesPage: (Long) -> Unit,
    onDeleteAppointment: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.APPOINTMENTS.title,
                subtitle = "${appointments.size} හමුවීම් වේලාවන්",
                accentColor = PipelineStage.APPOINTMENTS.accent,
                icon = PipelineStage.APPOINTMENTS.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව Appointment") },
                containerColor = PipelineStage.APPOINTMENTS.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("appointments_add_fab"),
            )
        },
    ) { padding ->
        if (appointments.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් Appointments නොමැත",
                subtitle = "Called පිටුවෙන් ස්වයංක්‍රීයව හෝ + බොත්තමෙන් හමුවීම් එක් කරන්න.",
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
                items(appointments, key = { it.id }) { appt ->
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
                                    code = appt.customerCode,
                                    accent = PipelineStage.APPOINTMENTS.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = appt.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = appt.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("දුරකථන: ${appt.customerPhone}", style = MaterialTheme.typography.bodyMedium)
                            Text("හමුවීමේ දිනය: ${appt.appointmentDate}", style = MaterialTheme.typography.bodySmall)
                            if (appt.rescheduledDate.isNotBlank()) {
                                Text(
                                    text = "වෙනස් කළ නව දිනය: ${appt.rescheduledDate}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                            if (appt.discussionNotes.isNotBlank()) {
                                Text(
                                    text = appt.discussionNotes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    color = PipelineStage.APPOINTMENTS.accent.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp),
                                ) {
                                    Text(
                                        text = appt.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PipelineStage.APPOINTMENTS.accent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Row {
                                    Button(
                                        onClick = { onOpenNotesPage(appt.id) },
                                        modifier = Modifier.testTag("open_notes_${appt.id}"),
                                    ) {
                                        Icon(Icons.Rounded.EditNote, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("සටහන් පිටුව")
                                    }
                                    IconButton(onClick = { onDeleteAppointment(appt.id) }) {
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
    }

    if (showDialog) {
        var selectedCustomer by remember { mutableStateOf<Customer?>(null) }
        var appointmentDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var rescheduledDate by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        var status by remember { mutableStateOf("Scheduled") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Appointment") },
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
                        label = "Appointment දිනය",
                        value = appointmentDate,
                        onDateSelected = { appointmentDate = it },
                        testTag = "appointment_date_field",
                    )
                    DatePickerField(
                        label = "නැවත හමුවිය හැකි වෙනත් දිනය",
                        value = rescheduledDate,
                        onDateSelected = { rescheduledDate = it },
                        testTag = "rescheduled_date_field",
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Scheduled", "Rescheduled", "Done").forEach { option ->
                            FilterChip(
                                selected = status == option,
                                onClick = { status = option },
                                label = { Text(option) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("සාකච්ඡා කරුණු") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCustomer?.let { c ->
                            onSaveAppointment(c, appointmentDate, rescheduledDate, notes, status)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null,
                    modifier = Modifier.testTag("appointment_save_button"),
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
