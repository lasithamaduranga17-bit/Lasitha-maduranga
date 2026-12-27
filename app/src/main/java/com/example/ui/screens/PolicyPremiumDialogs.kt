package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.PaymentMode
import com.example.data.PremiumCalculator
import com.example.data.PremiumPayment
import com.example.data.PremiumPolicy
import com.example.ui.components.DatePickerField
import java.util.Locale

@Composable
fun PolicyEditorDialog(
    defaultYear: Int,
    existing: PremiumPolicy?,
    onDismiss: () -> Unit,
    onSave: (
        policyNo: String,
        holderName: String,
        phone: String,
        mode: PaymentMode,
        premiumAmount: Double,
        startMonth: Int,
        startYear: Int,
        note: String,
    ) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var policyNo by remember { mutableStateOf(existing?.policyNo ?: "") }
    var holderName by remember { mutableStateOf(existing?.holderName ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var mode by remember { mutableStateOf(existing?.paymentMode ?: PaymentMode.MONTHLY) }
    var premium by remember {
        mutableStateOf(
            existing?.premiumAmount?.takeIf { it > 0.0 }?.let {
                if (it % 1.0 == 0.0) String.format(Locale.US, "%.0f", it) else "$it"
            } ?: ""
        )
    }
    var startMonth by remember { mutableStateOf((existing?.startMonth ?: 1).toString()) }
    var startYear by remember { mutableStateOf((existing?.startYear ?: defaultYear).toString()) }
    var note by remember { mutableStateOf(existing?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (existing == null) "නව Policy එකක්" else "Policy සංස්කරණය")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = policyNo,
                    onValueChange = { policyNo = it },
                    label = { Text("Policy No *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("premium_policy_no_input"),
                )
                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("නම *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("premium_holder_name_input"),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("දුරකථන අංකය") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Column {
                    Text(
                        text = "ගෙවීම් ක්‍රමය (Mode)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMode.entries.forEach { pm ->
                            FilterChip(
                                selected = mode == pm,
                                onClick = { mode = pm },
                                label = { Text("${pm.shortLabel} (${pm.sinhalaLabel})") },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = premium,
                    onValueChange = { premium = it },
                    label = { Text("වාරික මුදල (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("premium_amount_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startMonth,
                        onValueChange = { startMonth = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ආරම්භක මාසය (1-12)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = startYear,
                        onValueChange = { startYear = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ආරම්භක වසර") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("සටහන") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("මෙම Policy එක මකන්න")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        policyNo,
                        holderName,
                        phone,
                        mode,
                        premium.toDoubleOrNull() ?: 0.0,
                        (startMonth.toIntOrNull() ?: 1).coerceIn(1, 12),
                        (startYear.toIntOrNull() ?: defaultYear).coerceIn(1990, 2200),
                        note,
                    )
                },
                enabled = policyNo.isNotBlank() && holderName.isNotBlank(),
                modifier = Modifier.testTag("premium_policy_save_button"),
            ) {
                Text("සුරකින්න")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("අවලංගු කරන්න") }
        },
    )
}

@Composable
fun PremiumPaymentDialog(
    policy: PremiumPolicy,
    year: Int,
    month: Int,
    existingPayment: PremiumPayment?,
    onDismiss: () -> Unit,
    onSave: (amount: Double, paidDate: String, note: String) -> Unit,
    onClear: () -> Unit,
) {
    val monthLabel = PremiumCalculator.MONTH_SHORT[month - 1]
    val scheduled = policy.premiumAmount
    var amount by remember {
        mutableStateOf(
            existingPayment?.paidAmount?.takeIf { it > 0.0 }?.let {
                if (it % 1.0 == 0.0) String.format(Locale.US, "%.0f", it) else "$it"
            } ?: ""
        )
    }
    var paidDate by remember { mutableStateOf(existingPayment?.paidDate?.ifBlank { DateUtils.todayDate() } ?: DateUtils.todayDate()) }
    var note by remember { mutableStateOf(existingPayment?.note ?: "") }
    val shortfall = (scheduled - (amount.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${policy.policyNo} • $monthLabel $year") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "${policy.holderName} • නියමිත වාරිකය: රු. ${formatRs(scheduled)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (scheduled > 0.0) {
                    OutlinedButton(
                        onClick = {
                            amount = if (scheduled % 1.0 == 0.0) String.format(Locale.US, "%.0f", scheduled) else "$scheduled"
                        },
                        modifier = Modifier.fillMaxWidth().testTag("mark_full_paid_button"),
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("සම්පූර්ණ වාරිකය (රු. ${formatRs(scheduled)})")
                    }
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("එකතු කළ මුදල (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input"),
                )
                if (policy.isDueInMonth(year, month) && scheduled > 0.0 && shortfall > 0.01) {
                    Text(
                        text = "හිඟ මුදල: රු. ${formatRs(shortfall)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                }
                DatePickerField(
                    label = "ගෙවූ දිනය",
                    value = paidDate,
                    onDateSelected = { paidDate = it },
                    testTag = "payment_date_field",
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("රිසිට් අංකය / සටහන") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (existingPayment != null) {
                    TextButton(
                        onClick = onClear,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    ) {
                        Text("ගෙවීම ඉවත් කරන්න (නොගෙවූ ලෙස)")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(amount.toDoubleOrNull() ?: 0.0, paidDate, note) },
                modifier = Modifier.testTag("payment_save_button"),
            ) {
                Text("සුරකින්න")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("අවලංගු කරන්න") }
        },
    )
}

@Composable
fun JumpToAnyYearDialog(
    currentYear: Int,
    onDismiss: () -> Unit,
    onSelectYear: (Int) -> Unit,
) {
    var input by remember { mutableStateOf("$currentYear") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ඕනෑම අවුරුද්දකට යන්න") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "සීමාවක් නැතිව ඕනෑම වසරක් (උදා: 2026, 2038, 2050) ඇතුළත් කරන්න.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() }.take(4) },
                    label = { Text("අවුරුද්ද (Year)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("jump_year_input"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val y = input.toIntOrNull()
                    if (y != null && y in 1990..2200) {
                        onSelectYear(y)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("jump_year_confirm"),
            ) {
                Text("යන්න")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("අවලංගු කරන්න") }
        },
    )
}

fun formatRs(value: Double): String =
    if (value == 0.0) "0"
    else if (value % 1.0 == 0.0) String.format(Locale.US, "%,.0f", value)
    else String.format(Locale.US, "%,.2f", value)
