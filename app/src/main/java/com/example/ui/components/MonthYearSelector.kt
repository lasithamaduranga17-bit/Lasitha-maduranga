package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.SriLankaHolidays
import java.util.Calendar

@Composable
fun MonthYearSelectorBar(
    year: Int,
    month: Int,
    onSelect: (year: Int, month: Int) -> Unit,
    onStepMonth: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showYearDialog by remember { mutableStateOf(false) }
    var showMonthMenu by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = { onStepMonth(-1) },
                modifier = Modifier.testTag("period_prev_month"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous month",
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(
                    onClick = { showYearDialog = true },
                    modifier = Modifier.testTag("period_year_picker"),
                ) {
                    Text(
                        text = "$year",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Pick any year")
                }

                Box {
                    TextButton(
                        onClick = { showMonthMenu = true },
                        modifier = Modifier.testTag("period_month_picker"),
                    ) {
                        Text(
                            text = SriLankaHolidays.monthLabel(month).substringBefore(" ("),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Pick month")
                    }
                    DropdownMenu(
                        expanded = showMonthMenu,
                        onDismissRequest = { showMonthMenu = false },
                    ) {
                        SriLankaHolidays.MONTH_NAMES.forEach { (mNum, label) ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = label,
                                        fontWeight = if (mNum == month) FontWeight.Bold else FontWeight.Normal,
                                    )
                                },
                                onClick = {
                                    onSelect(year, mNum)
                                    showMonthMenu = false
                                },
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { onStepMonth(1) },
                modifier = Modifier.testTag("period_next_month"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next month",
                )
            }
        }
    }

    if (showYearDialog) {
        val todayCal = remember { Calendar.getInstance() }
        val todayYear = todayCal.get(Calendar.YEAR)
        val todayMonth = todayCal.get(Calendar.MONTH) + 1
        var input by remember { mutableStateOf("$year") }
        val parsedYear = input.toIntOrNull()
        val isValidYear = parsedYear != null &&
            parsedYear in SriLankaHolidays.MIN_SUPPORTED_YEAR..SriLankaHolidays.MAX_SUPPORTED_YEAR
        val quickYears = remember(year) {
            ((year - 2)..(year + 8))
                .filter { it in SriLankaHolidays.MIN_SUPPORTED_YEAR..SriLankaHolidays.MAX_SUPPORTED_YEAR }
        }

        AlertDialog(
            onDismissRequest = { showYearDialog = false },
            title = { Text("ඕනෑම අවුරුද්දකට යන්න") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "සීමාවක් නැතිව ඕනෑම වසරක් (${SriLankaHolidays.MIN_SUPPORTED_YEAR}–${SriLankaHolidays.MAX_SUPPORTED_YEAR}) ඇතුළත් කරන්න.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        IconButton(
                            onClick = {
                                val next = ((input.toIntOrNull() ?: year) - 1)
                                    .coerceAtLeast(SriLankaHolidays.MIN_SUPPORTED_YEAR)
                                input = "$next"
                            },
                            modifier = Modifier.testTag("planning_year_dec"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Previous year",
                            )
                        }

                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("අවුරුද්ද (Year)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            isError = input.isNotEmpty() && !isValidYear,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("planning_jump_year_input"),
                        )

                        IconButton(
                            onClick = {
                                val next = ((input.toIntOrNull() ?: year) + 1)
                                    .coerceAtMost(SriLankaHolidays.MAX_SUPPORTED_YEAR)
                                input = "$next"
                            },
                            modifier = Modifier.testTag("planning_year_inc"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Next year",
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        quickYears.forEach { y ->
                            FilterChip(
                                selected = parsedYear == y,
                                onClick = { input = "$y" },
                                label = { Text("$y") },
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            onSelect(todayYear, todayMonth)
                            showYearDialog = false
                        },
                        modifier = Modifier.testTag("planning_jump_today"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = "Jump to current month",
                            modifier = Modifier.padding(end = 6.dp),
                        )
                        Text("අද දිනයට යන්න ($todayYear)")
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = isValidYear,
                    onClick = {
                        if (parsedYear != null && isValidYear) {
                            onSelect(parsedYear, month)
                            showYearDialog = false
                        }
                    },
                    modifier = Modifier.testTag("planning_jump_year_confirm"),
                ) {
                    Text("යන්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showYearDialog = false }) {
                    Text("අවලංගු කරන්න")
                }
            },
        )
    }
}
