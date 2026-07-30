package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentTransactionEntity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    transactions: List<PaymentTransactionEntity>,
    onProcessPayment: (String, Double, String) -> Unit,
    onViewReceipt: (PaymentTransactionEntity) -> Unit
) {
    val context = LocalContext.current
    var selectedService by remember { mutableStateOf("Annual Policy Audit & Tax Optimization") }
    var serviceFee by remember { mutableStateOf(1500.0) }
    var selectedPaymentMode by remember { mutableStateOf("UPI - Google Pay") }
    var showCheckoutModal by remember { mutableStateOf(false) }

    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    val servicesList = listOf(
        Pair("Annual Policy Audit & Tax Optimization", 1500.0),
        Pair("Dedicated Cashless Claim Assistance Desk", 2500.0),
        Pair("Insurance Endorsement & Nominee Update", 800.0),
        Pair("Comprehensive Family Shield Advisory", 3000.0)
    )

    val paymentModes = listOf("UPI - Google Pay", "UPI - PhonePe", "Credit / Debit Card", "Net Banking", "Paytm Wallet")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Angira Service Charges & Advisory Checkout", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("100% Tax Deductible Advisory • Instant GST Invoice", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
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

            // Book Advisory Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Select Angira Advisory / Service Pack", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)

                        servicesList.forEach { item ->
                            val isSelected = selectedService == item.first
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        selectedService = item.first
                                        serviceFee = item.second
                                    }
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        item.first,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text("+ 18% GST Applicable", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    currencyFormat.format(item.second),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        // Amount Breakdown Calculation
                        val gst = serviceFee * 0.18
                        val total = serviceFee + gst

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Service Fee", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormat.format(serviceFee), fontSize = 12.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("GST (18% - CGST 9% + SGST 9%)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormat.format(gst), fontSize = 12.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Payable", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(currencyFormat.format(total), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        }

                        Button(
                            onClick = { showCheckoutModal = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Proceed to Secure Gateway (${currencyFormat.format(total)})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Transaction History Header
            item {
                Text("Service Payment Receipts & Invoices", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }

            items(transactions, key = { it.id }) { txn ->
                TransactionCard(
                    transaction = txn,
                    onViewInvoice = { onViewReceipt(txn) }
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    // Payment Gateway Checkout Modal
    if (showCheckoutModal) {
        val gst = serviceFee * 0.18
        val total = serviceFee + gst

        AlertDialog(
            onDismissRequest = { showCheckoutModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Secure Gateway Checkout", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Selected Service: $selectedService", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text("Total Amount: ${currencyFormat.format(total)} (Incl. 18% GST)", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)

                    Text("Select Payment Method:", fontWeight = FontWeight.Bold, fontSize = 12.sp)

                    paymentModes.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selectedPaymentMode == mode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { selectedPaymentMode = mode }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedPaymentMode == mode,
                                onClick = { selectedPaymentMode = mode }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(mode, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onProcessPayment(selectedService, serviceFee, selectedPaymentMode)
                        showCheckoutModal = false
                        Toast.makeText(context, "Payment Successful! Tax Invoice Generated.", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Pay ${currencyFormat.format(total)}")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutModal = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TransactionCard(
    transaction: PaymentTransactionEntity,
    onViewInvoice: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(transaction.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.serviceType, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Inv: ${transaction.invoiceNumber} • $dateStr", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Paid via ${transaction.paymentMode}", fontSize = 11.sp, color = Color(0xFF059669))
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(currencyFormat.format(transaction.totalPaid), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                TextButton(
                    onClick = onViewInvoice,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("GST Receipt", fontSize = 11.sp)
                }
            }
        }
    }
}
