package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.GeminiModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiChatbotScreen(
    chatMessages: List<ChatMessage>,
    isAiLoading: Boolean,
    selectedModel: GeminiModel,
    enableSearchGrounding: Boolean,
    enableHighThinking: Boolean,
    systemRole: String,
    onModelSelected: (GeminiModel) -> Unit,
    onSearchGroundingToggled: (Boolean) -> Unit,
    onHighThinkingToggled: (Boolean) -> Unit,
    onSystemRoleChanged: (String) -> Unit,
    onSendMessage: (String) -> Unit,
    onOpenVeoAnimator: () -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showConfigPanel by remember { mutableStateOf(false) }
    var expandedThinkingMsgId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Auto-scroll to bottom when new message arrives
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    val roles = listOf(
        "Senior Insurance Actuary & Auditor" to "You are Angira AI - Senior Insurance Actuary. Provide objective policy analysis, rider optimization, and coverage gap auditing.",
        "Claim Dispute & Legal Strategist" to "You are Angira AI - Claim Dispute Specialist. Provide step-by-step strategies to appeal rejected claims with IRDAI rules.",
        "Tax Savings & Health Specialist" to "You are Angira AI - Tax Advisor. Help maximize Section 80D/80C tax deductions and preventive health checkup allowances."
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
    ) {
        // Top Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFD1E4FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF0061A4),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Gemini AI Policy Consultant",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = Color(0xFF001D35)
                            )
                            Text(
                                "${selectedModel.displayName} • ${if (enableSearchGrounding) "Google Search Grounded" else if (enableHighThinking) "High Thinking Active" else "Fast Mode"}",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Row {
                        IconButton(
                            onClick = onOpenVeoAnimator,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Veo Video Animator",
                                tint = Color(0xFFD97706)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(onClick = { showConfigPanel = !showConfigPanel }) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "AI Settings",
                                tint = Color(0xFF0061A4)
                            )
                        }
                    }
                }

                // Expandable AI Settings Panel
                AnimatedVisibility(visible = showConfigPanel) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF4F9)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "SELECT GEMINI MODEL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GeminiModel.entries.filter { it != GeminiModel.VEO_31_FAST }.forEach { model ->
                                    val isSelected = selectedModel == model
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { onModelSelected(model) },
                                        label = { Text(model.displayName, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF0061A4),
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFFCBD5E1))
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "INTELLIGENCE TOGGLES",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            // Google Search Grounding Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ManageSearch, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("Google Search Grounding", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001D35))
                                        Text("Live IRDAI & insurance market web search", fontSize = 10.sp, color = Color(0xFF64748B))
                                    }
                                }
                                Switch(
                                    checked = enableSearchGrounding,
                                    onCheckedChange = {
                                        onSearchGroundingToggled(it)
                                        if (it) onModelSelected(GeminiModel.FLASH_35)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // High Thinking Mode Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("High Thinking Mode", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001D35))
                                        Text("Deep step-by-step reasoning via Gemini 3.1 Pro", fontSize = 10.sp, color = Color(0xFF64748B))
                                    }
                                }
                                Switch(
                                    checked = enableHighThinking,
                                    onCheckedChange = {
                                        onHighThinkingToggled(it)
                                        if (it) onModelSelected(GeminiModel.PRO_31_PREVIEW)
                                    }
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFFCBD5E1))
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "CONSULTANT ROLE SYSTEM INSTRUCTION",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF64748B),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            roles.forEach { (roleTitle, rolePrompt) ->
                                val isSelected = systemRole == rolePrompt
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onSystemRoleChanged(rolePrompt) }
                                        .padding(vertical = 4.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { onSystemRoleChanged(rolePrompt) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(roleTitle, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF001D35))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Chat History Thread
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            if (chatMessages.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.SmartToy,
                                contentDescription = null,
                                tint = Color(0xFF0061A4),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Welcome to Angira Gemini Advisor",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF001D35)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Ask anything about health, life, motor insurance, tax exemptions, or claim rejections.",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))

                            // Suggested Query Chips
                            val prompts = listOf(
                                "Audit my health policy for room rent capping & co-pay",
                                "How to claim cashless hospital bill if pre-auth is delayed?",
                                "Explain tax savings under Section 80D for senior parents"
                            )
                            prompts.forEach { p ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clickable { onSendMessage(p) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF7F9FC),
                                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.HelpOutline, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(p, fontSize = 11.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(chatMessages) { msg ->
                val isUser = msg.sender == "USER"
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        color = if (isUser) Color(0xFF0061A4) else Color.White,
                        border = if (isUser) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shadowElevation = if (isUser) 0.dp else 1.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!isUser && msg.modelUsed != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(msg.modelUsed, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0061A4))
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                            }

                            // Thinking Process Dropdown if present
                            if (!msg.thinkingProcess.isNullOrBlank()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp)
                                        .clickable {
                                            expandedThinkingMsgId = if (expandedThinkingMsgId == msg.id) null else msg.id
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFEF3C7)
                                ) {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Psychology, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Thinking Process (High)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                            }
                                            Icon(
                                                if (expandedThinkingMsgId == msg.id) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (expandedThinkingMsgId == msg.id) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(msg.thinkingProcess, fontSize = 11.sp, color = Color(0xFF78350F), lineHeight = 16.sp)
                                        }
                                    }
                                }
                            }

                            // Main Message Text
                            Text(
                                msg.text,
                                fontSize = 13.sp,
                                color = if (isUser) Color.White else Color(0xFF0F172A),
                                lineHeight = 19.sp
                            )

                            // Grounded Search Sources Chips
                            if (msg.groundedSources.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("🌐 GOOGLE SEARCH SOURCES:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                                Spacer(modifier = Modifier.height(4.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    msg.groundedSources.forEach { source ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFEFF4F9),
                                            border = BorderStroke(1.dp, Color(0xFFD1E4FF))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.Link, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(source.title, fontSize = 10.sp, color = Color(0xFF0061A4), fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isAiLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFF0061A4))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            if (enableHighThinking) "Gemini is performing deep thinking reasoning..."
                            else if (enableSearchGrounding) "Gemini is searching live Google data & regulations..."
                            else "Gemini is writing response...",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Bottom Input Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenVeoAnimator) {
                    Icon(Icons.Default.Movie, contentDescription = "Veo Video", tint = Color(0xFFD97706))
                }

                OutlinedTextField(
                    value = messageInput,
                    onValueChange = { messageInput = it },
                    placeholder = { Text("Ask Gemini AI advisor...", fontSize = 13.sp) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0061A4),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

                FloatingActionButton(
                    onClick = {
                        if (messageInput.isNotBlank()) {
                            val text = messageInput
                            messageInput = ""
                            onSendMessage(text)
                        }
                    },
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White,
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}
