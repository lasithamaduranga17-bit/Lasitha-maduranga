package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.PaymentMode
import com.example.data.PolicyYearStatus
import com.example.data.PremiumCalculator
import com.example.data.PremiumPolicy
import com.example.ui.PremiumPortfolioSummary
import com.example.ui.components.EmptyPipelineState
import com.example.ui.components.PhoneDialButton
import com.example.ui.components.PipelineTopBar
import java.util.Calendar
import java.util.Locale

private val PaidGreen = Color(0xFF0E7C66)
private val PaidGreenBg = Color(0xFFD6F5EC)
private val ArrearsRed = Color(0xFFC62828)
private val ArrearsRedBg = Color(0xFFFFEBEE)
private val PartialAmber = Color(0xFFC48212)
private val PartialAmberBg = Color(0xFFFFF3D1)

@Composable
fun PolicyPremiumCardScreen(
    plannerName: String,
    year: Int,
    statuses: List<PolicyYearStatus>,
    summary: PremiumPortfolioSummary,
    onBack: () -> Unit,
    onStepYear: (Int) -> Unit,
    onSelectYear: (Int) -> Unit,
    onSyncAccepted: () -> Unit,
    onSavePolicy: (
        existingId: Long,
        policyNo: String,
        holderName: String,
        phone: String,
        mode: PaymentMode,
        premiumAmount: Double,
        startMonth: Int,
        startYear: Int,
        note: String,
    ) -> Unit,
    onDeletePolicy: (Long) -> Unit,
    onSavePayment: (policyId: Long, month: Int, amount: Double, paidDate: String, note: String) -> Unit,
    onClearPayment: (policyId: Long, month: Int) -> Unit,
) {
    var isCardView by remember { mutableStateOf(true) }
    var filterMode by remember { mutableStateOf("ALL") } // ALL, ARREARS, PAID
    var search by remember { mutableStateOf("") }
    var showJumpYear by remember { mutableStateOf(false) }
    var showAddPolicy by remember { mutableStateOf(false) }
    var editingPolicy by remember { mutableStateOf<PremiumPolicy?>(null) }
    var paymentTarget by remember { mutableStateOf<Pair<PolicyYearStatus, Int>?>(null) }

    val filtered = remember(statuses, filterMode, search) {
        val q = search.trim().lowercase()
        statuses.filter { st ->
            val matchFilter = when (filterMode) {
                "ARREARS" -> st.arrearsAmount > 0.01
                "PAID" -> st.arrearsAmount <= 0.01 && st.expectedDueToDate > 0.0
                else -> true
            }
            val matchSearch = q.isEmpty() ||
                st.policy.policyNo.lowercase().contains(q) ||
                st.policy.holderName.lowercase().contains(q) ||
                st.policy.phone.contains(q)
            matchFilter && matchSearch
        }
    }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = "Policy Premium Card",
                subtitle = "$plannerName • $year (සීමාවක් නැති වසර)",
                accentColor = PaidGreen,
                icon = Icons.Rounded.AccountBalanceWallet,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onSyncAccepted,
                        modifier = Modifier.testTag("sync_accepted_premium_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = "Import Accepted policies",
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddPolicy = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("නව Policy") },
                containerColor = PaidGreen,
                contentColor = Color.White,
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("premium_add_policy_fab"),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 96.dp),
        ) {
            // Unlimited Year Selector Bar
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
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { onStepYear(-1) },
                            modifier = Modifier.testTag("premium_prev_year"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous year")
                        }
                        TextButton(
                            onClick = { showJumpYear = true },
                            modifier = Modifier.testTag("premium_year_jump_button"),
                        ) {
                            Text(
                                text = "වසර $year (වෙනස් කරන්න)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        IconButton(
                            onClick = { onStepYear(1) },
                            modifier = Modifier.testTag("premium_next_year"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next year")
                        }
                    }
                }
            }

            // Executive Collection & Arrears Hero Card
            item {
                PremiumHeroSummaryCard(year = year, summary = summary)
            }

            // Search + Card/Sheet view toggle + Filters
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("Policy No හෝ නම සොයන්න") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("premium_search_input"),
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = isCardView,
                        onClick = { isCardView = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = { Icon(Icons.Rounded.GridView, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    ) {
                        Text("Cards")
                    }
                    SegmentedButton(
                        selected = !isCardView,
                        onClick = { isCardView = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = { Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    ) {
                        Text("Sheet")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = filterMode == "ALL",
                        onClick = { filterMode = "ALL" },
                        label = { Text("සියල්ල (${statuses.size})") },
                    )
                    FilterChip(
                        selected = filterMode == "ARREARS",
                        onClick = { filterMode = "ARREARS" },
                        label = { Text("හිඟ මුදල් (${summary.policiesWithArrears})") },
                    )
                    FilterChip(
                        selected = filterMode == "PAID",
                        onClick = { filterMode = "PAID" },
                        label = { Text("සම්පූර්ණයි") },
                    )
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyPipelineState(
                        title = "තවමත් Policy Premium වාර්තා නොමැත",
                        subtitle = "+ නව Policy බොත්තමෙන් හෝ ඉහළ Sync බොත්තමෙන් Accepted පොලිසි එක් කරන්න.",
                    )
                }
            } else if (isCardView) {
                itemsIndexed(filtered, key = { _, st -> st.policy.id }) { idx, st ->
                    CreativePolicyCard(
                        index = idx + 1,
                        status = st,
                        onEditPolicy = { editingPolicy = st.policy },
                        onTapMonth = { m -> paymentTarget = st to m },
                    )
                }
            } else {
                item {
                    PolicyPremiumSheetTable(
                        statuses = filtered,
                        onEditPolicy = { editingPolicy = it },
                        onTapMonth = { st, m -> paymentTarget = st to m },
                    )
                }
            }
        }
    }

    if (showJumpYear) {
        JumpToAnyYearDialog(
            currentYear = year,
            onDismiss = { showJumpYear = false },
            onSelectYear = onSelectYear,
        )
    }

    if (showAddPolicy) {
        PolicyEditorDialog(
            defaultYear = year,
            existing = null,
            onDismiss = { showAddPolicy = false },
            onSave = { pNo, name, phone, mode, amt, sM, sY, note ->
                onSavePolicy(0L, pNo, name, phone, mode, amt, sM, sY, note)
                showAddPolicy = false
            },
        )
    }

    editingPolicy?.let { pol ->
        PolicyEditorDialog(
            defaultYear = year,
            existing = pol,
            onDismiss = { editingPolicy = null },
            onSave = { pNo, name, phone, mode, amt, sM, sY, note ->
                onSavePolicy(pol.id, pNo, name, phone, mode, amt, sM, sY, note)
                editingPolicy = null
            },
            onDelete = {
                onDeletePolicy(pol.id)
                editingPolicy = null
            },
        )
    }

    paymentTarget?.let { (status, month) ->
        PremiumPaymentDialog(
            policy = status.policy,
            year = year,
            month = month,
            existingPayment = status.paymentsByMonth[month],
            onDismiss = { paymentTarget = null },
            onSave = { amount, date, note ->
                onSavePayment(status.policy.id, month, amount, date, note)
                paymentTarget = null
            },
            onClear = {
                onClearPayment(status.policy.id, month)
                paymentTarget = null
            },
        )
    }
}

