package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportCenterScreen(viewModel: StudioViewModel) {
    var selectedResolution by remember { mutableStateOf("1080p") }
    var selectedFormat by remember { mutableStateOf("MP4 (H.264)") }

    val resolutions = listOf("720p HD", "1080p Full HD", "4K Ultra HD")
    val formats = listOf("MP4 (H.264)", "MOV ProRes", "GIF Animation")

    val isExporting by viewModel.isExporting.collectAsState()
    val exportProgress by viewModel.exportProgress.collectAsState()
    val aiState by viewModel.aiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ศูนย์ส่งออกและบันทึกวิดีโอ", fontWeight = FontWeight.Bold) },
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
                    Text("ความละเอียดวิดีโอ (Resolution)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    resolutions.forEach { res ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(res, color = StudioTextWhite)
                            RadioButton(
                                selected = selectedResolution == res,
                                onClick = { selectedResolution = res },
                                colors = RadioButtonDefaults.colors(selectedColor = StudioPrimaryPurple)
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
                    Text("รูปแบบไฟล์และโคเดก (Format)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Spacer(modifier = Modifier.height(10.dp))
                    formats.forEach { fmt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(fmt, color = StudioTextWhite)
                            RadioButton(
                                selected = selectedFormat == fmt,
                                onClick = { selectedFormat = fmt },
                                colors = RadioButtonDefaults.colors(selectedColor = StudioPrimaryPurple)
                            )
                        }
                    }
                }
            }

            if (aiState is AiUiState.Error) {\n                Card(\n                    shape = RoundedCornerShape(12.dp),\n                    colors = CardDefaults.cardColors(containerColor = StudioCard)\n                ) {\n                    Text(\n                        (aiState as AiUiState.Error).message,\n                        modifier = Modifier.padding(14.dp),\n                        color = StudioTextWhite,\n                        fontSize = 13.sp\n                    )\n                }\n            }\n\n            if (isExporting) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { exportProgress / 100f },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = StudioPrimaryPurple
                    )
                    Text("กำลังเรนเดอร์และส่งออกวิดีโอ... $exportProgress%", fontWeight = FontWeight.Bold, color = StudioTextWhite)
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.startExport(selectedResolution, selectedFormat) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("start_export_button"),
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple),
                shape = RoundedCornerShape(14.dp),
                enabled = !isExporting
            ) {
                Icon(Icons.Default.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("เริ่มส่งออกและบันทึกวิดีโอ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
