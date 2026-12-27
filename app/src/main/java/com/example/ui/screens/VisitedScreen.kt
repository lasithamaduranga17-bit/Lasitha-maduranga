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
import androidx.compose.material.icons.rounded.Schedule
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
import com.example.data.VisitRecord
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.CustomerPickerField
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun VisitedScreen(
    customers: List<Customer>,
    visits: List<VisitRecord>,
    onBack: () -> Unit,
    onSaveVisit: (customer: Customer, visitDate: String, visitTime: String, notes: String) -> Unit,
    onDeleteVisit: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.VISITED.title,
                subtitle = "${visits.size} හමුවීම් සටහන්",
                accentColor = PipelineStage.VISITED.accent,
                icon = PipelineStage.VISITED.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව හමුවීමක්") },
                containerColor = PipelineStage.VISITED.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("visited_add_fab"),
            )
        },
    ) { padding ->
        if (visits.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් Visited වාර්තා නොමැත",
                subtitle = "පාරිභෝගිකයා හමුවූ දිනය, වේලාව සහ වැදගත් කරුණු සටහන් කරන්න.",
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
                items(visits, key = { it.id }) { visit ->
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
                                    code = visit.customerCode,
                                    accent = PipelineStage.VISITED.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = visit.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = visit.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "දිනය: ${visit.visitDate} • වේලාව: ${visit.visitTime}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PipelineStage.VISITED.accent,
                            )
                            Text(
                                text = "දුරකථන: ${visit.customerPhone}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            if (visit.customerAddress.isNotBlank()) {
                                Text(
                                    text = "ලිපිනය: ${visit.customerAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (visit.discussionNotes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = visit.discussionNotes,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                IconButton(onClick = { onDeleteVisit(visit.id) }) {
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
        var visitDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var visitTime by remember { mutableStateOf(DateUtils.currentTime()) }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Visited සටහන") },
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
                        label = "හමුවූ දිනය",
                        value = visitDate,
                        onDateSelected = { visitDate = it },
                        testTag = "visit_date_field",
                    )
                    OutlinedTextField(
                        value = visitTime,
                        onValueChange = { visitTime = it },
                        label = { Text("වේලාව") },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("visit_time_input"),
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("සාකච්ඡා කළ වැදගත් කරුණු") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth().testTag("visit_notes_input"),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        selectedCustomer?.let { c ->
                            onSaveVisit(c, visitDate, visitTime, notes)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null,
                    modifier = Modifier.testTag("visit_save_button"),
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
