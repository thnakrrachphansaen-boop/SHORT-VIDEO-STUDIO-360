package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: StudioViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("การตั้งค่าและระบบ AI", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("สถานะการเชื่อมต่อระบบ AI", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Firebase AI Logic (Gemini)", color = StudioTextGray)
                        Badge(containerColor = Color(0xFF10B981), contentColor = Color.White) {
                            Text("เชื่อมต่อแล้ว")
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("การตรวจสอบความปลอดภัย (App Check)", color = StudioTextGray)
                        Badge(containerColor = Color(0xFF10B981), contentColor = Color.White) {
                            Text("ใช้งานอยู่")
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("พื้นที่จัดเก็บและแคช", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ขนาดไฟล์แคชมีเดีย", color = StudioTextGray)
                        Text("142 MB", color = StudioTextWhite, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = StudioDarkSurface),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("ล้างแคชไฟล์", color = StudioErrorRed)
                    }
                }
            }
        }
    }
}
