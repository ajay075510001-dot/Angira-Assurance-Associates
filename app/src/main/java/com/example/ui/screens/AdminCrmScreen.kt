package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClaimTicketEntity
import com.example.data.ComparisonPlanEntity
import com.example.data.PaymentTransactionEntity
import com.example.data.UserEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCrmScreen(
    user: UserEntity?,
    transactions: List<PaymentTransactionEntity>,
    tickets: List<ClaimTicketEntity>,
    comparisonPlans: List<ComparisonPlanEntity>,
    onUpdateTicketStatus: (Int, String) -> Unit,
    onAddComparisonPlan: (String, String, String, Double, Double, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Overview CRM, 1: Manage Tickets, 2: Database Plans
    var showAddPlanDialog by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val totalRevenue = transactions.sumOf { it.totalPaid }
    val totalGstCollected = transactions.sumOf { it.gstAmount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Angira CRM Admin Panel", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Team Dashboard • Revenue & Aggregator Database", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // CRM Navigation Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Overview & Revenue", fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Tickets (${tickets.size})", fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Database (${comparisonPlans.size})", fontSize = 11.sp) }
                )
            }

            when (selectedTab) {
                0 -> {
                    // Overview & Metrics
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("ANGIRA BUSINESS METRICS", fontSize = 11.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.Bold)
                                    Text(currencyFormat.format(totalRevenue), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text("Total Consultation & Service Fees Collected", fontSize = 11.sp, color = Color(0xFFCBD5E1))

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF334155))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("GST Deposited (18%)", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                            Text(currencyFormat.format(totalGstCollected), fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B), fontSize = 13.sp)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Payment Success Rate", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                            Text("99.4% SUCCESS", fontWeight = FontWeight.Bold, color = Color(0xFF34D399), fontSize = 13.sp)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Registered Client Profile", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Client: ${user?.fullName ?: "Ajay Sharma"}", fontSize = 12.sp)
                                    Text("Contact: ${user?.phone ?: "+91 98765 43210"} • ${user?.email ?: "ajay.sharma@example.com"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Tier: ${user?.membershipTier ?: "Gold Client"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(60.dp)) }
                    }
                }

                1 -> {
                    // Manage Client Tickets
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(tickets, key = { it.id }) { ticket ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${ticket.ticketId} • Pol #: ${ticket.policyNumber}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(ticket.status, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text(ticket.description, fontSize = 12.sp)

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { onUpdateTicketStatus(ticket.id, "IN_PROGRESS") },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("In Progress", fontSize = 10.sp)
                                        }
                                        Button(
                                            onClick = { onUpdateTicketStatus(ticket.id, "RESOLVED") },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Mark Resolved", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(60.dp)) }
                    }
                }

                2 -> {
                    // Oversee Aggregator Database Plans
                    Column(modifier = Modifier.fillMaxSize()) {
                        Button(
                            onClick = { showAddPlanDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Plan to Aggregator Database")
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(comparisonPlans, key = { it.id }) { plan ->
                                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("${plan.providerName} - ${plan.planName}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text("Category: ${plan.category} • Premium: ₹${plan.startingPremium.toInt()}/yr • CSR: ${plan.claimSettlementRatio}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            item { Spacer(modifier = Modifier.height(60.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showAddPlanDialog) {
        AddPlanModal(
            onDismiss = { showAddPlanDialog = false },
            onSave = { prov, plan, cat, prem, csr, ben, exc, rid ->
                onAddComparisonPlan(prov, plan, cat, prem, csr, ben, exc, rid)
                showAddPlanDialog = false
                Toast.makeText(context, "New Plan Published to Aggregator DB!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun AddPlanModal(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, String, String, String) -> Unit
) {
    var provider by remember { mutableStateOf("Niva Bupa") }
    var planName by remember { mutableStateOf("ReAssure 2.0") }
    var category by remember { mutableStateOf("Health") }
    var premium by remember { mutableStateOf("11200") }
    var csr by remember { mutableStateOf("98.1") }
    var benefits by remember { mutableStateOf("Lock the premium, Unlimited ReAssure, No Room Rent Limit") }
    var exclusions by remember { mutableStateOf("30 days waiting period, Cosmetic surgeries") }
    var riders by remember { mutableStateOf("Safeguard Rider, Personal Accident Add-on") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Insurance Plan to Aggregator", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("Provider Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = planName, onValueChange = { planName = it }, label = { Text("Plan Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category (Health/Life/Motor)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = premium, onValueChange = { premium = it }, label = { Text("Starting Premium (₹)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = csr, onValueChange = { csr = it }, label = { Text("Claim Settlement Ratio %") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Key Benefits") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val premVal = premium.toDoubleOrNull() ?: 10000.0
                    val csrVal = csr.toDoubleOrNull() ?: 98.0
                    onSave(provider, planName, category, premVal, csrVal, benefits, exclusions, riders)
                }
            ) {
                Text("Publish to DB")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
