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
import com.example.model.Project
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyProjectsScreen(viewModel: StudioViewModel) {
    val projects by viewModel.projects.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("โปรเจกต์ของฉันและคลังมีเดีย", fontWeight = FontWeight.Bold) },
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
            Text("โปรเจกต์ที่บันทึกไว้ทั้งหมด (${projects.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioTextWhite)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(projects) { project ->
                    ProjectRowCard(project = project, onOpen = {
                        viewModel.selectProject(project)
                        viewModel.navigateTo(AppScreen.VIDEO_EDITOR)
                    })
                }
            }
        }
    }
}

@Composable
fun ProjectRowCard(project: Project, onOpen: () -> Unit) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(project.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Badge(
                        containerColor = if (project.status == "Completed") Color(0xFF10B981) else Color(0xFFF59E0B),
                        contentColor = Color.White
                    ) {
                        Text(if (project.status == "Completed") "เสร็จสิ้น" else "ฉบับร่าง", fontSize = 9.sp)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${project.aspectRatio} • ${project.durationSeconds}s • ${project.scenes.size} ฉาก",
                    fontSize = 12.sp,
                    color = StudioTextGray
                )
            }
            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("เปิด", fontWeight = FontWeight.Bold)
            }
        }
    }
}
