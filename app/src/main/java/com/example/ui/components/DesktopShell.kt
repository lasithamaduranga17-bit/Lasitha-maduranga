package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AgentAccount
import com.example.ui.PipelineCounts
import com.example.ui.SyncUiState
import com.example.ui.model.PipelineStage
import com.example.ui.navigation.AppRoutes

enum class WindowLayoutMode {
    COMPACT,  // Phone (< 600.dp)
    MEDIUM,   // Tablet / small desktop window (600..919.dp)
    EXPANDED, // PC / desktop / wide tablet (>= 920.dp)
}

@Composable
fun AdaptiveDesktopShell(
    agent: AgentAccount,
    currentRoute: String?,
    counts: PipelineCounts,
    syncState: SyncUiState,
    pendingSyncCount: Int,
    onNavigate: (String) -> Unit,
    onCheckSyncNow: () -> Unit,
    onExportCsv: () -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val mode = when {
            maxWidth >= 920.dp -> WindowLayoutMode.EXPANDED
            maxWidth >= 600.dp -> WindowLayoutMode.MEDIUM
            else -> WindowLayoutMode.COMPACT
        }

        when (mode) {
            WindowLayoutMode.COMPACT -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    content()
                }
            }

            WindowLayoutMode.MEDIUM -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    CompactDesktopRail(
                        agent = agent,
                        currentRoute = currentRoute,
                        unresolvedAlerts = counts.unresolvedAlerts,
                        isOnline = syncState.isOnline,
                        onNavigate = onNavigate,
                        onCheckSyncNow = onCheckSyncNow,
                        onExportCsv = onExportCsv,
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        content()
                    }
                }
            }

            WindowLayoutMode.EXPANDED -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    DesktopSidebar(
                        agent = agent,
                        currentRoute = currentRoute,
                        counts = counts,
                        syncState = syncState,
                        pendingSyncCount = pendingSyncCount,
                        onNavigate = onNavigate,
                        onCheckSyncNow = onCheckSyncNow,
                        onExportCsv = onExportCsv,
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactDesktopRail(
    agent: AgentAccount,
    currentRoute: String?,
    unresolvedAlerts: Int,
    isOnline: Boolean,
    onNavigate: (String) -> Unit,
    onCheckSyncNow: () -> Unit,
    onExportCsv: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(76.dp)
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = "Agent Activity",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RailNavButton(
                    icon = Icons.Rounded.Dashboard,
                    label = "Home",
                    selected = currentRoute == AppRoutes.HOME,
                    onClick = { onNavigate(AppRoutes.HOME) },
                    testTag = "rail_home",
                )
                RailNavButton(
                    icon = Icons.Rounded.Savings,
                    label = "Income",
                    selected = currentRoute == AppRoutes.INCOME_PLANNING,
                    onClick = { onNavigate(AppRoutes.INCOME_PLANNING) },
                    testTag = "rail_income",
                )
                RailNavButton(
                    icon = Icons.Rounded.CalendarMonth,
                    label = "Daily",
                    selected = currentRoute == AppRoutes.DAILY_ACTIVITY_REVIEW,
                    onClick = { onNavigate(AppRoutes.DAILY_ACTIVITY_REVIEW) },
                    testTag = "rail_daily",
                )
                RailNavButton(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    label = "Premium",
                    selected = currentRoute == AppRoutes.POLICY_PREMIUM_CARD,
                    onClick = { onNavigate(AppRoutes.POLICY_PREMIUM_CARD) },
                    testTag = "rail_premium",
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                RailNavButton(
                    icon = if (agent.isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.WarningAmber,
                    label = if (agent.isAdmin) "Admin" else "Report",
                    selected = currentRoute == AppRoutes.ADMIN,
                    badgeCount = unresolvedAlerts,
                    onClick = { onNavigate(AppRoutes.ADMIN) },
                    testTag = "rail_admin",
                )
                RailNavButton(
                    icon = Icons.Rounded.Person,
                    label = "Profile",
                    selected = currentRoute == AppRoutes.PROFILE,
                    onClick = { onNavigate(AppRoutes.PROFILE) },
                    testTag = "rail_profile",
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            IconButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .pointerHoverIcon(PointerIcon.Hand)
                    .testTag("rail_export_csv"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Export CSV for Excel / PC",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }

            IconButton(
                onClick = onCheckSyncNow,
                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand),
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = if (isOnline) "Online" else "Offline",
                    tint = if (isOnline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                )
            }
        }
    }
}

@Composable
private fun RailNavButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .pointerHoverIcon(PointerIcon.Hand)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                if (badgeCount > 0) {
                    Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                        Text("$badgeCount")
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DesktopSidebar(
    agent: AgentAccount,
    currentRoute: String?,
    counts: PipelineCounts,
    syncState: SyncUiState,
    pendingSyncCount: Int,
    onNavigate: (String) -> Unit,
    onCheckSyncNow: () -> Unit,
    onExportCsv: () -> Unit,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_agent_logo)
    } else {
        null
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(256.dp)
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
        ) {
            // Brand header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                AsyncImage(
                    model = R.drawable.ic_agent_logo,
                    contentDescription = "Agent Activity logo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Agent Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "PC & Android Workspace",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Active agent badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = agent.name.trim().take(1).uppercase().ifEmpty { "A" },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = agent.name,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (agent.isAdmin) "Admin" else agent.email,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable menu
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                SidebarItem(
                    label = "Dashboard (මුල් තිරය)",
                    icon = Icons.Rounded.Dashboard,
                    selected = currentRoute == AppRoutes.HOME,
                    onClick = { onNavigate(AppRoutes.HOME) },
                    testTag = "sidebar_home",
                )

                SidebarSectionTitle("සැලසුම් & වාරික (ඕනෑම වසරක්)")
                SidebarItem(
                    label = "My Income Planning",
                    icon = Icons.Rounded.Savings,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    selected = currentRoute == AppRoutes.INCOME_PLANNING,
                    onClick = { onNavigate(AppRoutes.INCOME_PLANNING) },
                    testTag = "sidebar_income",
                )
                SidebarItem(
                    label = "Daily Activity Review",
                    icon = Icons.Rounded.CalendarMonth,
                    iconTint = MaterialTheme.colorScheme.primary,
                    selected = currentRoute == AppRoutes.DAILY_ACTIVITY_REVIEW,
                    onClick = { onNavigate(AppRoutes.DAILY_ACTIVITY_REVIEW) },
                    testTag = "sidebar_daily",
                )
                SidebarItem(
                    label = "Policy Premium Card",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    selected = currentRoute == AppRoutes.POLICY_PREMIUM_CARD,
                    onClick = { onNavigate(AppRoutes.POLICY_PREMIUM_CARD) },
                    testTag = "sidebar_premium",
                )

                SidebarSectionTitle("Activity පෙළගැස්ම (8)")
                PipelineStage.entries.forEach { stage ->
                    val count = when (stage) {
                        PipelineStage.NAMER_CALL -> counts.namerCall
                        PipelineStage.CALLED -> counts.called
                        PipelineStage.APPOINTMENTS -> counts.appointments
                        PipelineStage.VISITED -> counts.visited
                        PipelineStage.QUOTATIONS -> counts.quotations
                        PipelineStage.PROPOSAL -> counts.proposal
                        PipelineStage.FOLLOW_UP -> counts.followUp
                        PipelineStage.ACCEPTED -> counts.accepted
                    }
                    SidebarItem(
                        label = "${stage.stepNumber}. ${stage.title}",
                        icon = stage.icon,
                        iconTint = stage.accent,
                        countBadge = count,
                        selected = currentRoute == stage.route,
                        onClick = { onNavigate(stage.route) },
                        testTag = "sidebar_stage_${stage.route}",
                    )
                }

                SidebarSectionTitle("පද්ධතිය")
                SidebarItem(
                    label = if (agent.isAdmin) "Admin පුවරුව" else "ගැටළු වාර්තා",
                    icon = if (agent.isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.WarningAmber,
                    countBadge = counts.unresolvedAlerts.takeIf { it > 0 },
                    selected = currentRoute == AppRoutes.ADMIN,
                    onClick = { onNavigate(AppRoutes.ADMIN) },
                    testTag = "sidebar_admin",
                )
                SidebarItem(
                    label = "ගිණුම (Profile)",
                    icon = Icons.Rounded.Person,
                    selected = currentRoute == AppRoutes.PROFILE,
                    onClick = { onNavigate(AppRoutes.PROFILE) },
                    testTag = "sidebar_profile",
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            // PC Excel/CSV export button
            OutlinedButton(
                onClick = onExportCsv,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerHoverIcon(PointerIcon.Hand)
                    .testTag("sidebar_export_csv"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Excel / CSV Export",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Compact live sync indicator
            Surface(
                onClick = onCheckSyncNow,
                shape = RoundedCornerShape(12.dp),
                color = if (syncState.isOnline) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerHoverIcon(PointerIcon.Hand)
                    .testTag("sidebar_sync_status"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (syncState.isOnline) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (syncState.isOnline) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (syncState.isOnline) "Online" else "Offline",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    if (pendingSyncCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                        ) {
                            Text(
                                text = "$pendingSyncCount",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarSectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 10.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun SidebarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    iconTint: Color? = null,
    countBadge: Int? = null,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .pointerHoverIcon(PointerIcon.Hand)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    selected -> MaterialTheme.colorScheme.primary
                    iconTint != null -> iconTint
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (countBadge != null && countBadge > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                ) {
                    Text(
                        text = "$countBadge",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
