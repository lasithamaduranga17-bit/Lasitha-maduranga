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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ADMIN_EMAIL
import com.example.data.APP_VERSION_NAME
import com.example.data.AcceptedPolicyRecord
import com.example.data.AgentAccount
import com.example.data.AlertReport
import com.example.data.AppUpdateNotice
import com.example.data.Customer
import com.example.data.DateUtils
import com.example.ui.components.LocalModeNoticeBanner
import com.example.ui.components.PipelineTopBar
import com.example.ui.util.EmailHelper

@Composable
fun AdminScreen(
    currentAgent: AgentAccount,
    allAgents: List<AgentAccount>,
    customers: List<Customer>,
    acceptedPolicies: List<AcceptedPolicyRecord>,
    alerts: List<AlertReport>,
    updateNotices: List<AppUpdateNotice>,
    onBack: () -> Unit,
    onScanMissed: () -> Unit,
    onReportIssue: (title: String, description: String) -> Unit,
    onToggleAlertResolved: (AlertReport) -> Unit,
    onPublishUpdate: (versionName: String, title: String, message: String) -> Unit,
    onDeleteNotice: (Long) -> Unit,
    onFeedbackMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    var issueTitle by remember { mutableStateOf("") }
    var issueDescription by remember { mutableStateOf("") }
    var updateVersion by remember { mutableStateOf(APP_VERSION_NAME) }
    var updateTitle by remember { mutableStateOf("") }
    var updateMessage by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            PipelineTopBar(
                title = if (currentAgent.isAdmin) "Admin පාලන පුවරුව" else "ගැටළු වාර්තා",
                subtitle = if (currentAgent.isAdmin) ADMIN_EMAIL else "Admin වෙත දැනුම් දෙන්න",
                accentColor = MaterialTheme.colorScheme.primary,
                icon = if (currentAgent.isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.WarningAmber,
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 36.dp),
        ) {
            item { LocalModeNoticeBanner() }

            if (currentAgent.isAdmin) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "මෙම දුරකථනයේ ලියාපදිංචි නියෝජිතයින් (${allAgents.size})",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            allAgents.forEach { ag ->
                                val agentCustomers = customers.count { it.agentId == ag.id }
                                val agentPolicies = acceptedPolicies.count { it.agentId == ag.id }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = ag.name + if (ag.isAdmin) " (Admin)" else "",
                                                style = MaterialTheme.typography.titleSmall,
                                            )
                                            Text(
                                                text = "$agentCustomers නම් • $agentPolicies පොලිසි",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                        Text(
                                            text = "${ag.email} • ${ag.phone}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Publish App Update Notice (Admin only)
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Campaign,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "යාවත්කාලීන නිවේදන (Admin Only)",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            OutlinedTextField(
                                value = updateVersion,
                                onValueChange = { updateVersion = it },
                                label = { Text("Version") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = updateTitle,
                                onValueChange = { updateTitle = it },
                                label = { Text("නිවේදන මාතෘකාව") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = updateMessage,
                                onValueChange = { updateMessage = it },
                                label = { Text("විස්තරය") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Button(
                                onClick = {
                                    onPublishUpdate(updateVersion, updateTitle, updateMessage)
                                    updateTitle = ""
                                    updateMessage = ""
                                },
                                modifier = Modifier.fillMaxWidth().testTag("publish_update_button"),
                            ) {
                                Text("නිවේදනය ප්‍රකාශ කරන්න")
                            }
                            updateNotices.forEach { notice ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${notice.title} (v${notice.versionName})",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                        Text(
                                            text = notice.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteNotice(notice.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete notice",
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Scan overdue & send issue report form (available to all agents)
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "දෝෂ / අතපසුවීම් වාර්තා කරන්න",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        OutlinedButton(
                            onClick = onScanMissed,
                            modifier = Modifier.fillMaxWidth().testTag("scan_missed_button"),
                        ) {
                            Icon(Icons.Rounded.Radar, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("මඟහැරුණු Follow Up / ඇමතුම් පරීක්ෂා කරන්න")
                        }
                        OutlinedTextField(
                            value = issueTitle,
                            onValueChange = { issueTitle = it },
                            label = { Text("ගැටළුවේ මාතෘකාව") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("issue_title_input"),
                        )
                        OutlinedTextField(
                            value = issueDescription,
                            onValueChange = { issueDescription = it },
                            label = { Text("විස්තරය") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth().testTag("issue_description_input"),
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Button(
                                onClick = {
                                    onReportIssue(issueTitle, issueDescription)
                                    issueTitle = ""
                                    issueDescription = ""
                                },
                                modifier = Modifier.weight(1f).testTag("submit_issue_button"),
                            ) {
                                Text("Log කරන්න")
                            }
                            OutlinedButton(
                                onClick = {
                                    val launched = EmailHelper.openAdminEmailReport(
                                        context = context,
                                        subject = issueTitle.ifBlank { "Agent Activity Alert - ${currentAgent.name}" },
                                        body = "Agent: ${currentAgent.name} (${currentAgent.email})\nPhone: ${currentAgent.phone}\n\n${issueDescription.ifBlank { "Summary report attached." }}",
                                    )
                                    if (!launched) {
                                        onFeedbackMessage("ඊමේල් ඇප් එකක් හමු නොවීය.")
                                    }
                                },
                                modifier = Modifier.weight(1f).testTag("email_admin_button"),
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Email යවන්න")
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "අනතුරු ඇඟවීම් සහ දෝෂ සටහන් (${alerts.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            if (alerts.isEmpty()) {
                item {
                    Text(
                        text = "දැනට වාර්තා වූ ගැටළු හෝ අතපසුවීම් නොමැත.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(alerts, key = { it.id }) { alert ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (alert.isResolved) {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = if (alert.isResolved) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = if (alert.isResolved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = alert.title, style = MaterialTheme.typography.titleSmall)
                                Text(text = alert.description, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "${alert.agentName} • ${DateUtils.formatDateTime(alert.createdAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (currentAgent.isAdmin) {
                                IconButton(onClick = { onToggleAlertResolved(alert) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Mark resolved",
                                        tint = if (alert.isResolved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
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
