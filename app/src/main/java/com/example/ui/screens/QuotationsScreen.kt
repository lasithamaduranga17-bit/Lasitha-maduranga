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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Customer
import com.example.data.DateUtils
import com.example.data.QuotationRecord
import com.example.ui.components.CustomerCodeBadge
import com.example.ui.components.CustomerPickerField
import com.example.ui.components.DatePickerField
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import com.example.ui.model.PipelineStage

@Composable
fun QuotationsScreen(
    customers: List<Customer>,
    quotations: List<QuotationRecord>,
    onBack: () -> Unit,
    onSaveQuotation: (
        customer: Customer,
        quotationNo: String,
        premiumAmount: String,
        givenDate: String,
        note: String,
    ) -> Unit,
    onDeleteQuotation: (Long) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = PipelineStage.QUOTATIONS.title,
                subtitle = "${quotations.size} කොටේෂන් ලේඛන",
                accentColor = PipelineStage.QUOTATIONS.accent,
                icon = PipelineStage.QUOTATIONS.icon,
                onBack = onBack,
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showDialog = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව Quotation") },
                containerColor = PipelineStage.QUOTATIONS.accent,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("quotations_add_fab"),
            )
        },
    ) { padding ->
        if (quotations.isEmpty()) {
            EmptyPipelineState(
                title = "තවමත් Quotations නොමැත",
                subtitle = "Quotation No, වාරික මුදල සහ ලබාදුන් දිනය මෙහි සටහන් කරන්න.",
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
                items(quotations, key = { it.id }) { q ->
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
                                    code = q.customerCode,
                                    accent = PipelineStage.QUOTATIONS.accent,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = q.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f),
                                )
                                PhoneDialButton(phone = q.customerPhone)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Quotation No: ${q.quotationNo}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (q.premiumAmount.isNotBlank()) {
                                    Surface(
                                        color = PipelineStage.QUOTATIONS.accent.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = "රු. ${q.premiumAmount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PipelineStage.QUOTATIONS.accent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "ලබා දුන් දිනය: ${q.givenDate}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (q.note.isNotBlank()) {
                                Text(
                                    text = q.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                IconButton(onClick = { onDeleteQuotation(q.id) }) {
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
        var quotationNo by remember { mutableStateOf("") }
        var premiumAmount by remember { mutableStateOf("") }
        var givenDate by remember { mutableStateOf(DateUtils.todayDate()) }
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("නව Quotation") },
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
                    OutlinedTextField(
                        value = quotationNo,
                        onValueChange = { quotationNo = it },
                        label = { Text("Quotation No *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quotation_no_input"),
                    )
                    OutlinedTextField(
                        value = premiumAmount,
                        onValueChange = { premiumAmount = it },
                        label = { Text("වාරික මුදල (LKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("quotation_premium_input"),
                    )
                    DatePickerField(
                        label = "ලබා දුන් දිනය",
                        value = givenDate,
                        onDateSelected = { givenDate = it },
                        testTag = "quotation_date_field",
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
                            onSaveQuotation(c, quotationNo, premiumAmount, givenDate, note)
                            showDialog = false
                        }
                    },
                    enabled = selectedCustomer != null && quotationNo.isNotBlank(),
                    modifier = Modifier.testTag("quotation_save_button"),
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
