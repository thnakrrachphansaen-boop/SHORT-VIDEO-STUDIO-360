package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiImageToVideoScreen(viewModel: StudioViewModel) {
    var motionPrompt by remember { mutableStateOf("") }
    var selectedMotion by remember { mutableStateOf("เคลื่อนไหวแบบภาพยนตร์") }
    val motions = listOf("ซูมเข้า", "ซูมออก", "เลื่อนกล้องไปซ้าย", "เลื่อนกล้องไปขวา", "เคลื่อนไหวแบบภาพยนตร์", "ทำให้ฉากหลังเคลื่อนไหว")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("แปลงภาพนิ่งเป็นวิดีโอ (AI)", fontWeight = FontWeight.Bold) },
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
                colors = CardDefaults.cardColors(containerColor = StudioCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(StudioSecondaryCyan.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = StudioSecondaryCyan)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("แตะเพื่ออัปโหลดหรือเลือกรูปภาพ", fontWeight = FontWeight.Bold, color = StudioTextWhite)
                        Text("รองรับ PNG, JPG ขนาดไม่เกิน 20MB", fontSize = 12.sp, color = StudioTextGray)
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("รูปแบบการเคลื่อนกล้อง", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        motions.forEach { motion ->
                            FilterChip(
                                selected = selectedMotion == motion,
                                onClick = { selectedMotion = motion },
                                label = { Text(motion) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = StudioSecondaryCyan,
                                    selectedLabelColor = Color.Black,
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
                    Text("อธิบายการเคลื่อนไหวที่ต้องการ", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = motionPrompt,
                        onValueChange = { motionPrompt = it },
                        placeholder = { Text("บอกลักษณะการเคลื่อนไหวที่ต้องการ เช่น ซูมเข้าอย่างช้า ๆ หรือเลื่อนกล้องไปทางซ้าย...", color = StudioTextGray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StudioSecondaryCyan,
                            unfocusedBorderColor = StudioTextGray.copy(alpha = 0.4f),
                            focusedTextColor = StudioTextWhite,
                            unfocusedTextColor = StudioTextWhite
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.navigateTo(AppScreen.VIDEO_EDITOR) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudioSecondaryCyan),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Animation, contentDescription = null, tint = Color.Black)
                Spacer(modifier = Modifier.width(8.dp))
                Text("สร้างวิดีโอจากภาพนิ่ง", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
            }
        }
    }
}
