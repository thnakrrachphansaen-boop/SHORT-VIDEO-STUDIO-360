package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.BuildConfig
import com.example.util.readAppCheckDebugToken
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import com.example.ui.theme.*
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: StudioViewModel) {
    val cacheSize by viewModel.cacheSizeLabel.collectAsState()
    var cacheCleared by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var debugToken by remember { mutableStateOf(readAppCheckDebugToken(context)) }
    var tokenCopied by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("การตั้งค่าและระบบ AI", fontWeight = FontWeight.Bold) },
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
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = StudioCard)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("สถานะการเชื่อมต่อระบบ AI", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Firebase AI Logic (Gemini)", color = StudioTextGray)
                        Badge(containerColor = Color(0xFF64748B), contentColor = Color.White) { Text("รอตรวจสอบ") }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("การตรวจสอบความปลอดภัย (App Check)", color = StudioTextGray)
                        Badge(containerColor = Color(0xFF64748B), contentColor = Color.White) { Text("ตามการตั้งค่าแอป") }
                    }
                    Text("สถานะจะแสดงยืนยันหลังทดสอบการเชื่อมต่อจริง ไม่แสดงว่าเชื่อมต่อแล้วล่วงหน้า", fontSize = 11.sp, color = StudioTextGray)
                }
            }

            if (BuildConfig.DEBUG) {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = StudioCard)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("เครื่องมือทดสอบ Firebase App Check", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                        Text(
                            "ใช้สำหรับลงทะเบียนอุปกรณ์ทดสอบกับ Firebase เท่านั้น หลังจากลองสร้างสตอรี่บอร์ดอย่างน้อยหนึ่งครั้ง ให้กดรีเฟรชเพื่ออ่าน Debug Token",
                            fontSize = 12.sp,
                            color = StudioTextGray
                        )
                        Text(
                            debugToken ?: "ยังไม่พบ Debug Token — กลับไปลองสร้างสตอรี่บอร์ดหนึ่งครั้ง แล้วกลับมากดรีเฟรช",
                            color = StudioTextWhite,
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    debugToken = readAppCheckDebugToken(context)
                                    tokenCopied = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = StudioDarkSurface),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("รีเฟรช Token", color = StudioTextWhite) }
                            Button(
                                onClick = {
                                    debugToken?.let { value ->
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Firebase App Check Debug Token", value))
                                        tokenCopied = true
                                    }
                                },
                                enabled = !debugToken.isNullOrBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("คัดลอก Token", color = Color.White) }
                        }
                        if (tokenCopied) {
                            Text("คัดลอกแล้ว — อย่าส่ง Token ลง GitHub หรือโพสต์สาธารณะ", color = Color(0xFF10B981), fontSize = 12.sp)
                        }
                    }
                }
            }

            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = StudioCard)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("พื้นที่จัดเก็บและแคช", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = StudioTextWhite)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("ขนาดไฟล์แคชแอป", color = StudioTextGray)
                        Text(cacheSize, color = StudioTextWhite, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.clearMediaCache(); cacheCleared = true },
                        colors = ButtonDefaults.buttonColors(containerColor = StudioDarkSurface),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("ล้างแคชไฟล์", color = StudioErrorRed) }
                    if (cacheCleared) Text("ล้างแคชเรียบร้อยแล้ว", color = Color(0xFF10B981), fontSize = 12.sp)
                }
            }
        }
    }
}