@Composable
private fun PremiumHeroSummaryCard(
    year: Int,
    summary: PremiumPortfolioSummary,
) {
    val pct = if (summary.totalDueToDate > 0.0) {
        ((summary.totalCollected / summary.totalDueToDate) * 100.0).coerceIn(0.0, 100.0)
    } else 0.0

    Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0A2540), Color(0xFF0F3D5E), Color(0xFF0E7C66))
                    )
                )
                .padding(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$year වාරික එකතු කිරීමේ සාරාංශය",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.0f%% එකතු වී ඇත", pct),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                // Crisp progress bar
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp),
                ) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.22f),
                        size = size,
                        cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                    )
                    val w = (size.width * (pct / 100.0)).toFloat()
                    if (w > 0f) {
                        drawRoundRect(
                            color = Color(0xFF5AD4B7),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeroMiniStat(
                        label = "එකතු වූ (Total)",
                        value = "රු. ${formatRs(summary.totalCollected)}",
                        valueColor = Color(0xFF7AF0CF),
                        modifier = Modifier.weight(1f),
                    )
                    HeroMiniStat(
                        label = "හිඟ මුදල (Arrears)",
                        value = "රු. ${formatRs(summary.totalArrears)}",
                        valueColor = if (summary.totalArrears > 0.01) Color(0xFFFFB4AB) else Color(0xFF7AF0CF),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniStat(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun CreativePolicyCard(
    index: Int,
    status: PolicyYearStatus,
    onEditPolicy: () -> Unit,
    onTapMonth: (Int) -> Unit,
) {
    val policy = status.policy
    val todayCal = remember { Calendar.getInstance() }
    val curYear = todayCal.get(Calendar.YEAR)
    val curMonth = todayCal.get(Calendar.MONTH) + 1
    val hasArrears = status.arrearsAmount > 0.01

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (hasArrears) ArrearsRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "#$index",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${policy.policyNo} • ${policy.holderName}",
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${policy.paymentMode.sinhalaLabel} (${policy.paymentMode.shortLabel}) • රු. ${formatRs(policy.premiumAmount)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (policy.phone.isNotBlank()) PhoneDialButton(phone = policy.phone)
                IconButton(onClick = onEditPolicy) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit policy", modifier = Modifier.size(18.dp))
                }
            }

            // 12 Month visual payment strip (2 neat rows of 6)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(1..6, 7..12).forEach { range ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        range.forEach { m ->
                            val isDue = policy.isDueInMonth(status.year, m)
                            val paid = status.paymentsByMonth[m]?.paidAmount ?: 0.0
                            val isPastOrNow = status.year < curYear || (status.year == curYear && m <= curMonth)

                            val (bg, fg) = when {
                                paid >= policy.premiumAmount && paid > 0.0 -> PaidGreenBg to PaidGreen
                                paid > 0.0 -> PartialAmberBg to PartialAmber
                                isDue && isPastOrNow -> ArrearsRedBg to ArrearsRed
                                else -> MaterialTheme.colorScheme.surfaceContainerLow to MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Surface(
                                onClick = { onTapMonth(m) },
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(
                                    0.5.dp,
                                    if (isDue && isPastOrNow && paid <= 0.0) ArrearsRed.copy(alpha = 0.5f) else Color.Transparent,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("month_pill_${policy.id}_$m"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = PremiumCalculator.MONTH_SHORT[m - 1],
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = when {
                                            paid > 0.0 -> "✓"
                                            isDue && isPastOrNow -> "!"
                                            isDue -> "•"
                                            else -> "-"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Totals + Arrears Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "එකතුව: රු. ${formatRs(status.totalCollected)}",
                    style = MaterialTheme.typography.titleSmall,
                    color = PaidGreen,
                    fontWeight = FontWeight.Bold,
                )
                Surface(
                    color = if (hasArrears) ArrearsRedBg else PaidGreenBg,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (hasArrears) {
                            Icon(
                                Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ArrearsRed,
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (hasArrears) "හිඟ: රු. ${formatRs(status.arrearsAmount)}" else "හිඟ නොමැත",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasArrears) ArrearsRed else PaidGreen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PolicyPremiumSheetTable(
    statuses: List<PolicyYearStatus>,
    onEditPolicy: (PremiumPolicy) -> Unit,
    onTapMonth: (PolicyYearStatus, Int) -> Unit,
) {
    val todayCal = remember { Calendar.getInstance() }
    val curYear = todayCal.get(Calendar.YEAR)
    val curMonth = todayCal.get(Calendar.MONTH) + 1
    val hScroll = rememberScrollState()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Sticky Left Columns matching Photo: No | Policy No / Name
            Column(modifier = Modifier.width(128.dp)) {
                SheetCell(
                    text = "No / Policy & Name",
                    width = 128.dp,
                    height = 46.dp,
                    bold = true,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                statuses.forEachIndexed { idx, st ->
                    SheetCell(
                        text = "${idx + 1}. ${st.policy.policyNo}\n${st.policy.holderName}",
                        width = 128.dp,
                        height = 50.dp,
                        bold = true,
                        align = TextAlign.Start,
                        bg = MaterialTheme.colorScheme.surfaceContainerLow,
                        onClick = { onEditPolicy(st.policy) },
                    )
                }
            }

            // Scrollable Columns: Mode | Premium | JAN..DEC | TOTAL | හිඟ
            Column(modifier = Modifier.horizontalScroll(hScroll)) {
                Row {
                    SheetCell("Mode", 48.dp, 46.dp, true, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    SheetCell("Premium", 72.dp, 46.dp, true, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    PremiumCalculator.MONTH_SHORT.forEach { m ->
                        SheetCell(m, 58.dp, 46.dp, true, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                    SheetCell("TOTAL", 76.dp, 46.dp, true, MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                    SheetCell("හිඟ මුදල", 78.dp, 46.dp, true, ArrearsRedBg, ArrearsRed)
                }

                statuses.forEach { st ->
                    val pol = st.policy
                    Row {
                        SheetCell(pol.paymentMode.shortLabel, 48.dp, 50.dp, true)
                        SheetCell(formatCompact(pol.premiumAmount), 72.dp, 50.dp)
                        for (m in 1..12) {
                            val paid = st.paymentsByMonth[m]?.paidAmount ?: 0.0
                            val isDue = pol.isDueInMonth(st.year, m)
                            val isPastOrNow = st.year < curYear || (st.year == curYear && m <= curMonth)
                            val bg = when {
                                paid >= pol.premiumAmount && paid > 0.0 -> PaidGreenBg
                                paid > 0.0 -> PartialAmberBg
                                isDue && isPastOrNow -> ArrearsRedBg
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val fg = when {
                                paid >= pol.premiumAmount && paid > 0.0 -> PaidGreen
                                paid > 0.0 -> PartialAmber
                                isDue && isPastOrNow -> ArrearsRed
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            SheetCell(
                                text = when {
                                    paid > 0.0 -> formatCompact(paid)
                                    isDue && isPastOrNow -> "හිඟ"
                                    else -> "-"
                                },
                                width = 58.dp,
                                height = 50.dp,
                                bold = paid > 0.0 || (isDue && isPastOrNow),
                                bg = bg,
                                textColor = fg,
                                onClick = { onTapMonth(st, m) },
                            )
                        }
                        SheetCell(
                            text = formatCompact(st.totalCollected),
                            width = 76.dp,
                            height = 50.dp,
                            bold = true,
                            bg = PaidGreenBg.copy(alpha = 0.5f),
                            textColor = PaidGreen,
                        )
                        SheetCell(
                            text = if (st.arrearsAmount > 0.01) formatCompact(st.arrearsAmount) else "0",
                            width = 78.dp,
                            height = 50.dp,
                            bold = true,
                            bg = if (st.arrearsAmount > 0.01) ArrearsRedBg else MaterialTheme.colorScheme.surface,
                            textColor = if (st.arrearsAmount > 0.01) ArrearsRed else PaidGreen,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetCell(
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

private fun formatCompact(v: Double): String =
    if (v == 0.0) "0"
    else if (v % 1.0 == 0.0) String.format(Locale.US, "%,.0f", v)
    else String.format(Locale.US, "%,.1f", v)
