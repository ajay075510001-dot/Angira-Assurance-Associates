package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.ComparisonPlanEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComparisonScreen(
    plans: List<ComparisonPlanEntity>,
    categoryFilter: String,
    searchQuery: String,
    maxPremiumFilter: Float,
    selectedCompareIds: Set<Int>,
    onCategorySelected: (String) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onMaxPremiumChanged: (Float) -> Unit,
    onToggleCompare: (Int) -> Unit,
    onClearCompare: () -> Unit,
    onBookConsultation: (String, Double) -> Unit
) {
    val context = LocalContext.current
    var showCompareMatrixModal by remember { mutableStateOf(false) }

    val categories = listOf("All", "Health", "Life", "Motor", "Travel")

    val filteredPlans = plans.filter { plan ->
        (categoryFilter == "All" || plan.category.equals(categoryFilter, ignoreCase = true)) &&
        (searchQuery.isBlank() || plan.providerName.contains(searchQuery, true) || plan.planName.contains(searchQuery, true)) &&
        (plan.startingPremium <= maxPremiumFilter)
    }

    val selectedPlansList = plans.filter { selectedCompareIds.contains(it.id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("All-Company Aggregator Engine", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Compare features, riders & claim settlement ratios", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("Search insurer or plan name...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // Category Filter Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { onCategorySelected(cat) },
                        label = { Text(cat, fontSize = 12.sp) },
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            // Max Premium Slider
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Max Premium Limit: ₹${maxPremiumFilter.toInt()}/yr", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Slider(
                    value = maxPremiumFilter,
                    onValueChange = onMaxPremiumChanged,
                    valueRange = 1000f..50000f,
                    steps = 10,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                )
            }

            // Comparison Selection Floating Bar
            if (selectedCompareIds.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${selectedCompareIds.size}/3 Selected for Comparison",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        Row {
                            TextButton(onClick = onClearCompare) {
                                Text("Clear", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            }
                            Button(
                                onClick = { showCompareMatrixModal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text("Compare Side-By-Side", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Plans List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredPlans, key = { it.id }) { plan ->
                    ComparisonPlanCard(
                        plan = plan,
                        isSelectedForCompare = selectedCompareIds.contains(plan.id),
                        onToggleCompare = { onToggleCompare(plan.id) },
                        onGetConsultation = {
                            onBookConsultation("Consultation & Service Fee for ${plan.providerName} ${plan.planName}", 1500.0)
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }

    // Side-by-Side Comparison Matrix Modal
    if (showCompareMatrixModal && selectedPlansList.isNotEmpty()) {
        CompareMatrixModal(
            plans = selectedPlansList,
            onDismiss = { showCompareMatrixModal = false },
            onBookConsultation = { pName, fee ->
                showCompareMatrixModal = false
                onBookConsultation(pName, fee)
            }
        )
    }
}

@Composable
private fun ComparisonPlanCard(
    plan: ComparisonPlanEntity,
    isSelectedForCompare: Boolean,
    onToggleCompare: () -> Unit,
    onGetConsultation: () -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(plan.providerName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                        if (plan.isPopular) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    "★ Popular",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = Color(0xFFD97706),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Text(plan.planName, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                // Claim Settlement Ratio Pill
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFDCFCE7)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("CSR ${plan.claimSettlementRatio}%", fontWeight = FontWeight.ExtraBold, fontSize = 11.sp, color = Color(0xFF15803D))
                        Text("Settlement", fontSize = 9.sp, color = Color(0xFF166534))
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Starting Premium", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "${currencyFormat.format(plan.startingPremium)}/yr",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Available Coverage", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(plan.sumInsuredOptionsCsv.take(18) + "...", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Text(
                "• Benefits: ${plan.keyBenefitsCsv}",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Add to Compare Checkbox Button
                Row(
                    modifier = Modifier.clickable { onToggleCompare() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSelectedForCompare,
                        onCheckedChange = { onToggleCompare() }
                    )
                    Text("Compare", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onGetConsultation,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Get Advisory & Buy", fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun CompareMatrixModal(
    plans: List<ComparisonPlanEntity>,
    onDismiss: () -> Unit,
    onBookConsultation: (String, Double) -> Unit
) {
    val currencyFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Side-By-Side Plan Comparison", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Plan Headers Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        plans.forEach { plan ->
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(plan.providerName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(plan.planName, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${currencyFormat.format(plan.startingPremium)}/yr", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFD97706))
                                }
                            }
                        }
                    }

                    MatrixRowSection("Claim Settlement Ratio (CSR)") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            plans.forEach { plan ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFDCFCE7))
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${plan.claimSettlementRatio}%", fontWeight = FontWeight.Bold, color = Color(0xFF15803D), fontSize = 13.sp)
                                }
                            }
                        }
                    }

                    MatrixRowSection("Key Benefits") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            plans.forEach { plan ->
                                Text(
                                    text = plan.keyBenefitsCsv,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    MatrixRowSection("Exclusions & Waiting Period") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            plans.forEach { plan ->
                                Text(
                                    text = plan.exclusionsCsv,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 11.sp,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }

                    MatrixRowSection("Available Riders") {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            plans.forEach { plan ->
                                Text(
                                    text = plan.ridersCsv,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        val first = plans.first()
                        onBookConsultation("Consultation & Buying Assistance for ${first.providerName} ${first.planName}", 1500.0)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Select & Book Angira Advisory")
                }
            }
        }
    }
}

@Composable
private fun MatrixRowSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
        content()
        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
    }
}
