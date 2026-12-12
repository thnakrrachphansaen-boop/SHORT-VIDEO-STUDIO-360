package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.TrackItem
import com.example.model.TrackType
import com.example.ui.theme.*
import com.example.viewmodel.AiUiState
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(viewModel: StudioViewModel) {
    val currentProject by viewModel.currentProject.collectAsState()
    val aiState by viewModel.aiState.collectAsState()
    var isPlaying by remember { mutableStateOf(false) }
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> viewModel.addMediaFiles(uris) }

    val imagePreview = currentProject?.tracks?.firstOrNull {
        it.trackType == TrackType.IMAGE && it.uri.isNotBlank()
    }?.uri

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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(240.dp).background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (imagePreview != null) {
                    AsyncImage(
                        model = imagePreview,
                        contentDescription = "ภาพตัวอย่างโปรเจกต์",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "เล่น/พัก",
                            tint = StudioPrimaryPurple,
                            modifier = Modifier.size(64.dp).clickable { isPlaying = !isPlaying }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            if (isPlaying) "กำลังเล่นตัวอย่าง..." else "นำเข้าไฟล์เพื่อเริ่มตัดต่อ",
                            fontSize = 12.sp, color = StudioTextGray
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().background(StudioDarkSurface).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { mediaPicker.launch(arrayOf("image/*", "video/*")) }) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "นำเข้ารูปภาพและวิดีโอ", tint = StudioSecondaryCyan)
                    }
                    TextButton(onClick = { mediaPicker.launch(arrayOf("image/*", "video/*")) }) {
                        Text("นำเข้าสื่อ", color = StudioSecondaryCyan)
                    }
                }
                Row {
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.AI_VOICE_STUDIO) }) {
                        Icon(Icons.Default.Mic, contentDescription = "เสียงพากย์", tint = StudioSecondaryCyan)
                    }
                    IconButton(onClick = { viewModel.navigateTo(AppScreen.MUSIC_STUDIO) }) {
                        Icon(Icons.Default.MusicNote, contentDescription = "เพลงประกอบ", tint = StudioSecondaryCyan)
                    }
                }
            }

            if (aiState is AiUiState.Error || aiState is AiUiState.Success) {
                val message = when (val state = aiState) {
                    is AiUiState.Error -> state.message
                    is AiUiState.Success -> state.text
                    else -> ""
                }
                Text(
                    message,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (aiState is AiUiState.Error) Color(0xFFFF8A80) else Color(0xFF6EE7B7),
                    fontSize = 12.sp
                )
            }

            Divider(color = StudioCard)

            Column(
                modifier = Modifier.fillMaxSize().background(StudioBlack).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ไทม์ไลน์หลายแทร็ก", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    TextButton(onClick = { mediaPicker.launch(arrayOf("image/*", "video/*")) }) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("เพิ่มสื่อ", color = StudioPrimaryPurple)
                    }
                }

                val tracks = currentProject?.tracks.orEmpty()
                if (tracks.isEmpty()) {
                    Text("ยังไม่มีไฟล์ในไทม์ไลน์ แตะ “นำเข้าสื่อ” เพื่อเลือกรูปภาพหรือวิดีโอจากมือถือ", color = StudioTextGray, fontSize = 13.sp)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                        items(tracks, key = { it.id }) { track ->
                            TimelineTrackRow(track = track, onDelete = { viewModel.removeTrack(track.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineTrackRow(track: TrackItem, onDelete: () -> Unit = {}) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                        .background(StudioPrimaryPurple.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        when (track.trackType) {
                            TrackType.VIDEO -> Icons.Default.Videocam
                            TrackType.IMAGE -> Icons.Default.Image
                            TrackType.MUSIC, TrackType.SFX -> Icons.Default.MusicNote
                            TrackType.VOICE -> Icons.Default.Mic
                            TrackType.TEXT -> Icons.Default.TextFields
                        },
                        contentDescription = null, tint = StudioPrimaryPurple, modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = StudioTextWhite, maxLines = 1)
                    Text("${track.trackType.name} • ${track.duration}s", fontSize = 11.sp, color = StudioTextGray)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "ลบออกจากไทม์ไลน์", tint = StudioTextGray)
            }
        }
    }
}
