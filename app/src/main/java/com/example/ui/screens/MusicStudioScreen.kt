package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicStudioScreen(viewModel: StudioViewModel) {
    val musicTracks = listOf(
        Pair("ไซเบอร์พังก์นีออนบีท", "อิเล็กทรอนิกส์ • 130 BPM"),
        Pair("ยามเช้าอบอุ่นอะคูสติก", "โฟล์ค • 95 BPM"),
        Pair("โลไฟบีทสำหรับทำงาน", "ชิล • 80 BPM"),
        Pair("ดนตรีองค์กรธุรกิจสำเร็จ", "สร้างแรงบันดาลใจ • 115 BPM"),
        Pair("ซีเนมาติกเทรลเลอร์สุดอลังการ", "ออเคสตร้า • 140 BPM")
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("สตูดิโอเพลงและเสียงประกอบ", fontWeight = FontWeight.Bold) },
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
            Text("คลังเพลงประกอบและเสียงเอฟเฟกต์ถูกลิขสิทธิ์", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioTextWhite)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(musicTracks) { track ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = StudioCard),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = {}) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "เล่น", tint = Color(0xFF3B82F6))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(track.first, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = StudioTextWhite)
                                    Text(track.second, fontSize = 11.sp, color = StudioTextGray)
                                }
                            }
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.VIDEO_EDITOR) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("เพิ่ม", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
