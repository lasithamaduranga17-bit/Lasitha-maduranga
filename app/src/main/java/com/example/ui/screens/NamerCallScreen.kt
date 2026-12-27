package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Customer
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun NamerCallScreen(
    customers: List<Customer>,
    onBack: () -> Unit,
    onAddCustomer: (name: String, address: String, phone: String, note: String) -> Unit,
    onBulkAdd: (List<Pair<String, String>>) -> Unit,
    onUpdateCustomer: (Customer) -> Unit,
    onDeleteCustomer: (Long) -> Unit,
    onOpenJourney: (Long) -> Unit,
) {
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showBulkDialog by remember { mutableStateOf(false) }
    var editingCustomer by remember { mutableStateOf<Customer?>(null) }

    val filtered = remember(customers, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) customers
        else customers.filter {
            it.name.lowercase().contains(q) ||
                it.customerCode.lowercase().contains(q) ||
                it.phone.contains(q) ||
                it.address.lowercase().contains(q)
        }
    }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.NAMER_CALL.title,
                subtitle = "${customers.size} පාරිභෝගිකයින් (සීමාවක් නැත)",
                accentColor = PipelineStage.NAMER_CALL.accent,
                icon = PipelineStage.NAMER_CALL.icon,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showBulkDialog = true },
                        modifier = Modifier.testTag("namer_call_bulk_add_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GroupAdd,
                            contentDescription = "Bulk add names and phones",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව පාරිභෝගිකයෙක්") },
                containerColor = PipelineStage.NAMER_CALL.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("namer_call_add_fab"),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                placeholder = { Text("නම, අංකය (NC-0001) හෝ දුරකථන අංකය") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("namer_call_search_input"),
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                EmptyPipelineState(
                    title = "තවමත් පාරිභෝගිකයින් නොමැත",
                    subtitle = "සෑම පුද්ගලයෙකුටම NC-0001 වැනි ස්වයංක්‍රීය අංකයක් ලැබේ.",
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp),
                ) {
                    items(filtered, key = { it.id }) { customer ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenJourney(customer.id) }
                                .testTag("customer_card_${customer.id}"),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CustomerCodeBadge(
                                        code = customer.customerCode,
                                        accent = PipelineStage.NAMER_CALL.accent,
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    PhoneDialButton(phone = customer.phone)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "දුරකථන: ${customer.phone}",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                                if (customer.address.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = customer.address,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (customer.note.isNotBlank()) {
                                    Text(
                                        text = customer.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    TextButton(onClick = { onOpenJourney(customer.id) }) {
                                        Text("ගමන් මග")
                                    }
                                    IconButton(onClick = { editingCustomer = customer }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { onDeleteCustomer(customer.id) }) {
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

    if (showAddDialog) {
        CustomerFormDialog(
            title = "නව Namer Call",
            initial = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, address, phone, note ->
                onAddCustomer(name, address, phone, note)
                showAddDialog = false
            },
        )
    }

    editingCustomer?.let { existing ->
        CustomerFormDialog(
            title = "සංස්කරණය (${existing.customerCode})",
            initial = existing,
            onDismiss = { editingCustomer = null },
            onSave = { name, address, phone, note ->
                onUpdateCustomer(
                    existing.copy(
                        name = name.trim(),
                        address = address.trim(),
                        phone = phone.trim(),
                        note = note.trim(),
                    )
                )
                editingCustomer = null
            },
        )
    }

    if (showBulkDialog) {
        BulkAddCustomersDialog(
            onDismiss = { showBulkDialog = false },
            onSaveAll = { pairs ->
                onBulkAdd(pairs)
                showBulkDialog = false
            },
        )
    }
}

@Composable
private fun CustomerFormDialog(
    title: String,
    initial: Customer?,
    onDismiss: () -> Unit,
    onSave: (name: String, address: String, phone: String, note: String) -> Unit,
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var note by remember { mutableStateOf(initial?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (initial == null) {
                        "ස්වයංක්‍රීය පාරිභෝගික අංකයක් (NC-XXXX) නිර්මාණය වනු ඇත."
                    } else {
                        "අංකය: ${initial.customerCode}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("නම *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("nc_name_input"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("දුරකථන අංකය *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("nc_phone_input"),
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("ලිපිනය") },
                    modifier = Modifier.fillMaxWidth().testTag("nc_address_input"),
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("කෙටි සටහන") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("nc_note_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, address, phone, note) },
                enabled = name.isNotBlank() && phone.isNotBlank(),
                modifier = Modifier.testTag("nc_save_button"),
            ) {
                Text("සුරකින්න")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("අවලංගු කරන්න")
            }
        },
    )
}

@Composable
private fun BulkAddCustomersDialog(
    onDismiss: () -> Unit,
    onSaveAll: (List<Pair<String, String>>) -> Unit,
) {
    val rows = remember { mutableStateListOf(Pair("", ""), Pair("", ""), Pair("", "")) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("නම් සහ දුරකථන අංක එක් කරන්න") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "සීමාවකින් තොරව නම් සහ අංක එක් කළ හැක. සෑම කෙනෙකුටම වෙනම NC අංකයක් ලැබේ.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier.height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rows.size) { index ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            OutlinedTextField(
                                value = rows[index].first,
                                onValueChange = { rows[index] = rows[index].copy(first = it) },
                                placeholder = { Text("නම ${index + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = rows[index].second,
                                onValueChange = { rows[index] = rows[index].copy(second = it) },
                                placeholder = { Text("දුරකථන") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                TextButton(onClick = { rows.add(Pair("", "")) }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("තවත් පේළියක් එක් කරන්න")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveAll(rows.toList()) },
                modifier = Modifier.testTag("bulk_save_button"),
            ) {
                Text("සියල්ල සුරකින්න")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("අවලංගු කරන්න")
            }
        },
    )
}
