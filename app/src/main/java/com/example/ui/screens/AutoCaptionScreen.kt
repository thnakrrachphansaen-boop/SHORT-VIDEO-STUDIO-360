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
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoCaptionScreen(viewModel: StudioViewModel) {
    var enableKaraoke by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("สร้างคำบรรยายอัตโนมัติ (Auto Caption)", fontWeight = FontWeight.Bold) },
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
                    Text("ถอดเสียงพูดเป็นข้อความอัตโนมัติ (Speech to Text)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("สร้างซับไตเติลพร้อมระบุเวลา (Timestamp) อย่างแม่นยำ พร้อมฝังลงในวิดีโอทันที", fontSize = 13.sp, color = StudioTextGray)
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ClosedCaption, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("เริ่มถอดเสียงและสร้างซับไตเติล")
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("รูปแบบและเอฟเฟกต์ซับไตเติล", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ไฮไลต์คำแบบคาราโอเกะ", color = StudioTextWhite)
                        Switch(
                            checked = enableKaraoke,
                            onCheckedChange = { enableKaraoke = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFFEC4899))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.navigateTo(AppScreen.VIDEO_EDITOR) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899)),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("นำซับไตเติลใส่ลงในไทม์ไลน์", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
