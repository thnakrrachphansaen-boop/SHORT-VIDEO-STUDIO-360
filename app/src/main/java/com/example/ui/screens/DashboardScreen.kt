package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Project
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: StudioViewModel) {
    val projects by viewModel.projects.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            StudioPrimaryPurple,
                                            StudioSecondaryCyan
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Movie,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "SHORT VIDEO STUDIO 360",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StudioTextWhite
                            )
                            Text(
                                "สตูดิโอสร้างวิดีโอ AI ครบวงจร",
                                fontSize = 11.sp,
                                color = StudioTextGray
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        modifier = Modifier.testTag("settings_button")
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "ตั้งค่า",
                            tint = StudioTextWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StudioDarkSurface)
            )
        },
        containerColor = StudioBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = StudioCard),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        StudioPrimaryPurple.copy(alpha = 0.25f),
                                        StudioSecondaryCyan.copy(alpha = 0.25f)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            Badge(
                                containerColor = StudioPrimaryPurple,
                                contentColor = Color.White
                            ) {
                                Text("ขับเคลื่อนด้วย AI 360")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "สร้างวิดีโอซินีมาติกระดับโปรด้วย AI",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = StudioTextWhite
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "สร้างสตอรี่บอร์ดหลายฉาก เสียงพากย์ และซับไตเติลอัตโนมัติด้วยพลังของ Gemini AI",
                                fontSize = 13.sp,
                                color = StudioTextGray
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.navigateTo(AppScreen.AI_TEXT_TO_VIDEO) },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("hero_create_button")
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("เริ่มต้นสร้างด้วย AI", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "เครื่องมือสตูดิโอ",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = StudioTextWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureCard(
                            title = "AI ข้อความสู่วิดีโอ",
                            icon = Icons.Default.SmartToy,
                            color = StudioPrimaryPurple,
                            modifier = Modifier.weight(1f),
                            testTag = "card_text_to_video"
                        ) { viewModel.navigateTo(AppScreen.AI_TEXT_TO_VIDEO) }

                        FeatureCard(
                            title = "ภาพนิ่งสู่วิดีโอ",
                            icon = Icons.Default.Animation,
                            color = StudioSecondaryCyan,
                            modifier = Modifier.weight(1f),
                            testTag = "card_image_to_video"
                        ) { viewModel.navigateTo(AppScreen.AI_IMAGE_TO_VIDEO) }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureCard(
                            title = "ตัดต่อวิดีโอโปร",
                            icon = Icons.Default.VideoLibrary,
                            color = Color(0xFF10B981),
                            modifier = Modifier.weight(1f),
                            testTag = "card_video_editor"
                        ) { viewModel.navigateTo(AppScreen.VIDEO_EDITOR) }

                        FeatureCard(
                            title = "สตูดิโอเสียง AI",
                            icon = Icons.Default.Mic,
                            color = Color(0xFFF59E0B),
                            modifier = Modifier.weight(1f),
                            testTag = "card_voice_studio"
                        ) { viewModel.navigateTo(AppScreen.AI_VOICE_STUDIO) }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureCard(
                            title = "ซับไตเติลออโต้",
                            icon = Icons.Default.ClosedCaption,
                            color = Color(0xFFEC4899),
                            modifier = Modifier.weight(1f),
                            testTag = "card_auto_captions"
                        ) { viewModel.navigateTo(AppScreen.AUTO_CAPTION) }

                        FeatureCard(
                            title = "เพลงและเสียงเอฟเฟกต์",
                            icon = Icons.Default.MusicNote,
                            color = Color(0xFF3B82F6),
                            modifier = Modifier.weight(1f),
                            testTag = "card_music_studio"
                        ) { viewModel.navigateTo(AppScreen.MUSIC_STUDIO) }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FeatureCard(
                            title = "เทมเพลตโฆษณา",
                            icon = Icons.Default.Campaign,
                            color = Color(0xFF8B5CF6),
                            modifier = Modifier.weight(1f),
                            testTag = "card_ad_templates"
                        ) { viewModel.navigateTo(AppScreen.AD_TEMPLATES) }

                        FeatureCard(
                            title = "ศูนย์ส่งออกวิดีโอ",
                            icon = Icons.Default.Download,
                            color = Color(0xFF14B8A6),
                            modifier = Modifier.weight(1f),
                            testTag = "card_export_center"
                        ) { viewModel.navigateTo(AppScreen.EXPORT_CENTER) }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "โปรเจกต์ล่าสุด",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = StudioTextWhite
                    )
                    TextButton(onClick = { viewModel.navigateTo(AppScreen.MY_PROJECTS) }) {
                        Text("ดูทั้งหมด", color = StudioPrimaryPurple)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(projects) { project ->
                        ProjectItemCard(project = project) {
                            viewModel.selectProject(project)
                            viewModel.navigateTo(AppScreen.VIDEO_EDITOR)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun FeatureCard(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = modifier
            .height(95.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = StudioTextWhite
            )
        }
    }
}

@Composable
fun ProjectItemCard(project: Project, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = Modifier
            .width(180.dp)
            .height(130.dp)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Badge(
                    containerColor = if (project.status == "Completed") Color(0xFF10B981) else Color(0xFFF59E0B),
                    contentColor = Color.White
                ) {
                    Text(if (project.status == "Completed") "เสร็จสิ้น" else "ฉบับร่าง", fontSize = 9.sp)
                }
                Text(project.aspectRatio, fontSize = 10.sp, color = StudioTextGray)
            }
            Column {
                Text(
                    project.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = StudioTextWhite,
                    maxLines = 1
                )
                Text(
                    "${project.durationSeconds}s • ${project.scenes.size} ฉาก",
                    fontSize = 11.sp,
                    color = StudioTextGray
                )
            }
        }
    }
}
