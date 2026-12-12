package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.TrackItem
import com.example.model.TrackType
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(viewModel: StudioViewModel) {
    val currentProject by viewModel.currentProject.collectAsState()
    var isPlaying by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentProject?.title ?: "โปรแกรมตัดต่อวิดีโอ", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "ย้อนกลับ", tint = StudioTextWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.EXPORT_CENTER) }) {
                        Icon(Icons.Default.Download, contentDescription = "ส่งออก", tint = StudioPrimaryPurple)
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
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                        contentDescription = "เล่น/พัก",
                        tint = StudioPrimaryPurple,
                        modifier = Modifier
                            .size(64.dp)
                            .clickable { isPlaying = !isPlaying }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        if (isPlaying) "กำลังเล่นตัวอย่าง..." else "หยุดชั่วคราว (00:00 / ${currentProject?.durationSeconds ?: 15}s)",
                        fontSize = 12.sp,
                        color = StudioTextGray
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioDarkSurface)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = {}) { Icon(Icons.Default.ContentCut, contentDescription = "ตัดแบ่ง", tint = StudioTextWhite) }
                    IconButton(onClick = {}) { Icon(Icons.Default.Speed, contentDescription = "ความเร็ว", tint = StudioTextWhite) }
                    IconButton(onClick = {}) { Icon(Icons.Default.VolumeUp, contentDescription = "ระดับเสียง", tint = StudioTextWhite) }
                    IconButton(onClick = {}) { Icon(Icons.Default.Palette, contentDescription = "ฟิลเตอร์", tint = StudioTextWhite) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.AI_VOICE_STUDIO) }) { Icon(Icons.Default.Mic, contentDescription = "เสียงพากย์", tint = StudioSecondaryCyan) }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MUSIC_STUDIO) }) { Icon(Icons.Default.MusicNote, contentDescription = "เพลงประกอบ", tint = StudioSecondaryCyan) }
                }
            }

            Divider(color = StudioCard)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioBlack)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ไทม์ไลน์หลายแทร็ก", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    TextButton(onClick = { viewModel.navigateTo(AppScreen.AI_TEXT_TO_VIDEO) }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("เพิ่มฉาก", color = StudioPrimaryPurple)
                    }
                }

                val tracks = currentProject?.tracks ?: listOf(
                    TrackItem(trackType = TrackType.VIDEO, name = "แทร็กวิดีโอหลัก", duration = 5f),
                    TrackItem(trackType = TrackType.MUSIC, name = "แทร็กเสียงประกอบ", duration = 5f)
                )

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(tracks) { track ->
                        TimelineTrackRow(track = track)
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineTrackRow(track: TrackItem) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = Modifier.fillMaxWidth().height(60.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioPrimaryPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Movie,
                        contentDescription = null,
                        tint = StudioPrimaryPurple,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(track.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioTextWhite)
                    Text("ความยาว: ${track.duration}s", fontSize = 11.sp, color = StudioTextGray)
                }
            }
            IconButton(onClick = {}) {
                Icon(Icons.Default.MoreVert, contentDescription = "ตัวเลือก", tint = StudioTextGray)
            }
        }
    }
}
