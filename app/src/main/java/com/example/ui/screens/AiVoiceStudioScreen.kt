package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiVoiceStudioScreen(viewModel: StudioViewModel) {
    var voiceText by remember { mutableStateOf("") }
    var voiceStyle by remember { mutableStateOf("ผู้บรรยายมืออาชีพ") }
    val styles = listOf("ผู้บรรยายมืออาชีพ", "โฆษณาตื่นเต้นเร้าใจ", "อบอุ่นเป็นกันเอง", "ตัวละครอนิเมะ", "ซีเนมาติกเชิงลึก")

    val aiState by viewModel.aiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("สตูดิโอเสียงพากย์ AI", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("บทพากย์เสียง (Script)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = voiceText,
                        onValueChange = { voiceText = it },
                        placeholder = { Text("ป้อนข้อความที่ต้องการให้ AI สังเคราะห์เสียง...", color = StudioTextGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFF59E0B),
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
                    Text("บุคลิกและโทนเสียง", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        styles.forEach { style ->
                            FilterChip(
                                selected = voiceStyle == style,
                                onClick = { voiceStyle = style },
                                label = { Text(style) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFF59E0B),
                                    selectedLabelColor = Color.Black,
                                    containerColor = StudioDarkSurface,
                                    labelColor = StudioTextGray
                                )
                            )
                        }
                    }
                }
            }

            if (aiState is AiUiState.Success) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF10B981).copy(alpha = 0.2f))
                ) {
                    Text((aiState as AiUiState.Success).text, color = Color(0xFF10B981), modifier = Modifier.padding(14.dp), fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (voiceText.isNotBlank()) {
                        viewModel.generateVoiceOver(voiceText, voiceStyle)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                shape = RoundedCornerShape(14.dp),
                enabled = voiceText.isNotBlank()
            ) {
                Icon(Icons.Default.Mic, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("สร้างเสียงพากย์ด้วย AI", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            }
        }
    }
}
