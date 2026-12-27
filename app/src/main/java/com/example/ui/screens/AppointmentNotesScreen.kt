package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppointmentRecord
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.DatePickerField
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun AppointmentNotesScreen(
    appointment: AppointmentRecord,
    onBack: () -> Unit,
    onSave: (AppointmentRecord) -> Unit,
) {
    var rescheduledDate by remember(appointment.id) { mutableStateOf(appointment.rescheduledDate) }
    var status by remember(appointment.id) { mutableStateOf(appointment.status) }
    var discussionNotes by remember(appointment.id) { mutableStateOf(appointment.discussionNotes) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = "සාකච්ඡා සටහන්",
                subtitle = "${appointment.customerCode} • ${appointment.customerName}",
                accentColor = PipelineStage.APPOINTMENTS.accent,
                icon = Icons.Rounded.EditNote,
                onBack = onBack,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        CustomerCodeBadge(
                            code = appointment.customerCode,
                            accent = PipelineStage.APPOINTMENTS.accent,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = appointment.customerName,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "දුරකථන: ${appointment.customerPhone}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "මුල් Appointment දිනය: ${appointment.appointmentDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    PhoneDialButton(phone = appointment.customerPhone)
                }
            }

            DatePickerField(
                label = "නැවත හමුවීමේ දිනය (හදිසි වෙනසකදී)",
                value = rescheduledDate,
                onDateSelected = { rescheduledDate = it },
                testTag = "notes_reschedule_date",
            )

            Column {
                Text(
                    text = "තත්ත්වය",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(bottom = 6.dp),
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
            }

            OutlinedTextField(
                value = discussionNotes,
                onValueChange = { discussionNotes = it },
                label = { Text("සාකච්ඡා කළ කරුණු සහ වැදගත් තොරතුරු") },
                placeholder = { Text("පාරිභෝගිකයා සමග සාකච්ඡා කළ වැදගත් කරුණු මෙහි සටහන් කරන්න...") },
                minLines = 7,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("appointment_notes_editor"),
            )

            Button(
                onClick = {
                    onSave(
                        appointment.copy(
                            rescheduledDate = rescheduledDate.trim(),
                            status = status,
                            discussionNotes = discussionNotes.trim(),
                        )
                    )
                    onBack()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("appointment_notes_save_button"),
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("සටහන් සුරකින්න")
            }
        }
    }
}
