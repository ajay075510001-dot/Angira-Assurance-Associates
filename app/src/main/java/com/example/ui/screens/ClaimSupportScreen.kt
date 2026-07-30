package com.example.ui.screens

import android.content.Intent
import android.net.Uri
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
import com.example.data.PolicyEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimSupportScreen(
    tickets: List<ClaimTicketEntity>,
    policies: List<PolicyEntity>,
    onCreateTicket: (String, String, String) -> Unit,
    onUpdateTicketStatus: (Int, String) -> Unit
) {
    val context = LocalContext.current
    var showNewTicketDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Angira Claim Desk & Help Center", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("24x7 Cashless Pre-Auth & Query Resolution", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewTicketDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Claim Ticket") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Support Hotlines Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=919876543210&text=Hi%20Angira%20Assurance,%20I%20need%20claim%20help"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Opening WhatsApp Desk...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = null, tint = Color(0xFF16A34A))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("WhatsApp Claim Desk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2FE)),
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001234567"))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Calling Toll Free Hotline: 1800-123-4567", Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.PhoneCallback, contentDescription = null, tint = Color(0xFF0284C7))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Toll Free 1800-123-4567", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                        }
                    }
                }
            }

            item {
                Text("Your Active Claim & Query Tickets", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            items(tickets, key = { it.id }) { tck ->
                TicketCard(
                    ticket = tck,
                    onMarkResolved = { onUpdateTicketStatus(tck.id, "RESOLVED") }
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showNewTicketDialog) {
        NewTicketModal(
            policies = policies,
            onDismiss = { showNewTicketDialog = false },
            onSubmit = { pNum, cat, desc ->
                onCreateTicket(pNum, cat, desc)
                showNewTicketDialog = false
                Toast.makeText(context, "Ticket Created! Desk ID assigned.", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun TicketCard(
    ticket: ClaimTicketEntity,
    onMarkResolved: () -> Unit
) {
    val statusColor = when (ticket.status) {
        "OPEN" -> Color(0xFFD97706)
        "IN_PROGRESS" -> Color(0xFF0284C7)
        "RESOLVED" -> Color(0xFF16A34A)
        else -> Color.Gray
    }

    val statusBg = when (ticket.status) {
        "OPEN" -> Color(0xFFFEF3C7)
        "IN_PROGRESS" -> Color(0xFFE0F2FE)
        "RESOLVED" -> Color(0xFFDCFCE7)
        else -> Color.LightGray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(ticket.ticketId, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                    Text("Pol #: ${ticket.policyNumber} • ${ticket.dateCreated}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusBg
                ) {
                    Text(
                        ticket.status,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            Text("Category: ${ticket.category}", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(ticket.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (ticket.status != "RESOLVED") {
                TextButton(onClick = onMarkResolved, modifier = Modifier.align(Alignment.End)) {
                    Text("Mark as Resolved", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun NewTicketModal(
    policies: List<PolicyEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var pNum by remember { mutableStateOf(policies.firstOrNull()?.policyNumber ?: "") }
    var category by remember { mutableStateOf("Pre-Auth Hospitalization") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Claim Support Ticket", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = pNum,
                    onValueChange = { pNum = it },
                    label = { Text("Policy Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Reimbursement, Cashless)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Issue Description") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pNum.isNotBlank() && desc.isNotBlank()) {
                        onSubmit(pNum, category, desc)
                    }
                }
            ) {
                Text("Submit Ticket")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
