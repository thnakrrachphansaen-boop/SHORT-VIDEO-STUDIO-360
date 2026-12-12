package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiTextToVideoScreen(viewModel: StudioViewModel) {
    var prompt by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("Cinematic") }
    var aspectRatio by remember { mutableStateOf("9:16") }
    var sceneCount by remember { mutableStateOf(4) }

    val aiState by viewModel.aiState.collectAsState()

    val styles = listOf("Cinematic", "Realistic", "Commercial", "Anime", "3D Animation", "Documentary", "Social Media")
    val aspectRatios = listOf("9:16", "16:9", "1:1")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI สร้างวิดีโอจากข้อความ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "ย้อนกลับ", tint = StudioTextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StudioDarkSurface)
            )
        },
        containerColor = StudioBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("อธิบายไอเดียและเนื้อหาวิดีโอ", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        placeholder = { Text("เช่น บรรยากาศเมืองอนาคตไซเบอร์พังก์ยามค่ำคืน ป้ายโฮโลแกรมเรืองแสง...", color = StudioTextGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .testTag("ai_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioPrimaryPurple,
                            unfocusedBorderColor = StudioTextGray.copy(alpha = 0.4f),
                            focusedTextColor = StudioTextWhite,
                            unfocusedTextColor = StudioTextWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("สไตล์ภาพ (Visual Style)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        styles.forEach { style ->
                            FilterChip(
                                selected = selectedStyle == style,
                                onClick = { selectedStyle = style },
                                label = { Text(style) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioPrimaryPurple,
                                    selectedLabelColor = Color.White,
                                    containerColor = StudioDarkSurface,
                                    labelColor = StudioTextGray
                                )
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("รูปแบบและความยาว", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("อัตราส่วนภาพ", fontSize = 13.sp, color = StudioTextGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        aspectRatios.forEach { ratio ->
                            Button(
                                onClick = { aspectRatio = ratio },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (aspectRatio == ratio) StudioPrimaryPurple else StudioDarkSurface
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(ratio)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("จำนวนฉาก: $sceneCount", fontSize = 13.sp, color = StudioTextGray)
                    Slider(
                        value = sceneCount.toFloat(),
                        onValueChange = { sceneCount = it.toInt() },
                        valueRange = 2f..8f,
                        steps = 6,
                        colors = SliderDefaults.colors(thumbColor = StudioPrimaryPurple, activeTrackColor = StudioPrimaryPurple)
                    )
                }
            }

            when (aiState) {
                is AiUiState.Loading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = StudioPrimaryPurple)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("กำลังสร้างสตอรี่บอร์ดและฉากด้วย AI...", color = StudioTextWhite)
                    }
                }
                is AiUiState.Success -> {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.2f))
                    ) {
                        Text(
                            (aiState as AiUiState.Success).text,
                            color = Color(0xFF10B981),
                            modifier = Modifier.padding(14.dp),
                            fontSize = 13.sp
                        )
                    }
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.VIDEO_EDITOR) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("เปิดในโปรแกรมตัดต่อ", fontWeight = FontWeight.Bold)
                    }
                }
                is AiUiState.Error -> {
                    Text(
                        "เกิดข้อผิดพลาด: ${(aiState as AiUiState.Error).message}",
                        color = StudioErrorRed,
                        fontSize = 13.sp
                    )
                }
                else -> {}
            }

            Button(
                onClick = {
                    if (prompt.isNotBlank()) {
                        viewModel.generateAiStoryboard(prompt, selectedStyle, sceneCount)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_storyboard_button"),
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple),
                shape = RoundedCornerShape(14.dp),
                enabled = prompt.isNotBlank()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("สร้างสตอรี่บอร์ดด้วย AI", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
