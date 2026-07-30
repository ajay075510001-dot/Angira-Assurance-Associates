package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiService
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VeoVideoAnimatorScreen(
    onBack: () -> Unit,
    onAttachToClaim: (String, String) -> Unit
) {
    var prompt by remember {
        mutableStateOf("Create a 3D animated inspection camera pan around this motor claim damage for fast-track claim approval.")
    }
    var selectedAspectRatio by remember { mutableStateOf("16:9") } // "16:9" or "9:16"
    var selectedPhotoType by remember { mutableStateOf("Damaged Vehicle") }

    var isGenerating by remember { mutableStateOf(false) }
    var generatedVideoUrl by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    val photoOptions = listOf(
        "Damaged Vehicle" to "🚗 Motor Claim Damage Photo",
        "Medical Hospital Bill" to "🏥 Health Pre-Auth / Discharge Summary",
        "Insured Property" to "🏠 Home & Fire Damage Inspection",
        "Policy Certificate" to "📄 Official Policy Verification Certificate"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Veo Video AI Animator", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF001D35))
                        Text("veo-3.1-fast-generate-preview", fontSize = 11.sp, color = Color(0xFF64748B))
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
            // Header Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0061A4))
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Movie, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text("Animate Photo to Inspection Video", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                        Text("Powered by Veo 3.1 Fast video generation for motor damage & asset inspection.", fontSize = 11.sp, color = Color(0xFFD1E4FF))
                    }
                }
            }

            // Photo Selector
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("1. SELECT ASSET PHOTO TO ANIMATE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    photoOptions.forEach { (type, label) ->
                        val isSelected = selectedPhotoType == type
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { selectedPhotoType = type },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) Color(0xFFD1E4FF) else Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF0061A4) else Color(0xFFE2E8F0))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, color = Color(0xFF001D35))
                                if (isSelected) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF0061A4), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Aspect Ratio Choice (16:9 vs 9:16)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("2. VEO VIDEO ASPECT RATIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        listOf("16:9" to "Landscape (16:9)", "9:16" to "Portrait (9:16)").forEach { (ratio, label) ->
                            val isSelected = selectedAspectRatio == ratio
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedAspectRatio = ratio },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) Color(0xFF0061A4) else Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFF0061A4) else Color(0xFFE2E8F0))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = if (ratio == "16:9") Icons.Default.Crop169 else Icons.Default.CropPortrait,
                                        contentDescription = null,
                                        tint = if (isSelected) Color.White else Color(0xFF0061A4),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSelected) Color.White else Color(0xFF0F172A))
                                }
                            }
                        }
                    }
                }
            }

            // Animation Prompt Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("3. ANIMATION & CAMERA INSTRUCTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B), letterSpacing = 1.sp)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0061A4),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                }
            }

            // Generate Button
            Button(
                onClick = {
                    isGenerating = true
                    statusMessage = "Calling veo-3.1-fast-generate-preview..."
                    coroutineScope.launch {
                        val result = GeminiService.generateVeoVideo(
                            prompt = prompt,
                            aspectRatio = selectedAspectRatio
                        )
                        isGenerating = false
                        result.onSuccess { url ->
                            generatedVideoUrl = url
                            statusMessage = "Veo 3.1 Video generation complete! ($selectedAspectRatio)"
                        }
                    }
                },
                enabled = !isGenerating && prompt.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4))
            ) {
                if (isGenerating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Generating Veo Video...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.MovieFilter, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Veo Video ($selectedAspectRatio)", fontWeight = FontWeight.Bold)
                }
            }

            statusMessage?.let { msg ->
                Text(msg, fontSize = 12.sp, color = Color(0xFF059669), fontWeight = FontWeight.Bold)
            }

            // Generated Video Card Preview
            generatedVideoUrl?.let { url ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFDCFCE7))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Veo Video Ready ($selectedAspectRatio)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
                            }
                            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFDCFCE7)) {
                                Text("1080p", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Video Frame Preview Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (selectedAspectRatio == "9:16") 260.dp else 160.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0F172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.PlayCircle, contentDescription = "Play Video", tint = Color.White, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Animated Inspection Video Generated", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text("Aspect Ratio: $selectedAspectRatio • model: veo-3.1-fast-generate-preview", color = Color(0xFF94A3B8), fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                onAttachToClaim("POL-HDFC-9921", "Attached Veo 3.1 video inspection ($selectedAspectRatio) for damage verification.")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                        ) {
                            Icon(Icons.Default.AttachFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Attach Veo Video to Claim Ticket", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
