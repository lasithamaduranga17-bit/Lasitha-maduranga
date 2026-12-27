package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CloudSyncTransport
import com.example.data.NetworkMonitor
import com.example.data.SyncQueueItem
import com.example.data.SyncStatus
import com.example.data.UnconfiguredCloudTransport
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SyncUiState(
    val isOnline: Boolean = false,
    val isSyncing: Boolean = false,
    val isCloudConnected: Boolean = false,
    val lastAttemptAt: Long? = null,
    val lastMessage: String? = null,
)

class SyncViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).appDao()
    private val networkMonitor = NetworkMonitor(application)
    private val transport: CloudSyncTransport = UnconfiguredCloudTransport

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val pendingCount: StateFlow<Int> = dao.observePendingSyncCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val recentQueueItems: StateFlow<List<SyncQueueItem>> = dao.observeRecentSyncItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _syncState = MutableStateFlow(
        SyncUiState(
            isOnline = networkMonitor.checkCurrentConnectivity(),
            isCloudConnected = transport.isCloudBackendConnected,
        )
    )
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    private val _toast = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toast: SharedFlow<String> = _toast.asSharedFlow()

    private var wasOffline = !networkMonitor.checkCurrentConnectivity()

    init {
        viewModelScope.launch {
            networkMonitor.isOnline.collect { online ->
                _syncState.value = _syncState.value.copy(isOnline = online)
                if (online && wasOffline) {
                    // Connectivity restored -> automatically trigger sync engine
                    triggerSync(autoTriggered = true)
                }
                wasOffline = !online
            }
        }
    }

    fun checkNowAndSync() {
        networkMonitor.refresh()
        val online = networkMonitor.checkCurrentConnectivity()
        _syncState.value = _syncState.value.copy(isOnline = online)
        triggerSync(autoTriggered = false)
    }

    private fun triggerSync(autoTriggered: Boolean) {
        viewModelScope.launch {
            val online = networkMonitor.checkCurrentConnectivity()
            if (!online) {
                _syncState.value = _syncState.value.copy(
                    isOnline = false,
                    isSyncing = false,
                    lastAttemptAt = System.currentTimeMillis(),
                    lastMessage = "අන්තර්ජාල සම්බන්ධතාවය නොමැත — දත්ත දුරකථනයේ ආරක්ෂිතව සුරැකේ.",
                )
                if (!autoTriggered) {
                    _toast.tryEmit("Offline Mode — දත්ත දුරකථනයේ ආරක්ෂිතව සුරැකේ")
                }
                return@launch
            }

            val pending = dao.observePendingSyncItems().first()
            if (pending.isEmpty()) {
                _syncState.value = _syncState.value.copy(
                    isOnline = true,
                    isSyncing = false,
                    lastAttemptAt = System.currentTimeMillis(),
                    lastMessage = "යාවත්කාලීන කිරීමට නව වෙනස්කම් නොමැත.",
                )
                return@launch
            }

            if (!transport.isCloudBackendConnected) {
                // Keep all records safely PENDING until a cloud backend (Firebase) is connected.
                _syncState.value = _syncState.value.copy(
                    isOnline = true,
                    isSyncing = false,
                    isCloudConnected = false,
                    lastAttemptAt = System.currentTimeMillis(),
                    lastMessage = "අන්තර්ජාලය ඇත! වෙනස්කම් ${pending.size} ක් දුරකථනයේ පෝලිම්ගතව ඇත. Cloud Sync සඳහා Firebase සක්‍රීය කළ යුතුය.",
                )
                if (autoTriggered) {
                    _toast.tryEmit("අන්තර්ජාලය හමුවිය — වෙනස්කම් ${pending.size} ක් sync කිරීමට Cloud සැකසුම අවශ්‍යයි")
                }
                return@launch
            }

            _syncState.value = _syncState.value.copy(isSyncing = true)
            transport.pushItems(pending)
                .onSuccess { count ->
                    val now = System.currentTimeMillis()
                    dao.markSyncItems(pending.map { it.id }, SyncStatus.SYNCED, now)
                    _syncState.value = _syncState.value.copy(
                        isOnline = true,
                        isSyncing = false,
                        lastAttemptAt = now,
                        lastMessage = "වෙනස්කම් $count ක් සාර්ථකව යාවත්කාලීන විය!",
                    )
                    _toast.tryEmit("Auto-Sync සම්පූර්ණයි ($count)")
                }
                .onFailure { err ->
                    _syncState.value = _syncState.value.copy(
                        isOnline = true,
                        isSyncing = false,
                        lastAttemptAt = System.currentTimeMillis(),
                        lastMessage = err.message ?: "Sync දෝෂයකි.",
                    )
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkMonitor.unregister()
    }
}
