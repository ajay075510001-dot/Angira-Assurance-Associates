package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GeminiModel
import com.example.data.PaymentTransactionEntity
import com.example.ui.screens.*

sealed class NavTab(val title: String, val icon: ImageVector) {
    object Dashboard : NavTab("Dashboard", Icons.Default.Shield)
    object GeminiAi : NavTab("Gemini AI", Icons.Default.AutoAwesome)
    object Compare : NavTab("Compare", Icons.Default.CompareArrows)
    object Payments : NavTab("Payments", Icons.Default.Receipt)
    object Claims : NavTab("Claim Desk", Icons.Default.ContactSupport)
    object AdminCrm : NavTab("Admin CRM", Icons.Default.AdminPanelSettings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: AngiraViewModel
) {
    var selectedTab by remember { mutableStateOf<NavTab>(NavTab.Dashboard) }
    var showProposalReportModal by remember { mutableStateOf(false) }
    var showVeoAnimator by remember { mutableStateOf(false) }
    var showCameraScanner by remember { mutableStateOf(false) }

    val user by viewModel.user.collectAsStateWithLifecycle()
    val policies by viewModel.policies.collectAsStateWithLifecycle()
    val comparisonPlans by viewModel.comparisonPlans.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val claimTickets by viewModel.claimTickets.collectAsStateWithLifecycle()

    val categoryFilter by viewModel.categoryFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val maxPremiumFilter by viewModel.maxPremiumFilter.collectAsStateWithLifecycle()
    val selectedCompareIds by viewModel.selectedComparePlanIds.collectAsStateWithLifecycle()

    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val selectedModel by viewModel.selectedModel.collectAsStateWithLifecycle()
    val enableSearchGrounding by viewModel.enableSearchGrounding.collectAsStateWithLifecycle()
    val enableHighThinking by viewModel.enableHighThinking.collectAsStateWithLifecycle()
    val systemRole by viewModel.systemRole.collectAsStateWithLifecycle()

    val aiResponse by viewModel.aiResponse.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val latestInvoice by viewModel.latestInvoice.collectAsStateWithLifecycle()

    var activeInvoiceForDialog by remember { mutableStateOf<PaymentTransactionEntity?>(null) }

    // Show invoice dialog when payment succeeds or user clicks "GST Receipt"
    val showDialog = latestInvoice ?: activeInvoiceForDialog

    if (showCameraScanner) {
        CameraPolicyScannerScreen(
            onBack = { showCameraScanner = false },
            onSavePolicy = { pNum, ins, pType, hName, sum, prem, date, doc, ben ->
                viewModel.addPolicy(pNum, ins, pType, hName, sum, prem, date, doc, ben)
            }
        )
        return
    }

    if (showVeoAnimator) {
        VeoVideoAnimatorScreen(
            onBack = { showVeoAnimator = false },
            onAttachToClaim = { policyNum, desc ->
                viewModel.createClaimTicket(policyNum, "Veo Video Inspection", desc)
                showVeoAnimator = false
                selectedTab = NavTab.Claims
            }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 6.dp,
                windowInsets = WindowInsets(0.dp)
            ) {
                val tabs = listOf(
                    NavTab.Dashboard,
                    NavTab.GeminiAi,
                    NavTab.Compare,
                    NavTab.Payments,
                    NavTab.Claims,
                    NavTab.AdminCrm
                )
                tabs.forEach { tab ->
                    val isSelected = selectedTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                tab.icon,
                                contentDescription = tab.title,
                                tint = if (isSelected) Color(0xFF001D35) else Color(0xFF64748B)
                            )
                        },
                        label = {
                            Text(
                                tab.title,
                                fontSize = 10.sp,
                                maxLines = 1,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color(0xFF0061A4) else Color(0xFF64748B)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFFD1E4FF)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                NavTab.Dashboard -> {
                    DashboardScreen(
                        user = user,
                        policies = policies,
                        aiResponse = aiResponse,
                        isAiLoading = isAiLoading,
                        onAddPolicy = { pNum, ins, pType, hName, sum, prem, date, doc, ben ->
                            viewModel.addPolicy(pNum, ins, pType, hName, sum, prem, date, doc, ben)
                        },
                        onDeletePolicy = { viewModel.deletePolicy(it) },
                        onAskAi = {
                            viewModel.sendChatMessage(it)
                            selectedTab = NavTab.GeminiAi
                        },
                        onRequestClaimTicket = { pNum, cat, desc ->
                            viewModel.createClaimTicket(pNum, cat, desc)
                        },
                        onOpenProposalReport = { showProposalReportModal = true },
                        onOpenScanner = { showCameraScanner = true }
                    )
                }

                NavTab.GeminiAi -> {
                    GeminiChatbotScreen(
                        chatMessages = chatMessages,
                        isAiLoading = isAiLoading,
                        selectedModel = selectedModel,
                        enableSearchGrounding = enableSearchGrounding,
                        enableHighThinking = enableHighThinking,
                        systemRole = systemRole,
                        onModelSelected = { viewModel.setSelectedModel(it) },
                        onSearchGroundingToggled = { viewModel.setEnableSearchGrounding(it) },
                        onHighThinkingToggled = { viewModel.setEnableHighThinking(it) },
                        onSystemRoleChanged = { viewModel.setSystemRole(it) },
                        onSendMessage = { viewModel.sendChatMessage(it) },
                        onOpenVeoAnimator = { showVeoAnimator = true }
                    )
                }

                NavTab.Compare -> {
                    ComparisonScreen(
                        plans = comparisonPlans,
                        categoryFilter = categoryFilter,
                        searchQuery = searchQuery,
                        maxPremiumFilter = maxPremiumFilter,
                        selectedCompareIds = selectedCompareIds,
                        onCategorySelected = { viewModel.setCategoryFilter(it) },
                        onSearchQueryChanged = { viewModel.setSearchQuery(it) },
                        onMaxPremiumChanged = { viewModel.setMaxPremiumFilter(it) },
                        onToggleCompare = { viewModel.togglePlanForComparison(it) },
                        onClearCompare = { viewModel.clearComparisonSelection() },
                        onBookConsultation = { serviceName, fee ->
                            viewModel.processPayment(serviceName, fee, "UPI - Google Pay")
                            selectedTab = NavTab.Payments
                        }
                    )
                }

                NavTab.Payments -> {
                    PaymentsScreen(
                        transactions = transactions,
                        onProcessPayment = { serviceName, fee, mode ->
                            viewModel.processPayment(serviceName, fee, mode)
                        },
                        onViewReceipt = { txn ->
                            activeInvoiceForDialog = txn
                        }
                    )
                }

                NavTab.Claims -> {
                    ClaimSupportScreen(
                        tickets = claimTickets,
                        policies = policies,
                        onCreateTicket = { pNum, cat, desc ->
                            viewModel.createClaimTicket(pNum, cat, desc)
                        },
                        onUpdateTicketStatus = { id, status ->
                            viewModel.updateTicketStatus(id, status)
                        }
                    )
                }

                NavTab.AdminCrm -> {
                    AdminCrmScreen(
                        user = user,
                        transactions = transactions,
                        tickets = claimTickets,
                        comparisonPlans = comparisonPlans,
                        onUpdateTicketStatus = { id, status ->
                            viewModel.updateTicketStatus(id, status)
                        },
                        onAddComparisonPlan = { prov, plan, cat, prem, csr, ben, exc, rid ->
                            viewModel.addComparisonPlan(prov, plan, cat, prem, csr, ben, exc, rid)
                        }
                    )
                }
            }
        }
    }

    // Invoice Popup Dialog
    showDialog?.let { txn ->
        InvoiceDialog(
            transaction = txn,
            onDismiss = {
                viewModel.clearLatestInvoice()
                activeInvoiceForDialog = null
            }
        )
    }

    // Architecture & Proposal Modal
    if (showProposalReportModal) {
        ProposalReportModal(
            onDismiss = { showProposalReportModal = false }
        )
    }
}
