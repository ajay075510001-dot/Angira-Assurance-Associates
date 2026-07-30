package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun ProposalReportModal(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = "Report",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Angira System Architecture & Proposal",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                // Body content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ProposalSectionHeader(
                        icon = Icons.Default.Code,
                        title = "1. Recommended Tech Stack"
                    )
                    TechStackCard()

                    ProposalSectionHeader(
                        icon = Icons.Default.Description,
                        title = "2. Database Schema Overview"
                    )
                    DbSchemaCard()

                    ProposalSectionHeader(
                        icon = Icons.Default.Route,
                        title = "3. Complete User Flow"
                    )
                    UserFlowCard()

                    ProposalSectionHeader(
                        icon = Icons.Default.Lock,
                        title = "4. Security & Compliance Standards"
                    )
                    SecurityCard()
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Close Architecture Report", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ProposalSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            ),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun TechStackCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TechItem("Mobile Frontend", "Kotlin, Jetpack Compose, Material 3, Navigation Compose")
            TechItem("Backend API", "Node.js (Express / NestJS) / Kotlin Ktor microservices")
            TechItem("Database", "Room (Local Offline First) & PostgreSQL / Firebase Firestore")
            TechItem("AI Engine", "Server-side Gemini 2.5 Flash API for policy analysis & OCR")
            TechItem("Payment Gateway", "Razorpay / Stripe / PayPal API with UPI & GST invoice webhook")
            TechItem("Push Alerts", "Firebase Cloud Messaging (FCM) & SMS Gateway (Twilio / MSG91)")
        }
    }
}

@Composable
private fun TechItem(label: String, detail: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
        Text("$label: ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(detail, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DbSchemaCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CodeSnippetBlock(
                title = "USERS TABLE",
                code = "userId (PK), fullName, phone, email, isAuthenticated, isBiometricEnabled, membershipTier"
            )
            CodeSnippetBlock(
                title = "POLICIES TABLE",
                code = "id (PK), policyNumber, insurerName, policyType, sumInsured, annualPremium, dueDate, documentUriName, status"
            )
            CodeSnippetBlock(
                title = "COMPARISON_PLANS TABLE",
                code = "id (PK), providerName, planName, category, minAge, maxAge, sumInsuredOptionsCsv, startingPremium, claimSettlementRatio, keyBenefitsCsv, exclusionsCsv, ridersCsv"
            )
            CodeSnippetBlock(
                title = "PAYMENT_TRANSACTIONS TABLE",
                code = "id (PK), transactionId, serviceType, consultationFee, gstAmount, totalPaid, timestamp, paymentMode, invoiceNumber, status"
            )
            CodeSnippetBlock(
                title = "CLAIM_TICKETS TABLE",
                code = "id (PK), ticketId, policyNumber, category, description, status, dateCreated"
            )
        }
    }
}

@Composable
private fun CodeSnippetBlock(title: String, code: String) {
    Column {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0F172A))
                .padding(8.dp)
        ) {
            Text(code, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF38BDF8))
        }
    }
}

@Composable
private fun UserFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FlowStep("1. Onboarding", "OTP / Biometric authentication & instant portfolio profile creation.")
            FlowStep("2. Policy Vault", "Fetch/Upload existing policies. View automated renewal alerts & Gemini AI summaries.")
            FlowStep("3. Aggregator Compare", "Filter top plans across companies. Select up to 3 for side-by-side comparison.")
            FlowStep("4. Service & Payment", "Book Angira advisory services. Pay via UPI/Card. Download GST Tax Invoice.")
            FlowStep("5. Claim Desk", "File one-click claim assistance tickets with live status tracking & WhatsApp support.")
            FlowStep("6. Admin CRM", "Angira team monitors users, updates fees, resolves tickets, and maintains insurance plans.")
        }
    }
}

@Composable
private fun FlowStep(step: String, desc: String) {
    Column {
        Text(step, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
        Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SecurityCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("• Encryption: AES-256 for vault documents & TLS 1.3 in transit.", fontSize = 12.sp)
            Text("• Data Protection: GDPR & IRDAI compliance standards for insurance privacy.", fontSize = 12.sp)
            Text("• Biometric Lock: Local Android KeyStore hardware biometric auth.", fontSize = 12.sp)
            Text("• Payment Compliance: PCI-DSS compliant tokenized payment flow.", fontSize = 12.sp)
        }
    }
}
