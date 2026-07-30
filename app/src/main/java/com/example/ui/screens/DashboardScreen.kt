package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PolicyEntity
import com.example.data.UserEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: UserEntity?,
    policies: List<PolicyEntity>,
    aiResponse: String?,
    isAiLoading: Boolean,
    onAddPolicy: (String, String, String, String, Double, Double, String, String, String) -> Unit,
    onDeletePolicy: (PolicyEntity) -> Unit,
    onAskAi: (String) -> Unit,
    onRequestClaimTicket: (String, String, String) -> Unit,
    onOpenProposalReport: () -> Unit,
    onOpenScanner: () -> Unit = {}
) {
    val context = LocalContext.current
    var showAddPolicyDialog by remember { mutableStateOf(false) }
    var showClaimModal by remember { mutableStateOf(false) }
    var showDocVaultModal by remember { mutableStateOf(false) }
    var selectedDocPolicy by remember { mutableStateOf<PolicyEntity?>(null) }
    var aiQueryText by remember { mutableStateOf("") }

    val totalSumInsured = policies.sumOf { it.sumInsured }
    val totalAnnualPremium = policies.sumOf { it.annualPremium }
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    val userInitials = remember(user?.fullName) {
        val name = user?.fullName ?: "User"
        name.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercase() }
            .take(2)
            .joinToString("")
            .ifEmpty { "U" }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Column {
                            Text(
                                "GOOD MORNING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                user?.fullName ?: "Insurance Portfolio",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color(0xFF001D35)
                            )
                        }
                    }
                },
                actions = {
                    // Profile Initials Circle Badge
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD1E4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            userInitials,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF001D35)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onOpenScanner) {
                        Icon(
                            imageVector = Icons.Default.Camera,
                            contentDescription = "Scan Document",
                            tint = Color(0xFF0061A4)
                        )
                    }
                    IconButton(onClick = onOpenProposalReport) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Architecture Report",
                            tint = Color(0xFF0061A4)
                        )
                    }
                    IconButton(onClick = { showDocVaultModal = true }) {
                        Icon(
                            imageVector = Icons.Default.FolderSpecial,
                            contentDescription = "Document Vault",
                            tint = Color(0xFF0061A4)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF7F9FC)
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddPolicyDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add Policy", fontWeight = FontWeight.Bold) },
                containerColor = Color(0xFF0061A4),
                contentColor = Color.White,
                shape = RoundedCornerShape(20.dp)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(2.dp)) }

            // Clean Minimalist Hero Portfolio Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0061A4)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF0061A4),
                                        Color(0xFF00497D)
                                    )
                                )
                            )
                            .padding(22.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Total Active Coverage",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFFD1E4FF)
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        "${policies.size} Active Policies",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                currencyFormat.format(totalSumInsured),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column {
                                    Text("Annual Premium", fontSize = 11.sp, color = Color(0xFFD1E4FF))
                                    Text(
                                        currencyFormat.format(totalAnnualPremium),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Button(
                                    onClick = { showDocVaultModal = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.22f)),
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text("Manage", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Renewal Alert Banner (Dynamic based on real active policies)
            val renewalPolicy = policies.firstOrNull { it.status.contains("Renewal", ignoreCase = true) }
                ?: policies.minByOrNull { it.dueDate }

            if (renewalPolicy != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFFEF3C7))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF3C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Renewal Alert: ${renewalPolicy.insurerName} (${renewalPolicy.policyType})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    "Due on ${renewalPolicy.dueDate} • Pol #: ${renewalPolicy.policyNumber}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDCFCE7),
                                modifier = Modifier.clickable {
                                    Toast.makeText(context, "Initiating renewal payment for ${renewalPolicy.policyNumber}", Toast.LENGTH_SHORT).show()
                                }
                            ) {
                                Text(
                                    "RENEW",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    color = Color(0xFF15803D),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Camera,
                        label = "Scan Policy",
                        subtitle = "Camera AI OCR",
                        bgColor = Color(0xFFDCFCE7),
                        iconTint = Color(0xFF059669),
                        onClick = onOpenScanner
                    )
                    QuickActionButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.CompareArrows,
                        label = "Compare Plans",
                        subtitle = "Best plans for you",
                        bgColor = Color(0xFFEEF2F6),
                        iconTint = Color(0xFF0061A4),
                        onClick = { showClaimModal = true }
                    )
                    QuickActionButton(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.FolderSpecial,
                        label = "Doc Vault",
                        subtitle = "Encrypted storage",
                        bgColor = Color(0xFFFEF3C7),
                        iconTint = Color(0xFFD97706),
                        onClick = { showDocVaultModal = true }
                    )
                }
            }

            // Gemini AI Policy Assistant Box
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFD1E4FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFF0061A4),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Angira Gemini AI Policy Consultant",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF001D35)
                            )
                        }

                        OutlinedTextField(
                            value = aiQueryText,
                            onValueChange = { aiQueryText = it },
                            placeholder = { Text("Ask about policy coverage, riders, 80D tax, claim process...", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (aiQueryText.isNotBlank()) {
                                            onAskAi(aiQueryText)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color(0xFF0061A4))
                                }
                            },
                            shape = RoundedCornerShape(14.dp)
                        )

                        if (isAiLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF0061A4))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini AI is analyzing your policy data...", fontSize = 12.sp, color = Color(0xFF64748B))
                            }
                        } else if (!aiResponse.isNullOrBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF7F9FC))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = aiResponse,
                                    fontSize = 12.sp,
                                    color = Color(0xFF0F172A),
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }

            // Section Header: My Managed Policies
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Upcoming Renewals & Policies",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF001D35)
                    )
                    Text(
                        "See All",
                        color = Color(0xFF0061A4),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            Toast.makeText(context, "DigiLocker / CKYC integration sync triggered", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            // Policy List
            items(policies, key = { it.id }) { policy ->
                PolicyItemCard(
                    policy = policy,
                    onViewDoc = {
                        selectedDocPolicy = policy
                        showDocVaultModal = true
                    },
                    onDelete = { onDeletePolicy(policy) },
                    onClaimRequest = {
                        onRequestClaimTicket(policy.policyNumber, "Claim Assistance", "Urgent claim help requested for ${policy.insurerName}")
                        Toast.makeText(context, "Claim Ticket Created!", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }

    // Add Policy Modal Dialog
    if (showAddPolicyDialog) {
        AddPolicyDialog(
            onDismiss = { showAddPolicyDialog = false },
            onSave = { pNum, ins, pType, hName, sum, prem, date, doc, ben ->
                onAddPolicy(pNum, ins, pType, hName, sum, prem, date, doc, ben)
                showAddPolicyDialog = false
                Toast.makeText(context, "Policy Added Successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Document Vault Modal
    if (showDocVaultModal) {
        DocumentVaultModal(
            policies = policies,
            selectedPolicy = selectedDocPolicy,
            onDismiss = {
                showDocVaultModal = false
                selectedDocPolicy = null
            }
        )
    }

    // One Click Claim Assistance Modal
    if (showClaimModal) {
        ClaimRequestDialog(
            policies = policies,
            onDismiss = { showClaimModal = false },
            onSubmit = { pNum, cat, desc ->
                onRequestClaimTicket(pNum, cat, desc)
                showClaimModal = false
                Toast.makeText(context, "Claim Ticket Submitted to Angira Desk!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
private fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    subtitle: String,
    bgColor: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(label, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text(subtitle, fontSize = 10.sp, color = Color(0xFF64748B))
            }
        }
    }
}

@Composable
private fun PolicyItemCard(
    policy: PolicyEntity,
    onViewDoc: () -> Unit,
    onDelete: () -> Unit,
    onClaimRequest: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val icon = when (policy.policyType.lowercase()) {
                        "health" -> Icons.Default.HealthAndSafety
                        "life" -> Icons.Default.Favorite
                        "motor" -> Icons.Default.DirectionsCar
                        "travel" -> Icons.Default.Flight
                        else -> Icons.Default.Shield
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFD1E4FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color(0xFF0061A4),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(policy.insurerName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF0F172A))
                        Text("Pol #: ${policy.policyNumber}", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (policy.status.contains("Renewal")) Color(0xFFFEF3C7) else Color(0xFFDCFCE7)
                ) {
                    Text(
                        policy.status.uppercase(),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        color = if (policy.status.contains("Renewal")) Color(0xFFD97706) else Color(0xFF15803D),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Sum Insured", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        currencyFormat.format(policy.sumInsured),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Annual Premium", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        currencyFormat.format(policy.annualPremium),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Text(
                text = "Key Benefits: ${policy.benefitsSummary}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onViewDoc) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View Policy PDF", fontSize = 12.sp)
                }

                Row {
                    OutlinedButton(
                        onClick = onClaimRequest,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Text("Claim Help", fontSize = 11.sp)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPolicyDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Double, Double, String, String, String) -> Unit
) {
    var pNum by remember { mutableStateOf("") }
    var insurer by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Health") }
    var holder by remember { mutableStateOf("") }
    var sumInsured by remember { mutableStateOf("") }
    var premium by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var benefits by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Active Policy", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pNum,
                    onValueChange = { pNum = it },
                    label = { Text("Policy Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = insurer,
                    onValueChange = { insurer = it },
                    label = { Text("Insurer Name (e.g. HDFC ERGO, Star)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = type,
                    onValueChange = { type = it },
                    label = { Text("Policy Type (Health, Life, Motor)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = sumInsured,
                    onValueChange = { sumInsured = it },
                    label = { Text("Sum Insured (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = premium,
                    onValueChange = { premium = it },
                    label = { Text("Annual Premium (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Next Renewal Date (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sumVal = sumInsured.toDoubleOrNull() ?: 500000.0
                    val premVal = premium.toDoubleOrNull() ?: 10000.0
                    onSave(pNum, insurer, type, holder, sumVal, premVal, dueDate, "$insurer-Doc.pdf", benefits)
                }
            ) {
                Text("Save Policy")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DocumentVaultModal(
    policies: List<PolicyEntity>,
    selectedPolicy: PolicyEntity?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val focusPolicy = selectedPolicy ?: policies.firstOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FolderSpecial, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Angira Document Vault", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Encrypted Vault Storage (AES-256)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF059669)
                )

                if (focusPolicy != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(focusPolicy.insurerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Document: ${focusPolicy.documentUriName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Policy #: ${focusPolicy.policyNumber}", fontSize = 11.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    Toast.makeText(context, "Opening PDF Viewer for ${focusPolicy.documentUriName}", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Preview Document PDF", fontSize = 12.sp)
                            }
                        }
                    }
                }

                Text("+ Upload New Policy Document PDF", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.clickable {
                    Toast.makeText(context, "Document PDF upload triggered", Toast.LENGTH_SHORT).show()
                })
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ClaimRequestDialog(
    policies: List<PolicyEntity>,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var pNum by remember { mutableStateOf(policies.firstOrNull()?.policyNumber ?: "") }
    var category by remember { mutableStateOf("Cashless Hospitalization Assistance") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("One-Click Claim Assistance", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Select your policy number and describe the claim scenario. Angira desk will manage pre-auth & query resolution.", fontSize = 12.sp)

                OutlinedTextField(
                    value = pNum,
                    onValueChange = { pNum = it },
                    label = { Text("Policy Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Claim Category") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Hospital / Incident Details") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(pNum, category, desc)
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
