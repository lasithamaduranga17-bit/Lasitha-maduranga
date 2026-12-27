package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.AgentViewModel
import com.example.ui.PlanningViewModel
import com.example.ui.PremiumViewModel
import com.example.ui.SyncViewModel
import com.example.ui.components.AdaptiveDesktopShell
import com.example.ui.navigation.AppRoutes
import com.example.ui.util.CsvExporter
import kotlinx.coroutines.launch
import com.example.ui.screens.AcceptedScreen
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.AppointmentNotesScreen
import com.example.ui.screens.AppointmentsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalledScreen
import com.example.ui.screens.CustomerJourneyScreen
import com.example.ui.screens.DailyActivityReviewScreen
import com.example.ui.screens.FollowUpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomePlanningScreen
import com.example.ui.screens.NamerCallScreen
import com.example.ui.screens.PolicyPremiumCardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProposalScreen
import com.example.ui.screens.QuotationsScreen
import com.example.ui.screens.VisitedScreen
import com.example.ui.theme.AgentActivityTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgentActivityTheme {
                AgentActivityApp()
            }
        }
    }
}

@Composable
private fun AgentActivityApp(
    vm: AgentViewModel = viewModel(),
    planningVm: PlanningViewModel = viewModel(),
    premiumVm: PremiumViewModel = viewModel(),
    syncVm: SyncViewModel = viewModel(),
) {
    val authState by vm.authState.collectAsStateWithLifecycle()
    val isOnline by syncVm.isOnline.collectAsStateWithLifecycle()
    val syncState by syncVm.syncState.collectAsStateWithLifecycle()
    val pendingSyncCount by syncVm.pendingCount.collectAsStateWithLifecycle()
    val syncQueueItems by syncVm.recentQueueItems.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        planningVm.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        premiumVm.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(Unit) {
        syncVm.toast.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }
    LaunchedEffect(authState.currentAgent?.id, authState.currentAgent?.isAdmin) {
        val ag = authState.currentAgent
        planningVm.bindAgent(ag?.id ?: -1L)
        premiumVm.bindAgent(ag?.id ?: -1L, ag?.isAdmin ?: false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            authState.isCheckingSession -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            authState.currentAgent == null -> {
                AuthScreen(
                    authState = authState,
                    isOnline = isOnline,
                    onLogin = vm::login,
                    onRegister = vm::register,
                    onClearError = vm::clearAuthError,
                    onRefreshNetwork = syncVm::checkNowAndSync,
                )
            }

            else -> {
                val activeAgent = authState.currentAgent!!
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                val context = LocalContext.current
                val coroutineScope = rememberCoroutineScope()

                val allAgents by vm.allAgents.collectAsStateWithLifecycle()
                val customers by vm.customers.collectAsStateWithLifecycle()
                val calls by vm.calls.collectAsStateWithLifecycle()
                val appointments by vm.appointments.collectAsStateWithLifecycle()
                val visits by vm.visits.collectAsStateWithLifecycle()
                val quotations by vm.quotations.collectAsStateWithLifecycle()
                val proposals by vm.proposals.collectAsStateWithLifecycle()
                val followUps by vm.followUps.collectAsStateWithLifecycle()
                val acceptedPolicies by vm.acceptedPolicies.collectAsStateWithLifecycle()
                val alerts by vm.alerts.collectAsStateWithLifecycle()
                val updateNotices by vm.updateNotices.collectAsStateWithLifecycle()
                val counts by vm.counts.collectAsStateWithLifecycle()
                val searchQuery by vm.globalSearchQuery.collectAsStateWithLifecycle()
                val premiumYear by premiumVm.selectedYear.collectAsStateWithLifecycle()
                val premiumStatuses by premiumVm.policyStatuses.collectAsStateWithLifecycle()

                val exportLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/csv"),
                ) { uri ->
                    if (uri != null) {
                        val csvContent = CsvExporter.buildFullReportCsv(
                            agentName = activeAgent.name,
                            customers = customers,
                            calls = calls,
                            appointments = appointments,
                            visits = visits,
                            quotations = quotations,
                            proposals = proposals,
                            followUps = followUps,
                            accepted = acceptedPolicies,
                            premiumYear = premiumYear,
                            premiumStatuses = premiumStatuses,
                        )
                        coroutineScope.launch {
                            val result = CsvExporter.writeCsvToUri(context, uri, csvContent)
                            result.onSuccess {
                                snackbarHostState.showSnackbar("Excel / CSV වාර්තාව සාර්ථකව සුරැකුණි!")
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar("Export අසාර්ථක විය: ${err.localizedMessage ?: "Error"}")
                            }
                        }
                    }
                }

                val triggerExportCsv: () -> Unit = {
                    val fileName = "Agent_Activity_${premiumYear}.csv"
                    exportLauncher.launch(fileName)
                }

                val navigateTopLevel: (String) -> Unit = { targetRoute ->
                    if (currentRoute != targetRoute) {
                        navController.navigate(targetRoute) {
                            popUpTo(AppRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }

                AdaptiveDesktopShell(
                    agent = activeAgent,
                    currentRoute = currentRoute,
                    counts = counts,
                    syncState = syncState,
                    pendingSyncCount = pendingSyncCount,
                    onNavigate = navigateTopLevel,
                    onCheckSyncNow = syncVm::checkNowAndSync,
                    onExportCsv = triggerExportCsv,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onPreviewKeyEvent { keyEvent ->
                                if (keyEvent.type == KeyEventType.KeyUp &&
                                    keyEvent.key == Key.Escape &&
                                    currentRoute != null &&
                                    currentRoute != AppRoutes.HOME
                                ) {
                                    navController.popBackStack()
                                    true
                                } else {
                                    false
                                }
                            },
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.HOME,
                        ) {
                            composable(AppRoutes.HOME) {
                                HomeScreen(
                                    agent = activeAgent,
                                    counts = counts,
                                    customers = customers,
                                    updateNotices = updateNotices,
                                    syncState = syncState,
                                    pendingSyncCount = pendingSyncCount,
                                    syncQueueItems = syncQueueItems,
                                    onCheckSyncNow = syncVm::checkNowAndSync,
                                    searchQuery = searchQuery,
                                    onSearchChange = vm::updateSearchQuery,
                                    onOpenStage = { stage -> navController.navigate(stage.route) },
                                    onOpenCustomerJourney = { id ->
                                        navController.navigate(AppRoutes.customerJourney(id))
                                    },
                                    onOpenIncomePlanning = { navController.navigate(AppRoutes.INCOME_PLANNING) },
                                    onOpenDailyReview = { navController.navigate(AppRoutes.DAILY_ACTIVITY_REVIEW) },
                                    onOpenPremiumCard = { navController.navigate(AppRoutes.POLICY_PREMIUM_CARD) },
                                    onOpenAdmin = { navController.navigate(AppRoutes.ADMIN) },
                                    onOpenProfile = { navController.navigate(AppRoutes.PROFILE) },
                                    onExportCsv = triggerExportCsv,
                                )
                            }

                    composable(AppRoutes.NAMER_CALL) {
                        NamerCallScreen(
                            customers = customers,
                            onBack = { navController.popBackStack() },
                            onAddCustomer = { name, addr, phone, note ->
                                vm.addCustomer(name, addr, phone, note)
                            },
                            onBulkAdd = { pairs -> vm.bulkAddCustomers(pairs) },
                            onUpdateCustomer = vm::updateCustomer,
                            onDeleteCustomer = vm::deleteCustomer,
                            onOpenJourney = { id ->
                                navController.navigate(AppRoutes.customerJourney(id))
                            },
                        )
                    }

                    composable(AppRoutes.CALLED) {
                        CalledScreen(
                            customers = customers,
                            calls = calls,
                            onBack = { navController.popBackStack() },
                            onSaveCall = { customer, callDate, contactedDate, nextCallDate, note, createAppt ->
                                vm.saveCall(
                                    customer = customer,
                                    callDate = callDate,
                                    contactedDate = contactedDate,
                                    nextCallDate = nextCallDate,
                                    note = note,
                                    createAppointmentAutomatically = createAppt,
                                )
                            },
                            onDeleteCall = vm::deleteCall,
                            onNavigateAppointments = { navController.navigate(AppRoutes.APPOINTMENTS) },
                        )
                    }

                    composable(AppRoutes.APPOINTMENTS) {
                        AppointmentsScreen(
                            customers = customers,
                            appointments = appointments,
                            onBack = { navController.popBackStack() },
                            onSaveAppointment = vm::saveAppointment,
                            onOpenNotesPage = { apptId ->
                                navController.navigate(AppRoutes.appointmentNotes(apptId))
                            },
                            onDeleteAppointment = vm::deleteAppointment,
                        )
                    }

                    composable(
                        route = AppRoutes.APPOINTMENT_NOTES,
                        arguments = listOf(navArgument("appointmentId") { type = NavType.LongType }),
                    ) { backStackEntry ->
                        val apptId = backStackEntry.arguments?.getLong("appointmentId") ?: -1L
                        val appointment = appointments.firstOrNull { it.id == apptId }
                        if (appointment != null) {
                            AppointmentNotesScreen(
                                appointment = appointment,
                                onBack = { navController.popBackStack() },
                                onSave = vm::updateAppointment,
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable(AppRoutes.VISITED) {
                        VisitedScreen(
                            customers = customers,
                            visits = visits,
                            onBack = { navController.popBackStack() },
                            onSaveVisit = vm::saveVisit,
                            onDeleteVisit = vm::deleteVisit,
                        )
                    }

                    composable(AppRoutes.QUOTATIONS) {
                        QuotationsScreen(
                            customers = customers,
                            quotations = quotations,
                            onBack = { navController.popBackStack() },
                            onSaveQuotation = vm::saveQuotation,
                            onDeleteQuotation = vm::deleteQuotation,
                        )
                    }

                    composable(AppRoutes.PROPOSAL) {
                        ProposalScreen(
                            customers = customers,
                            proposals = proposals,
                            onBack = { navController.popBackStack() },
                            onSaveProposal = vm::saveProposal,
                            onDeleteProposal = vm::deleteProposal,
                        )
                    }

                    composable(AppRoutes.FOLLOW_UP) {
                        FollowUpScreen(
                            customers = customers,
                            followUps = followUps,
                            onBack = { navController.popBackStack() },
                            onSaveFollowUp = vm::saveFollowUp,
                            onDeleteFollowUp = vm::deleteFollowUp,
                        )
                    }

                    composable(AppRoutes.ACCEPTED) {
                        AcceptedScreen(
                            customers = customers,
                            policies = acceptedPolicies,
                            onBack = { navController.popBackStack() },
                            onSaveAccepted = vm::saveAccepted,
                            onDeleteAccepted = vm::deleteAccepted,
                        )
                    }

                    composable(
                        route = AppRoutes.CUSTOMER_JOURNEY,
                        arguments = listOf(navArgument("customerId") { type = NavType.LongType }),
                    ) { backStackEntry ->
                        val cid = backStackEntry.arguments?.getLong("customerId") ?: -1L
                        val customer = customers.firstOrNull { it.id == cid }
                        if (customer != null) {
                            CustomerJourneyScreen(
                                customer = customer,
                                calls = calls.filter { it.customerId == cid },
                                appointments = appointments.filter { it.customerId == cid },
                                visits = visits.filter { it.customerId == cid },
                                quotations = quotations.filter { it.customerId == cid },
                                proposals = proposals.filter { it.customerId == cid },
                                followUps = followUps.filter { it.customerId == cid },
                                accepted = acceptedPolicies.filter { it.customerId == cid },
                                onBack = { navController.popBackStack() },
                                onOpenAppointmentNotes = { apptId ->
                                    navController.navigate(AppRoutes.appointmentNotes(apptId))
                                },
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable(AppRoutes.ADMIN) {
                        AdminScreen(
                            currentAgent = activeAgent,
                            allAgents = allAgents,
                            customers = customers,
                            acceptedPolicies = acceptedPolicies,
                            alerts = alerts,
                            updateNotices = updateNotices,
                            onBack = { navController.popBackStack() },
                            onScanMissed = vm::scanMissedActivities,
                            onReportIssue = { t, d -> vm.reportIssue(t, d) },
                            onToggleAlertResolved = vm::toggleAlertResolved,
                            onPublishUpdate = vm::publishUpdate,
                            onDeleteNotice = vm::deleteUpdateNotice,
                            onFeedbackMessage = { msg -> vm.showMessage(msg) },
                        )
                    }

                    composable(AppRoutes.PROFILE) {
                        ProfileScreen(
                            agent = activeAgent,
                            onBack = { navController.popBackStack() },
                            onLogout = vm::logout,
                        )
                    }

                    composable(AppRoutes.INCOME_PLANNING) {
                        val period by planningVm.selectedPeriod.collectAsStateWithLifecycle()
                        val header by planningVm.incomeHeader.collectAsStateWithLifecycle()
                        val entries by planningVm.incomeEntries.collectAsStateWithLifecycle()
                        val yearEntries by planningVm.incomeEntriesForYear.collectAsStateWithLifecycle()
                        IncomePlanningScreen(
                            period = period,
                            header = header,
                            entries = entries,
                            yearEntries = yearEntries,
                            onBack = { navController.popBackStack() },
                            onSelectPeriod = planningVm::selectPeriod,
                            onStepMonth = planningVm::stepMonth,
                            onSaveHeader = planningVm::saveIncomeHeader,
                            onSaveEntry = planningVm::saveIncomeEntry,
                        )
                    }

                    composable(AppRoutes.DAILY_ACTIVITY_REVIEW) {
                        val period by planningVm.selectedPeriod.collectAsStateWithLifecycle()
                        val summary by planningVm.dailySummary.collectAsStateWithLifecycle()
                        val cells by planningVm.dailyCells.collectAsStateWithLifecycle()
                        val yearCells by planningVm.dailyCellsForYear.collectAsStateWithLifecycle()
                        val customHolidays by planningVm.customHolidaysForYear.collectAsStateWithLifecycle()
                        DailyActivityReviewScreen(
                            agentDefaultName = activeAgent.name,
                            period = period,
                            summary = summary,
                            cells = cells,
                            yearCells = yearCells,
                            customHolidays = customHolidays,
                            onBack = { navController.popBackStack() },
                            onSelectPeriod = planningVm::selectPeriod,
                            onStepMonth = planningVm::stepMonth,
                            onSyncPipeline = {
                                planningVm.syncFromPipeline(
                                    customers = customers,
                                    calls = calls,
                                    appointments = appointments,
                                    visits = visits,
                                    quotations = quotations,
                                    proposals = proposals,
                                    followUps = followUps,
                                    accepted = acceptedPolicies,
                                )
                            },
                            onSaveCell = planningVm::saveDailyCell,
                            onSaveSummary = planningVm::saveDailySummary,
                            onAddCustomHoliday = planningVm::addCustomHoliday,
                            onRemoveCustomHoliday = planningVm::removeCustomHoliday,
                        )
                    }

                    composable(AppRoutes.POLICY_PREMIUM_CARD) {
                        val year by premiumVm.selectedYear.collectAsStateWithLifecycle()
                        val statuses by premiumVm.policyStatuses.collectAsStateWithLifecycle()
                        val summary by premiumVm.portfolioSummary.collectAsStateWithLifecycle()
                        PolicyPremiumCardScreen(
                            plannerName = activeAgent.name,
                            year = year,
                            statuses = statuses,
                            summary = summary,
                            onBack = { navController.popBackStack() },
                            onStepYear = premiumVm::stepYear,
                            onSelectYear = premiumVm::selectYear,
                            onSyncAccepted = { premiumVm.importFromAccepted(acceptedPolicies) },
                            onSavePolicy = premiumVm::savePolicy,
                            onDeletePolicy = premiumVm::deletePolicy,
                            onSavePayment = premiumVm::savePayment,
                            onClearPayment = premiumVm::clearPayment,
                        )
                    }
                }
            }
        }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding(),
        )
    }
}
