package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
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
    val tracks = currentProject?.tracks.orEmpty()
    var selectedTrackId by remember(currentProject?.id) { mutableStateOf(tracks.firstOrNull()?.id.orEmpty()) }
    val selectedTrack = tracks.firstOrNull { it.id == selectedTrackId } ?: tracks.firstOrNull()
    val selectedVideo = selectedTrack?.takeIf { it.trackType == TrackType.VIDEO && it.uri.isNotBlank() }
        ?: tracks.firstOrNull { it.trackType == TrackType.VIDEO && it.uri.isNotBlank() }
    val selectedImage = selectedTrack?.takeIf { it.trackType == TrackType.IMAGE && it.uri.isNotBlank() }
        ?: tracks.firstOrNull { it.trackType == TrackType.IMAGE && it.uri.isNotBlank() }
    val context = LocalContext.current
    val videoUri = selectedVideo?.uri
    val player = remember(videoUri) {
        videoUri?.let { uri ->
            runCatching {
                ExoPlayer.Builder(context).build().apply {
                    setMediaItem(MediaItem.fromUri(Uri.parse(uri)))
                    prepare()
                    playWhenReady = false
                }
            }.getOrNull()
        }
    }
    DisposableEffect(player) {
        onDispose { player?.release() }
    }
    LaunchedEffect(player, selectedVideo?.speed, selectedVideo?.volume) {
        player?.playbackParameters = PlaybackParameters(selectedVideo?.speed ?: 1f)
        player?.volume = selectedVideo?.volume ?: 1f
    }
    var isPlaying by remember(videoUri) { mutableStateOf(false) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris -> viewModel.addMediaFiles(uris) }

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
                when {
                    player != null -> AndroidView(
                        factory = { viewContext ->
                            PlayerView(viewContext).apply {
                                this.player = player
                                useController = true
                            }
                        },
                        update = { it.player = player },
                        modifier = Modifier.fillMaxSize()
                    )
                    selectedImage != null -> AsyncImage(
                        model = selectedImage.uri,
                        contentDescription = "ภาพตัวอย่างโปรเจกต์",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null,
                            tint = StudioPrimaryPurple, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("นำเข้าวิดีโอหรือภาพเพื่อเริ่มตัดต่อ", fontSize = 12.sp, color = StudioTextGray)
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
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = "นำเข้าสื่อ", tint = StudioSecondaryCyan)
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
                Text(message, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    color = if (aiState is AiUiState.Error) Color(0xFFFF8A80) else Color(0xFF6EE7B7), fontSize = 12.sp)
            }

            Divider(color = StudioCard)

            LazyColumn(
                modifier = Modifier.fillMaxSize().background(StudioBlack).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                item {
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
                }
                if (tracks.isEmpty()) {
                    item {
                        Text("ยังไม่มีไฟล์ในไทม์ไลน์ แตะ “นำเข้าสื่อ” เพื่อเลือกไฟล์จากมือถือ",
                            color = StudioTextGray, fontSize = 13.sp)
                    }
                } else {
                    items(tracks, key = { it.id }) { track ->
                        TimelineTrackRow(
                            track = track,
                            selected = track.id == selectedTrack?.id,
                            onSelect = { selectedTrackId = track.id },
                            onMoveUp = { viewModel.moveTrack(track.id, -1) },
                            onMoveDown = { viewModel.moveTrack(track.id, 1) },
                            onDelete = { viewModel.removeTrack(track.id) }
                        )
                    }
                }
                if (selectedTrack != null) {
                    item {
                        TrackSettingsPanel(
                            track = selectedTrack,
                            onDuration = { viewModel.updateTrackSettings(selectedTrack.id, duration = it) },
                            onVolume = { viewModel.updateTrackSettings(selectedTrack.id, volume = it) },
                            onSpeed = { viewModel.updateTrackSettings(selectedTrack.id, speed = it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineTrackRow(
    track: TrackItem,
    selected: Boolean = false,
    onSelect: () -> Unit = {},
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {},
    onDelete: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) StudioPrimaryPurple.copy(alpha = 0.22f) else StudioCard),
        modifier = Modifier.fillMaxWidth().height(70.dp).clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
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
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(track.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StudioTextWhite, maxLines = 1)
                    Text("${when (track.trackType) { TrackType.VIDEO -> "วิดีโอ"; TrackType.IMAGE -> "รูปภาพ"; TrackType.MUSIC -> "เพลง"; TrackType.SFX -> "เสียงเอฟเฟกต์"; TrackType.VOICE -> "เสียงพากย์"; TrackType.TEXT -> "ข้อความ" }} • ${"%.1f".format(track.duration)} วินาที",
                        fontSize = 10.sp, color = StudioTextGray)
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onMoveUp, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "เลื่อนขึ้น", tint = StudioTextGray)
                }
                IconButton(onClick = onMoveDown, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "เลื่อนลง", tint = StudioTextGray)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "ลบแทร็ก", tint = StudioTextGray)
            }
        }
    }
}

@Composable
private fun TrackSettingsPanel(
    track: TrackItem,
    onDuration: (Float) -> Unit,
    onVolume: (Float) -> Unit,
    onSpeed: (Float) -> Unit
) {
    var duration by remember(track.id, track.duration) { mutableFloatStateOf(track.duration.coerceIn(0.5f, 120f)) }
    var volume by remember(track.id, track.volume) { mutableFloatStateOf(track.volume.coerceIn(0f, 1f)) }
    var speed by remember(track.id, track.speed) { mutableFloatStateOf(track.speed.coerceIn(0.25f, 4f)) }
    Card(
        colors = CardDefaults.cardColors(containerColor = StudioDarkSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ปรับแต่งแทร็ก: ${track.name}", color = StudioTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text("ระยะเวลา: ${"%.1f".format(duration)} วินาที", color = StudioTextGray, fontSize = 11.sp)
            Slider(value = duration, onValueChange = { duration = it },
                onValueChangeFinished = { onDuration(duration) }, valueRange = 0.5f..120f)
            Text("ระดับเสียง: ${(volume * 100).toInt()}%", color = StudioTextGray, fontSize = 11.sp)
            Slider(value = volume, onValueChange = { volume = it },
                onValueChangeFinished = { onVolume(volume) }, valueRange = 0f..1f)
            Text("ความเร็ว: ${"%.2f".format(speed)}x", color = StudioTextGray, fontSize = 11.sp)
            Slider(value = speed, onValueChange = { speed = it },
                onValueChangeFinished = { onSpeed(speed) }, valueRange = 0.25f..4f)
            Text("การปรับระดับเสียงและความเร็วมีผลกับวิดีโอตัวอย่างที่เลือก ส่วนการประมวลผลวิดีโอหลายคลิปจะอยู่ในขั้นตอนส่งออก",
                color = StudioTextGray, fontSize = 10.sp)
        }
    }
}
