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
import com.example.model.AdTemplate
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdTemplateStudioScreen(viewModel: StudioViewModel) {
    val templates = viewModel.adTemplates

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("เทมเพลตโฆษณาและโปรโมชัน", fontWeight = FontWeight.Bold) },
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
            Text("เทมเพลตวิดีโอโฆษณาธุรกิจและรีวิวสินค้า", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioTextWhite)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(templates) { template ->
                    AdTemplateCard(template = template) {
                        viewModel.createNewProject(template.title, template.samplePrompt, "9:16")
                    }
                }
            }
        }
    }
}

@Composable
fun AdTemplateCard(template: AdTemplate, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = StudioCard),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Badge(containerColor = StudioPrimaryPurple, contentColor = Color.White) {
                    Text(template.category)
                }
                Text("${template.defaultScenesCount} ฉาก", fontSize = 12.sp, color = StudioTextGray)
            }
            Text(template.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = StudioTextWhite)
            Text(template.description, fontSize = 13.sp, color = StudioTextGray)
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = StudioPrimaryPurple),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("ใช้เทมเพลตนี้", fontWeight = FontWeight.Bold)
            }
        }
    }
}
