package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.IncomeMetrics
import com.example.data.IncomePlanEntry
import com.example.data.IncomePlanHeader
import com.example.data.SriLankaHolidays
import com.example.ui.YearMonthKey
import com.example.ui.components.MonthYearSelectorBar
import com.example.ui.components.PipelineTopBar
import java.util.Locale

private val CloudOlive = Color(0xFFE7E5DA)
private val CloudOliveText = Color(0xFF3E3B2C)
private val CloudLavender = Color(0xFFE6D5EC)
private val CloudLavenderText = Color(0xFF42264D)

@Composable
fun IncomePlanningScreen(
    period: YearMonthKey,
    header: IncomePlanHeader?,
    entries: List<IncomePlanEntry>,
    yearEntries: List<IncomePlanEntry>,
    onBack: () -> Unit,
    onSelectPeriod: (year: Int, month: Int) -> Unit,
    onStepMonth: (Int) -> Unit,
    onSaveHeader: (
        currentIncome: Double,
        plannedLabelA: String,
        plannedAmountA: Double,
        plannedLabelB: String,
        plannedAmountB: Double,
        actualIncome: Double,
    ) -> Unit,
    onSaveEntry: (IncomePlanEntry) -> Unit,
) {
    var showCloudDialog by remember { mutableStateOf(false) }
    var editingMetric by remember { mutableStateOf<Pair<String, String>?>(null) }

    val entryMap = remember(entries) { entries.associateBy { it.metricKey } }
    val monthsWithData = remember(yearEntries) {
        yearEntries.filter { it.monthPlan > 0.0 || it.monthAct > 0.0 }.map { it.month }.toSet()
    }
    val hScroll = rememberScrollState()

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = "My Income Planning",
                subtitle = "${period.year} • ${SriLankaHolidays.monthLabel(period.month)}",
                accentColor = MaterialTheme.colorScheme.tertiary,
                icon = Icons.Rounded.Savings,
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 36.dp),
        ) {
            item {
                MonthYearSelectorBar(
                    year = period.year,
                    month = period.month,
                    onSelect = onSelectPeriod,
                    onStepMonth = onStepMonth,
                )
            }

            // Quick month pills showing saved months for selected year (unlimited years)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SriLankaHolidays.MONTH_NAMES.forEach { (m, label) ->
                        val selected = m == period.month
                        val hasData = m in monthsWithData
                        Surface(
                            onClick = { onSelectPeriod(period.year, m) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                selected -> MaterialTheme.colorScheme.primary
                                hasData -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Text(
                                text = label.take(3) + if (hasData && !selected) " •" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = when {
                                    selected -> MaterialTheme.colorScheme.onPrimary
                                    hasData -> MaterialTheme.colorScheme.onSecondaryContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Top 3 Cloud Cards matching Photo 1 exactly!
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IncomeCloudCard(
                            title = "Current Income Rs.",
                            value = formatAmount(header?.currentIncome ?: 0.0),
                            background = CloudOlive,
                            contentColor = CloudOliveText,
                            onClick = { showCloudDialog = true },
                            modifier = Modifier.weight(1f),
                        )
                        IncomeCloudCard(
                            title = "Actual Income Rs.",
                            value = formatAmount(header?.actualIncome ?: 0.0),
                            background = CloudOlive,
                            contentColor = CloudOliveText,
                            onClick = { showCloudDialog = true },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    val totalPlanned = (header?.plannedAmountA ?: 0.0) + (header?.plannedAmountB ?: 0.0)
                    Surface(
                        onClick = { showCloudDialog = true },
                        shape = RoundedCornerShape(28.dp),
                        color = CloudLavender,
                        border = BorderStroke(1.dp, CloudLavenderText.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("income_commission_cloud"),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Commission / Planned Income",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = CloudLavenderText,
                                    fontWeight = FontWeight.Bold,
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "Edit income clouds",
                                    tint = CloudLavenderText,
                                )
                            }
                            Text(
                                text = "a) ${header?.plannedLabelA?.ifBlank { "—" } ?: "—"}   Rs. ${formatAmount(header?.plannedAmountA ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudLavenderText,
                            )
                            Text(
                                text = "b) ${header?.plannedLabelB?.ifBlank { "—" } ?: "—"}   Rs. ${formatAmount(header?.plannedAmountB ?: 0.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = CloudLavenderText,
                            )
                            Text(
                                text = "Total   Rs. ${formatAmount(totalPlanned)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = CloudLavenderText,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "සංස්කරණය කිරීමට පේළියක් මත ඔබන්න (වමට/දකුණට scroll කරන්න)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Main Weekly Plan/Act Table matching Photo 1 exactly!
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Sticky metric column
                        Column(
                            modifier = Modifier
                                .width(102.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            TableCell(
                                text = "Metric",
                                width = 102.dp,
                                height = 56.dp,
                                bold = true,
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            IncomeMetrics.ORDERED_ROWS.forEach { (key, label) ->
                                val isTotal = key == IncomeMetrics.TOTAL_FYP
                                TableCell(
                                    text = label,
                                    width = 102.dp,
                                    height = 46.dp,
                                    bold = isTotal,
                                    bg = if (isTotal) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    align = TextAlign.Start,
                                    onClick = { editingMetric = key to label },
                                )
                            }
                        }

                        // Horizontally scrollable Plan / Act columns
                        Column(modifier = Modifier.horizontalScroll(hScroll)) {
                            // Two-tier header matching Photo 1
                            Row {
                                TableCell(
                                    text = "Month\nPlan",
                                    width = 78.dp,
                                    height = 56.dp,
                                    bold = true,
                                    bg = MaterialTheme.colorScheme.primaryContainer,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                listOf("1st Week", "2nd Week", "3rd Week", "4th Week").forEach { wk ->
                                    Column {
                                        TableCell(
                                            text = wk,
                                            width = 140.dp,
                                            height = 28.dp,
                                            bold = true,
                                            bg = MaterialTheme.colorScheme.primaryContainer,
                                            textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Row {
                                            TableCell(
                                                text = "Plan",
                                                width = 70.dp,
                                                height = 28.dp,
                                                bold = true,
                                                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                                textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                            TableCell(
                                                text = "Act",
                                                width = 70.dp,
                                                height = 28.dp,
                                                bold = true,
                                                bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                                                textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                            )
                                        }
                                    }
                                }
                                TableCell(
                                    text = "Month\nAct",
                                    width = 80.dp,
                                    height = 56.dp,
                                    bold = true,
                                    bg = MaterialTheme.colorScheme.secondaryContainer,
                                    textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                TableCell(
                                    text = "%",
                                    width = 66.dp,
                                    height = 56.dp,
                                    bold = true,
                                    bg = MaterialTheme.colorScheme.primaryContainer,
                                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }

                            // Data rows
                            IncomeMetrics.ORDERED_ROWS.forEach { (key, label) ->
                                val e = entryMap[key]
                                val isTotal = key == IncomeMetrics.TOTAL_FYP
                                val rowBg = if (isTotal) {
                                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                                Row(
                                    modifier = Modifier.clickable { editingMetric = key to label },
                                ) {
                                    TableCell(formatCellNum(e?.monthPlan), 78.dp, 46.dp, bold = isTotal, bg = rowBg)
                                    TableCell(formatCellNum(e?.w1Plan), 70.dp, 46.dp, bg = rowBg)
                                    TableCell(formatCellNum(e?.w1Act), 70.dp, 46.dp, bold = isTotal, bg = rowBg)
                                    TableCell(formatCellNum(e?.w2Plan), 70.dp, 46.dp, bg = rowBg)
                                    TableCell(formatCellNum(e?.w2Act), 70.dp, 46.dp, bold = isTotal, bg = rowBg)
                                    TableCell(formatCellNum(e?.w3Plan), 70.dp, 46.dp, bg = rowBg)
                                    TableCell(formatCellNum(e?.w3Act), 70.dp, 46.dp, bold = isTotal, bg = rowBg)
                                    TableCell(formatCellNum(e?.w4Plan), 70.dp, 46.dp, bg = rowBg)
                                    TableCell(formatCellNum(e?.w4Act), 70.dp, 46.dp, bold = isTotal, bg = rowBg)
                                    TableCell(
                                        text = formatCellNum(e?.monthAct),
                                        width = 80.dp,
                                        height = 46.dp,
                                        bold = true,
                                        bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                    )
                                    val pct = e?.achievementPercent ?: 0.0
                                    TableCell(
                                        text = if ((e?.monthPlan ?: 0.0) > 0.0) String.format(Locale.US, "%.0f%%", pct) else "-",
                                        width = 66.dp,
                                        height = 46.dp,
                                        bold = true,
                                        bg = rowBg,
                                        textColor = when {
                                            (e?.monthPlan ?: 0.0) <= 0.0 -> MaterialTheme.colorScheme.onSurfaceVariant
                                            pct >= 100.0 -> MaterialTheme.colorScheme.secondary
                                            else -> MaterialTheme.colorScheme.tertiary
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCloudDialog) {
        IncomeCloudEditorDialog(
            initial = header,
            onDismiss = { showCloudDialog = false },
            onSave = { cur, lblA, amtA, lblB, amtB, act ->
                onSaveHeader(cur, lblA, amtA, lblB, amtB, act)
                showCloudDialog = false
            },
        )
    }

    editingMetric?.let { (metricKey, label) ->
        val existing = entryMap[metricKey]
        IncomeRowEditorDialog(
            label = label,
            period = period,
            existing = existing,
            metricKey = metricKey,
            onDismiss = { editingMetric = null },
            onSave = { updated ->
                onSaveEntry(updated)
                editingMetric = null
            },
        )
    }
}

@Composable
private fun IncomeCloudCard(
    title: String,
    value: String,
    background: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = background,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.2f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                color = contentColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    bold: Boolean = false,
    bg: Color = Color.Transparent,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    align: TextAlign = TextAlign.Center,
    onClick: (() -> Unit)? = null,
) {
    val mod = Modifier
        .width(width)
        .height(height)
        .background(bg)
        .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
        .padding(horizontal = 6.dp, vertical = 2.dp)

    Box(modifier = mod, contentAlignment = if (align == TextAlign.Start) Alignment.CenterStart else Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = textColor,
            textAlign = align,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun IncomeCloudEditorDialog(
    initial: IncomePlanHeader?,
    onDismiss: () -> Unit,
    onSave: (Double, String, Double, String, Double, Double) -> Unit,
) {
    var current by remember { mutableStateOf(initial?.currentIncome?.takeIf { it != 0.0 }?.toString() ?: "") }
    var lblA by remember { mutableStateOf(initial?.plannedLabelA ?: "") }
    var amtA by remember { mutableStateOf(initial?.plannedAmountA?.takeIf { it != 0.0 }?.toString() ?: "") }
    var lblB by remember { mutableStateOf(initial?.plannedLabelB ?: "") }
    var amtB by remember { mutableStateOf(initial?.plannedAmountB?.takeIf { it != 0.0 }?.toString() ?: "") }
    var actual by remember { mutableStateOf(initial?.actualIncome?.takeIf { it != 0.0 }?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Income & Commission") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current Income (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = lblA,
                        onValueChange = { lblA = it },
                        label = { Text("Planned a)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = amtA,
                        onValueChange = { amtA = it },
                        label = { Text("Rs.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = lblB,
                        onValueChange = { lblB = it },
                        label = { Text("Planned b)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = amtB,
                        onValueChange = { amtB = it },
                        label = { Text("Rs.") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = actual,
                    onValueChange = { actual = it },
                    label = { Text("Actual Income (Rs.)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        current.toDoubleOrNull() ?: 0.0,
                        lblA,
                        amtA.toDoubleOrNull() ?: 0.0,
                        lblB,
                        amtB.toDoubleOrNull() ?: 0.0,
                        actual.toDoubleOrNull() ?: 0.0,
                    )
                }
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
private fun IncomeRowEditorDialog(
    label: String,
    period: YearMonthKey,
    metricKey: String,
    existing: IncomePlanEntry?,
    onDismiss: () -> Unit,
    onSave: (IncomePlanEntry) -> Unit,
) {
    fun initStr(v: Double?) = v?.takeIf { it != 0.0 }?.let { formatCellNum(it) } ?: ""

    var monthPlan by remember { mutableStateOf(initStr(existing?.monthPlan)) }
    var w1p by remember { mutableStateOf(initStr(existing?.w1Plan)) }
    var w1a by remember { mutableStateOf(initStr(existing?.w1Act)) }
    var w2p by remember { mutableStateOf(initStr(existing?.w2Plan)) }
    var w2a by remember { mutableStateOf(initStr(existing?.w2Act)) }
    var w3p by remember { mutableStateOf(initStr(existing?.w3Plan)) }
    var w3a by remember { mutableStateOf(initStr(existing?.w3Act)) }
    var w4p by remember { mutableStateOf(initStr(existing?.w4Plan)) }
    var w4a by remember { mutableStateOf(initStr(existing?.w4Act)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("$label (${period.year}-${String.format(Locale.US, "%02d", period.month)})") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = monthPlan,
                    onValueChange = { monthPlan = it },
                    label = { Text("Month Plan") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                WeekInputRow("1st Week", w1p, w1a, { w1p = it }, { w1a = it })
                WeekInputRow("2nd Week", w2p, w2a, { w2p = it }, { w2a = it })
                WeekInputRow("3rd Week", w3p, w3a, { w3p = it }, { w3a = it })
                WeekInputRow("4th Week", w4p, w4a, { w4p = it }, { w4a = it })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        IncomePlanEntry(
                            id = existing?.id ?: 0L,
                            agentId = existing?.agentId ?: 0L,
                            year = period.year,
                            month = period.month,
                            metricKey = metricKey,
                            monthPlan = monthPlan.toDoubleOrNull() ?: 0.0,
                            w1Plan = w1p.toDoubleOrNull() ?: 0.0,
                            w1Act = w1a.toDoubleOrNull() ?: 0.0,
                            w2Plan = w2p.toDoubleOrNull() ?: 0.0,
                            w2Act = w2a.toDoubleOrNull() ?: 0.0,
                            w3Plan = w3p.toDoubleOrNull() ?: 0.0,
                            w3Act = w3a.toDoubleOrNull() ?: 0.0,
                            w4Plan = w4p.toDoubleOrNull() ?: 0.0,
                            w4Act = w4a.toDoubleOrNull() ?: 0.0,
                        )
                    )
                },
                modifier = Modifier.testTag("income_row_save_button"),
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
private fun WeekInputRow(
    weekLabel: String,
    planVal: String,
    actVal: String,
    onPlan: (String) -> Unit,
    onAct: (String) -> Unit,
) {
    Column {
        Text(text = weekLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = planVal,
                onValueChange = onPlan,
                label = { Text("Plan") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = actVal,
                onValueChange = onAct,
                label = { Text("Act") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun formatAmount(value: Double): String =
    if (value == 0.0) "0"
    else if (value % 1.0 == 0.0) String.format(Locale.US, "%,.0f", value)
    else String.format(Locale.US, "%,.2f", value)

private fun formatCellNum(value: Double?): String {
    val v = value ?: 0.0
    if (v == 0.0) return "-"
    return if (v % 1.0 == 0.0) String.format(Locale.US, "%.0f", v)
    else String.format(Locale.US, "%.1f", v)
}
