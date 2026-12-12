package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicStudioScreen(viewModel: StudioViewModel) {
    var selectedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var selectedAudioName by remember { mutableStateOf("") }
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedAudioUri = uri
            selectedAudioName = uri.lastPathSegment?.substringAfterLast('/') ?: "ไฟล์เสียง"
        }
    }
    val audioUri = selectedAudioUri?.toString()
    val player = remember(audioUri) {
        audioUri?.let { value ->
            runCatching {
                ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(value))
                    prepare()
                }
            }.getOrNull()
        }
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }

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
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("นำเข้าเพลงหรือเสียงที่คุณมีสิทธิ์ใช้งาน", fontWeight = FontWeight.Bold,
                fontSize = 16.sp, color = StudioTextWhite)
            Text("เลือกไฟล์เสียงจากอุปกรณ์เพื่อทดลองเล่น และเพิ่มเป็นแทร็กเสียงในโปรเจกต์",
                fontSize = 13.sp, color = StudioTextGray)
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = StudioCard),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AudioFile, contentDescription = null, tint = StudioSecondaryCyan)
                        Spacer(Modifier.width(10.dp))
                        Text(if (selectedAudioName.isBlank()) "ยังไม่ได้เลือกไฟล์เสียง" else selectedAudioName,
                            color = StudioTextWhite, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                    }
                    OutlinedButton(
                        onClick = { picker.launch(arrayOf("audio/*")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("เลือกไฟล์เสียงจากมือถือ")
                    }
                    if (player != null) {
                        AndroidView(
                            factory = { PlayerView(it).apply { this.player = player; useController = true } },
                            update = { it.player = player },
                            modifier = Modifier.fillMaxWidth().height(64.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { player.play() }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Text("เล่น")
                            }
                            OutlinedButton(onClick = { player.pause() }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Pause, contentDescription = null)
                                Text("หยุด")
                            }
                        }
                        Button(
                            onClick = {
                                selectedAudioUri?.let { viewModel.addAudioFile(it) }
                                viewModel.navigateTo(AppScreen.VIDEO_EDITOR)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("เพิ่มเสียงลงในไทม์ไลน์")
                        }
                    }
                }
            }
            Text("หมายเหตุ: รายการเพลงตัวอย่างเดิมเป็นเพียงชื่อเพลง ไม่มีไฟล์เสียงจริง จันจึงเปลี่ยนเป็นการเลือกไฟล์เสียงจริงจากเครื่อง เพื่อไม่แสดงปุ่มเล่นที่ใช้งานไม่ได้",
                color = StudioTextGray, fontSize = 11.sp)
        }
    }
}
