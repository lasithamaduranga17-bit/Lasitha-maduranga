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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CustomHoliday
import com.example.data.DailyActivities
import com.example.data.DailyActivityCell
import com.example.data.DailyReviewSummary
import com.example.data.HolidayInfo
import com.example.data.SriLankaHolidays
import com.example.ui.YearMonthKey
import com.example.ui.components.MonthYearSelectorBar
import com.example.ui.components.PipelineTopBar
import java.util.Locale

private val HolidayRed = Color(0xFFC62828)
private val HolidayTint = Color(0xFFFFEBEE)
private val SundayTint = Color(0xFFFFF5F5)

@Composable
fun DailyActivityReviewScreen(
    agentDefaultName: String,
    period: YearMonthKey,
    summary: DailyReviewSummary?,
    cells: List<DailyActivityCell>,
    yearCells: List<DailyActivityCell>,
    customHolidays: List<CustomHoliday>,
    onBack: () -> Unit,
    onSelectPeriod: (year: Int, month: Int) -> Unit,
    onStepMonth: (Int) -> Unit,
    onSyncPipeline: () -> Unit,
    onSaveCell: (activityKey: String, day: Int, count: Int) -> Unit,
    onSaveSummary: (
        plannerName: String,
        anbpPlan: Double,
        anbpAct: Double,
        nopPlan: Double,
        nopAct: Double,
        fynPlan: Double,
        fynAct: Double,
    ) -> Unit,
    onAddCustomHoliday: (day: Int, name: String) -> Unit,
    onRemoveCustomHoliday: (String) -> Unit,
) {
    val totalDays = remember(period) { SriLankaHolidays.daysInMonth(period.year, period.month) }
    val customMap = remember(customHolidays) { customHolidays.associateBy { it.dateKey } }
    val monthHolidays = remember(period, customHolidays) {
        SriLankaHolidays.getHolidaysInMonth(period.year, period.month, customHolidays)
    }
    val cellMap = remember(cells) {
        cells.associate { (it.activityKey to it.day) to it.count }
    }
    val monthsWithData = remember(yearCells) {
        yearCells.filter { it.count > 0 }.map { it.month }.toSet()
    }

    var editingCell by remember { mutableStateOf<Triple<String, String, Int>?>(null) }
    var editingHolidayDay by remember { mutableStateOf<Pair<Int, HolidayInfo?>?>(null) }
    var showAddHolidayDialog by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }

    val hScroll = rememberScrollState()

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = "Daily Activity Review",
                subtitle = "${period.year} • ${SriLankaHolidays.monthLabel(period.month)}",
                accentColor = MaterialTheme.colorScheme.primary,
                icon = Icons.Rounded.CalendarMonth,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onSyncPipeline,
                        modifier = Modifier.testTag("sync_pipeline_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Sync counts from pipeline records",
                        )
                    }
                },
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

            // Quick month strip for selected year (unlimited years)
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

            // Planner Name & Sync Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Financial Planner Name",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = summary?.plannerName?.ifBlank { agentDefaultName } ?: agentDefaultName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        OutlinedButton(onClick = onSyncPipeline) {
                            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sync")
                        }
                    }
                }
            }

            // Red Government Holidays Legend Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = HolidayTint,
                    border = BorderStroke(1.dp, HolidayRed.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.EventBusy,
                                    contentDescription = null,
                                    tint = HolidayRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "රජයේ නිවාඩු (${monthHolidays.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = HolidayRed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            TextButton(
                                onClick = { showAddHolidayDialog = true },
                                modifier = Modifier.testTag("add_holiday_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = HolidayRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("නිවාඩු එක් කරන්න", color = HolidayRed)
                            }
                        }
                        if (monthHolidays.isEmpty()) {
                            Text(
                                text = "මෙම මාසයට ස්ථිර නිවාඩු දින සටහන් වී නොමැත. + බොත්තමෙන් පෝය/රජයේ නිවාඩු එක් කළ හැක.",
                                style = MaterialTheme.typography.bodySmall,
                                color = HolidayRed.copy(alpha = 0.85f),
                            )
                        } else {
                            monthHolidays.forEach { (day, info) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(HolidayRed),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "$day",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = info.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HolidayRed,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (info.isCustom) {
                                        IconButton(onClick = { onRemoveCustomHoliday(info.dateKey) }) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Remove holiday",
                                                tint = HolidayRed,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Matrix Hint
            item {
                Text(
                    text = "දින කොටුවක් ඔබා අගය වෙනස් කරන්න. රතු දින තට්ටු කර නිවාඩු විස්තර බලන්න.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Daily Activity Review Grid (exact Photo 2 structure with weekly totals & red holidays!)
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        // Sticky activity names column
                        Column(
                            modifier = Modifier
                                .width(110.dp)
                                .background(MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            ReviewCell(
                                text = "Activity",
                                width = 110.dp,
                                height = 52.dp,
                                bold = true,
                                bg = MaterialTheme.colorScheme.primaryContainer,
                                textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            DailyActivities.ORDERED_ROWS.forEach { (_, label) ->
                                ReviewCell(
                                    text = label,
                                    width = 110.dp,
                                    height = 42.dp,
                                    bold = true,
                                    align = TextAlign.Start,
                                    bg = MaterialTheme.colorScheme.surfaceContainerLow,
                                )
                            }
                        }

                        // Horizontally scrollable daily columns + weekly totals + month total
                        Column(modifier = Modifier.horizontalScroll(hScroll)) {
                            // Header row
                            Row {
                                for (day in 1..totalDays) {
                                    val holiday = SriLankaHolidays.getHolidayForDate(period.year, period.month, day, customMap)
                                    val isSun = SriLankaHolidays.isSunday(period.year, period.month, day)
                                    val dayShort = SriLankaHolidays.dayShortLabel(period.year, period.month, day)
                                    val bg = when {
                                        holiday != null -> HolidayRed
                                        isSun -> Color(0xFFD32F2F).copy(alpha = 0.78f)
                                        else -> MaterialTheme.colorScheme.primaryContainer
                                    }
                                    val fg = if (holiday != null || isSun) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                                    ReviewCell(
                                        text = "$day\n$dayShort",
                                        width = 40.dp,
                                        height = 52.dp,
                                        bold = true,
                                        bg = bg,
                                        textColor = fg,
                                        onClick = { editingHolidayDay = day to holiday },
                                    )
                                    if (day == 7 || day == 14 || day == 21 || day == 28) {
                                        val wLabel = when (day) {
                                            7 -> "1st Wk\nTotal"
                                            14 -> "2nd Wk\nTotal"
                                            21 -> "3rd Wk\nTotal"
                                            else -> "4th Wk\nTotal"
                                        }
                                        ReviewCell(
                                            text = wLabel,
                                            width = 56.dp,
                                            height = 52.dp,
                                            bold = true,
                                            bg = MaterialTheme.colorScheme.secondaryContainer,
                                            textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }
                                ReviewCell(
                                    text = "Month\nTotal",
                                    width = 62.dp,
                                    height = 52.dp,
                                    bold = true,
                                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                                    textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }

                            // Data rows
                            DailyActivities.ORDERED_ROWS.forEach { (actKey, actLabel) ->
                                Row {
                                    var weekSum = 0
                                    var monthSum = 0
                                    for (day in 1..totalDays) {
                                        val v = cellMap[actKey to day] ?: 0
                                        weekSum += v
                                        monthSum += v
                                        val holiday = SriLankaHolidays.getHolidayForDate(period.year, period.month, day, customMap)
                                        val isSun = SriLankaHolidays.isSunday(period.year, period.month, day)
                                        val cellBg = when {
                                            holiday != null -> HolidayTint
                                            isSun -> SundayTint
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                        ReviewCell(
                                            text = if (v > 0) "$v" else "",
                                            width = 40.dp,
                                            height = 42.dp,
                                            bold = v > 0,
                                            bg = cellBg,
                                            textColor = if (holiday != null) HolidayRed else MaterialTheme.colorScheme.onSurface,
                                            onClick = { editingCell = Triple(actKey, actLabel, day) },
                                        )
                                        if (day == 7 || day == 14 || day == 21 || day == 28) {
                                            ReviewCell(
                                                text = if (weekSum > 0) "$weekSum" else "-",
                                                width = 56.dp,
                                                height = 42.dp,
                                                bold = true,
                                                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                                textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                            weekSum = 0
                                        }
                                    }
                                    ReviewCell(
                                        text = "$monthSum",
                                        width = 62.dp,
                                        height = 42.dp,
                                        bold = true,
                                        bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                        textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom 3 Summary Boxes matching Photo 2 exactly: ANBP, NOP, FYN (Plan / Act / Suf)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "ANBP • NOP • FYN සාරාංශය",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(
                        onClick = { showSummaryDialog = true },
                        modifier = Modifier.testTag("edit_summary_boxes_button"),
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("සංස්කරණය")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SummaryMetricBox(
                        title = "ANBP",
                        plan = summary?.anbpPlan ?: 0.0,
                        act = summary?.anbpAct ?: 0.0,
                        onClick = { showSummaryDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricBox(
                        title = "NOP",
                        plan = summary?.nopPlan ?: 0.0,
                        act = summary?.nopAct ?: 0.0,
                        onClick = { showSummaryDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                    SummaryMetricBox(
                        title = "FYN",
                        plan = summary?.fynPlan ?: 0.0,
                        act = summary?.fynAct ?: 0.0,
                        onClick = { showSummaryDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    // Edit a single day cell
    editingCell?.let { (actKey, actLabel, day) ->
        val currentVal = cellMap[actKey to day] ?: 0
        var input by remember { mutableStateOf(if (currentVal > 0) "$currentVal" else "") }
        AlertDialog(
            onDismissRequest = { editingCell = null },
            title = { Text("$actLabel — දිනය $day") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val holiday = SriLankaHolidays.getHolidayForDate(period.year, period.month, day, customMap)
                    if (holiday != null) {
                        Text(
                            text = "නිවාඩු දිනය: ${holiday.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = HolidayRed,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ප්‍රමාණය (Count)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("daily_cell_value_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = {
                            val next = (input.toIntOrNull() ?: 0) + 1
                            input = "$next"
                        }) { Text("+1") }
                        OutlinedButton(onClick = { input = "0" }) { Text("0") }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCell(actKey, day, input.toIntOrNull() ?: 0)
                        editingCell = null
                    },
                    modifier = Modifier.testTag("daily_cell_save_button"),
                ) {
                    Text("සුරකින්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCell = null }) { Text("අවලංගු කරන්න") }
            },
        )
    }

    // Tap a day header to inspect or mark a holiday in RED
    editingHolidayDay?.let { (day, existingHoliday) ->
        var name by remember { mutableStateOf(existingHoliday?.name ?: "") }
        AlertDialog(
            onDismissRequest = { editingHolidayDay = null },
            title = { Text("${period.year}-${String.format(Locale.US, "%02d-%02d", period.month, day)}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (existingHoliday != null && !existingHoliday.isCustom) {
                        Text(
                            text = "රජයේ නිවාඩු දිනය:\n${existingHoliday.name}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = HolidayRed,
                            fontWeight = FontWeight.SemiBold,
                        )
                    } else {
                        Text(
                            text = "මෙම දිනය රතුපාට නිවාඩු දිනයක් ලෙස සටහන් කරන්න:",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("නිවාඩු දිනයේ නම") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                if (existingHoliday == null || existingHoliday.isCustom) {
                    Button(
                        onClick = {
                            onAddCustomHoliday(day, name)
                            editingHolidayDay = null
                        },
                    ) {
                        Text("රතුපාටින් සටහන් කරන්න")
                    }
                } else {
                    Button(onClick = { editingHolidayDay = null }) { Text("හරි") }
                }
            },
            dismissButton = {
                if (existingHoliday?.isCustom == true) {
                    TextButton(
                        onClick = {
                            onRemoveCustomHoliday(existingHoliday.dateKey)
                            editingHolidayDay = null
                        },
                    ) { Text("ඉවත් කරන්න", color = HolidayRed) }
                } else {
                    TextButton(onClick = { editingHolidayDay = null }) { Text("වසන්න") }
                }
            },
        )
    }

    if (showAddHolidayDialog) {
        var dayStr by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddHolidayDialog = false },
            title = { Text("නිවාඩු දිනයක් එක් කරන්න (${period.year}/${period.month})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dayStr,
                        onValueChange = { dayStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("දිනය (1 - $totalDays)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("නිවාඩුවේ නම (උදා: පෝය දිනය)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val d = dayStr.toIntOrNull()
                        if (d != null && d in 1..totalDays && name.isNotBlank()) {
                            onAddCustomHoliday(d, name)
                            showAddHolidayDialog = false
                        }
                    },
                ) {
                    Text("සුරකින්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddHolidayDialog = false }) { Text("අවලංගු කරන්න") }
            },
        )
    }

    if (showSummaryDialog) {
        var plannerName by remember {
            mutableStateOf(summary?.plannerName?.ifBlank { agentDefaultName } ?: agentDefaultName)
        }
        fun numStr(v: Double?) = v?.takeIf { it != 0.0 }?.let { formatShort(it) } ?: ""
        var anbpP by remember { mutableStateOf(numStr(summary?.anbpPlan)) }
        var anbpA by remember { mutableStateOf(numStr(summary?.anbpAct)) }
        var nopP by remember { mutableStateOf(numStr(summary?.nopPlan)) }
        var nopA by remember { mutableStateOf(numStr(summary?.nopAct)) }
        var fynP by remember { mutableStateOf(numStr(summary?.fynPlan)) }
        var fynA by remember { mutableStateOf(numStr(summary?.fynAct)) }

        AlertDialog(
            onDismissRequest = { showSummaryDialog = false },
            title = { Text("ANBP • NOP • FYN සාරාංශය") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = plannerName,
                        onValueChange = { plannerName = it },
                        label = { Text("Financial Planner Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    WeekInputRow("ANBP", anbpP, anbpA, { anbpP = it }, { anbpA = it })
                    WeekInputRow("NOP", nopP, nopA, { nopP = it }, { nopA = it })
                    WeekInputRow("FYN", fynP, fynA, { fynP = it }, { fynA = it })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSummary(
                            plannerName,
                            anbpP.toDoubleOrNull() ?: 0.0,
                            anbpA.toDoubleOrNull() ?: 0.0,
                            nopP.toDoubleOrNull() ?: 0.0,
                            nopA.toDoubleOrNull() ?: 0.0,
                            fynP.toDoubleOrNull() ?: 0.0,
                            fynA.toDoubleOrNull() ?: 0.0,
                        )
                        showSummaryDialog = false
                    },
                    modifier = Modifier.testTag("daily_summary_save_button"),
                ) {
                    Text("සුරකින්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSummaryDialog = false }) { Text("අවලංගු කරන්න") }
            },
        )
    }
}

@Composable
private fun ReviewCell(
    text: String,
    width: Dp,
    height: Dp,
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
        .padding(horizontal = 4.dp, vertical = 2.dp)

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
private fun SummaryMetricBox(
    title: String,
    plan: Double,
    act: Double,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val suf = act - plan
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            }
            SummaryRow("Plan", formatShort(plan))
            SummaryRow("Act.", formatShort(act))
            SummaryRow(
                label = "Suf.",
                value = if (plan == 0.0 && act == 0.0) "-" else formatShort(suf),
                valueColor = when {
                    plan == 0.0 && act == 0.0 -> MaterialTheme.colorScheme.onSurfaceVariant
                    suf >= 0.0 -> MaterialTheme.colorScheme.secondary
                    else -> HolidayRed
                },
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.labelSmall, color = valueColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WeekInputRow(
    metricLabel: String,
    planVal: String,
    actVal: String,
    onPlan: (String) -> Unit,
    onAct: (String) -> Unit,
) {
    Column {
        Text(text = metricLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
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
                label = { Text("Act.") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun formatShort(v: Double): String {
    if (v == 0.0) return "0"
    return if (v % 1.0 == 0.0) String.format(Locale.US, "%.0f", v)
    else String.format(Locale.US, "%.1f", v)
}
