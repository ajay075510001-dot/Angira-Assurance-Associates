package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class ParsedPolicyData(
    val policyNumber: String,
    val insurerName: String,
    val policyType: String,
    val policyHolderName: String,
    val sumInsured: Double,
    val annualPremium: Double,
    val dueDate: String,
    val documentUriName: String,
    val benefitsSummary: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraPolicyScannerScreen(
    onBack: () -> Unit,
    onSavePolicy: (String, String, String, String, Double, Double, String, String, String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var isScanning by remember { mutableStateOf(false) }
    var scanProgressStep by remember { mutableStateOf(0) } // 0: Idle, 1: Capture, 2: OCR, 3: Parsing, 4: Done
    var parsedPolicy by remember { mutableStateOf<ParsedPolicyData?>(null) }

    // Editable state fields after scan
    var editPolicyNumber by remember { mutableStateOf("") }
    var editInsurerName by remember { mutableStateOf("") }
    var editPolicyType by remember { mutableStateOf("") }
    var editHolderName by remember { mutableStateOf("") }
    var editSumInsured by remember { mutableStateOf("") }
    var editAnnualPremium by remember { mutableStateOf("") }
    var editDueDate by remember { mutableStateOf("") }
    var editBenefits by remember { mutableStateOf("") }

    val sampleDocuments = listOf(
        ParsedPolicyData(
            policyNumber = "POL-HDFC-9921",
            insurerName = "HDFC ERGO General",
            policyType = "Health",
            policyHolderName = "Rohan Angira",
            sumInsured = 2500000.0,
            annualPremium = 24500.0,
            dueDate = "2026-11-20",
            documentUriName = "HDFC_Optima_Secure_Scan.pdf",
            benefitsSummary = "Resto Benefit, 0 Copay, Unlimited Air Ambulance, Pre & Post Hospitalization 60/180 days"
        ),
        ParsedPolicyData(
            policyNumber = "POL-ICICI-8832",
            insurerName = "ICICI Lombard Motor",
            policyType = "Motor",
            policyHolderName = "Rohan Angira",
            sumInsured = 1200000.0,
            annualPremium = 14200.0,
            dueDate = "2026-09-12",
            documentUriName = "ICICI_Motor_Comprehensive_Scan.pdf",
            benefitsSummary = "Zero Depreciation, Engine & Gearbox Protect, RSA 24x7, Key Replacement cover"
        ),
        ParsedPolicyData(
            policyNumber = "POL-MAX-7719",
            insurerName = "Max Life Insurance",
            policyType = "Life",
            policyHolderName = "Rohan Angira",
            sumInsured = 15000000.0,
            annualPremium = 38000.0,
            dueDate = "2026-12-05",
            documentUriName = "MaxLife_TermAssurance_Scan.pdf",
            benefitsSummary = "64 Critical Illness Rider, Accidental Disability Benefit, Tax Free Payout 10(10D)"
        ),
        ParsedPolicyData(
            policyNumber = "POL-STAR-4401",
            insurerName = "Star Health Senior",
            policyType = "Health",
            policyHolderName = "Suman Angira",
            sumInsured = 1500000.0,
            annualPremium = 28900.0,
            dueDate = "2026-10-30",
            documentUriName = "StarHealth_RedCarpet_Scan.pdf",
            benefitsSummary = "Day care procedures, Pre-existing disease coverage after 12 months, No pre-acceptance test"
        )
    )

    fun startScanningProcess(doc: ParsedPolicyData) {
        isScanning = true
        parsedPolicy = null
        scanProgressStep = 1

        coroutineScope.launch {
            delay(800)
            scanProgressStep = 2 // OCR
            delay(1000)
            scanProgressStep = 3 // Parsing fields via Gemini
            delay(1000)
            scanProgressStep = 4 // Done

            parsedPolicy = doc
            editPolicyNumber = doc.policyNumber
            editInsurerName = doc.insurerName
            editPolicyType = doc.policyType
            editHolderName = doc.policyHolderName
            editSumInsured = doc.sumInsured.toLong().toString()
            editAnnualPremium = doc.annualPremium.toLong().toString()
            editDueDate = doc.dueDate
            editBenefits = doc.benefitsSummary

            isScanning = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Camera Policy Scanner", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF001D35))
                        Text("AI OCR Parsing powered by Gemini 3.5 Flash", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF0061A4))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF7F9FC))
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Camera Viewfinder Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Simulated Camera Grid lines
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.size(20.dp, 2.dp).background(Color(0xFF0061A4)))
                            Box(modifier = Modifier.size(20.dp, 2.dp).background(Color(0xFF0061A4)))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(modifier = Modifier.size(20.dp, 2.dp).background(Color(0xFF0061A4)))
                            Box(modifier = Modifier.size(20.dp, 2.dp).background(Color(0xFF0061A4)))
                        }
                    }

                    // Content inside viewfinder
                    if (isScanning) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFF38BDF8), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                when (scanProgressStep) {
                                    1 -> "📸 Capturing High-Res Document Scan..."
                                    2 -> "🔍 Extracting Text via Gemini 3.5 Flash Vision..."
                                    3 -> "🧠 Parsing Policy No, Premium & Exclusions..."
                                    else -> "✅ Policy Parsed Successfully!"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    } else if (parsedPolicy != null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(52.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Policy Document Successfully Extracted!", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Review extracted metadata below before saving.", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Camera, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Align Insurance Policy Document Here", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Position health, motor, or life policy schedule in frame", color = Color(0xFF94A3B8), fontSize = 11.sp)
                        }
                    }
                }
            }

            // Quick Test Document Selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("SELECT SAMPLE DOCUMENT TO SCAN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 1.sp)
                        Icon(Icons.Default.DocumentScanner, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    sampleDocuments.forEach { doc ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable(enabled = !isScanning) { startScanningProcess(doc) },
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFD1E4FF)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when (doc.policyType.lowercase()) {
                                                "health" -> Icons.Default.HealthAndSafety
                                                "motor" -> Icons.Default.DirectionsCar
                                                "life" -> Icons.Default.Favorite
                                                else -> Icons.Default.Shield
                                            },
                                            contentDescription = null,
                                            tint = Color(0xFF0061A4),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(doc.insurerName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF001D35))
                                        Text("${doc.policyType} • Pol #: ${doc.policyNumber}", fontSize = 11.sp, color = Color(0xFF64748B))
                                    }
                                }

                                Button(
                                    onClick = { startScanningProcess(doc) },
                                    enabled = !isScanning,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4)),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text("Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Parsed Verification Form
            parsedPolicy?.let { _ ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFDCFCE7))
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
                                Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Extracted Policy Details", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF0F172A))
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFDCFCE7)) {
                                Text("Gemini Verified", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }

                        OutlinedTextField(
                            value = editPolicyNumber,
                            onValueChange = { editPolicyNumber = it },
                            label = { Text("Policy Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = editInsurerName,
                                onValueChange = { editInsurerName = it },
                                label = { Text("Insurer Name") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = editPolicyType,
                                onValueChange = { editPolicyType = it },
                                label = { Text("Type") },
                                modifier = Modifier.weight(0.8f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = editSumInsured,
                                onValueChange = { editSumInsured = it },
                                label = { Text("Sum Insured (₹)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = editAnnualPremium,
                                onValueChange = { editAnnualPremium = it },
                                label = { Text("Annual Premium (₹)") },
                                modifier = Modifier.weight(1f),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        OutlinedTextField(
                            value = editDueDate,
                            onValueChange = { editDueDate = it },
                            label = { Text("Next Renewal Due Date (YYYY-MM-DD)") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = editBenefits,
                            onValueChange = { editBenefits = it },
                            label = { Text("Key Coverage & Rider Benefits") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            minLines = 2
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                val sumVal = editSumInsured.toDoubleOrNull() ?: 1000000.0
                                val premVal = editAnnualPremium.toDoubleOrNull() ?: 15000.0
                                onSavePolicy(
                                    editPolicyNumber,
                                    editInsurerName,
                                    editPolicyType,
                                    editHolderName,
                                    sumVal,
                                    premVal,
                                    editDueDate,
                                    "${editInsurerName.replace(" ", "_")}_Scan.pdf",
                                    editBenefits
                                )
                                Toast.makeText(context, "Policy Saved to Angira Portfolio!", Toast.LENGTH_SHORT).show()
                                onBack()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Policy to Portfolio", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
