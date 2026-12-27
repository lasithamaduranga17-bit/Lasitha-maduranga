package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.SyncQueueItem
import com.example.data.SyncStatus
import com.example.ui.SyncUiState

private val OnlineGreen = Color(0xFF0E7C66)
private val OnlineGreenBg = Color(0xFFD6F5EC)
private val OfflineAmber = Color(0xFFB45309)
private val OfflineAmberBg = Color(0xFFFFF3D1)

@Composable
fun LiveSyncStatusBanner(
    syncState: SyncUiState,
    pendingCount: Int,
    queueItems: List<SyncQueueItem>,
    onCheckSyncNow: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSheet by remember { mutableStateOf(false) }

    val bg = if (syncState.isOnline) OnlineGreenBg else OfflineAmberBg
    val fg = if (syncState.isOnline) OnlineGreen else OfflineAmber
    val icon = when {
        syncState.isSyncing -> Icons.Rounded.CloudSync
        syncState.isOnline && pendingCount == 0 && syncState.isCloudConnected -> Icons.Rounded.CloudDone
        syncState.isOnline -> Icons.Rounded.Wifi
        else -> Icons.Rounded.WifiOff
    }

    Surface(
        onClick = { showSheet = true },
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_sync_status_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(fg.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (syncState.isOnline) {
                        "Online • අන්තර්ජාලය ඇත"
                    } else {
                        "Offline Mode • ඩේටා අවශ්‍ය නොවේ"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = when {
                        pendingCount > 0 && !syncState.isCloudConnected ->
                            "වෙනස්කම් $pendingCount ක් දුරකථනයේ සුරැකී ඇත (Auto-Sync Queue)"
                        pendingCount > 0 && syncState.isOnline ->
                            "වෙනස්කම් $pendingCount ක් යාවත්කාලීන වෙමින්..."
                        pendingCount > 0 ->
                            "අන්තර්ජාලය ලැබූ සැණින් වෙනස්කම් $pendingCount ක් sync වේ"
                        else -> "සියලුම දත්ත දුරකථනයේ සුරැකී ඇත"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = fg.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.Sync,
                contentDescription = "Open sync queue",
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
        }
    }

    if (showSheet) {
        AlertDialog(
            onDismissRequest = { showSheet = false },
            title = {
                Text(if (syncState.isOnline) "Sync & Connectivity (Online)" else "Offline Mode & Sync Queue")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (syncState.isCloudConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                    contentDescription = null,
                                    tint = if (syncState.isCloudConnected) OnlineGreen else OfflineAmber,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (syncState.isCloudConnected) "Cloud Sync සක්‍රීයයි" else "Cloud Sync තවම සම්බන්ධ නැත (Local Storage)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Text(
                                text = "මෙම ඇප් එක අන්තර්ජාලය නොමැතිව 100% වැඩ කරයි. සෑම වෙනස්කමක්ම පහත Sync Queue එකේ සුරැකෙන අතර Firebase සක්‍රීය කළ පසු අන්තර්ජාලය ලැබූ සැණින් ස්වයංක්‍රීයව cloud වෙත යාවත්කාලීන වේ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            syncState.lastMessage?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    Text(
                        text = "පෝලිම්ගත වෙනස්කම් (${queueItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (queueItems.isEmpty()) {
                        Text(
                            text = "තවමත් වෙනස්කම් සටහන් වී නොමැත.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        LazyColumn(modifier = Modifier.height(190.dp)) {
                            items(queueItems, key = { it.id }) { item ->
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${item.entityType} • ${item.action}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = if (item.status == SyncStatus.SYNCED) "SYNCED" else "PENDING",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.status == SyncStatus.SYNCED) OnlineGreen else OfflineAmber,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = item.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = DateUtils.formatDateTime(item.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { onCheckSyncNow() },
                    modifier = Modifier.testTag("sync_check_now_button"),
                ) {
                    Text("දැන් පරීක්ෂා කරන්න")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSheet = false }) {
                    Text("වසන්න")
                }
            },
        )
    }
}
