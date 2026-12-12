package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.AppScreen
import com.example.viewmodel.StudioViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // CRITICAL: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: StudioViewModel = viewModel()
                val currentScreen by viewModel.currentScreen.collectAsState()

                when (currentScreen) {
                    AppScreen.DASHBOARD -> DashboardScreen(viewModel)
                    AppScreen.AI_TEXT_TO_VIDEO -> AiTextToVideoScreen(viewModel)
                    AppScreen.AI_IMAGE_TO_VIDEO -> AiImageToVideoScreen(viewModel)
                    AppScreen.VIDEO_EDITOR -> VideoEditorScreen(viewModel)
                    AppScreen.AI_VOICE_STUDIO -> AiVoiceStudioScreen(viewModel)
                    AppScreen.AUTO_CAPTION -> AutoCaptionScreen(viewModel)
                    AppScreen.MUSIC_STUDIO -> MusicStudioScreen(viewModel)
                    AppScreen.AD_TEMPLATES -> AdTemplateStudioScreen(viewModel)
                    AppScreen.MY_PROJECTS -> MyProjectsScreen(viewModel)
                    AppScreen.EXPORT_CENTER -> ExportCenterScreen(viewModel)
                    AppScreen.SETTINGS -> SettingsScreen(viewModel)
                    else -> DashboardScreen(viewModel)
                }
            }
        }
    }
}
