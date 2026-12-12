package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AdTemplate
import com.example.model.Project
import com.example.model.Scene
import com.example.model.TrackItem
import com.example.model.TrackType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

private const val TAG = "StudioViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String, val jsonResult: JSONObject? = null) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class AppScreen {
    DASHBOARD,
    NEW_PROJECT,
    AI_TEXT_TO_VIDEO,
    AI_IMAGE_TO_VIDEO,
    VIDEO_EDITOR,
    AI_VOICE_STUDIO,
    AUTO_CAPTION,
    MUSIC_STUDIO,
    AD_TEMPLATES,
    MY_PROJECTS,
    EXPORT_CENTER,
    SETTINGS
}

class StudioViewModel : ViewModel() {

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _projects = MutableStateFlow<List<Project>>(
        listOf(
            Project(
                title = "Cyberpunk City Trailer",
                description = "High-octane neon futuristic city showcase",
                aspectRatio = "9:16",
                status = "Completed",
                durationSeconds = 12,
                thumbnailUri = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23"
            ),
            Project(
                title = "Organic Coffee Promo",
                description = "Warm artisan coffee brewing morning commercial",
                aspectRatio = "16:9",
                status = "Draft",
                durationSeconds = 20,
                thumbnailUri = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085"
            )
        )
    )
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _currentProject = MutableStateFlow<Project?>(null)
    val currentProject: StateFlow<Project?> = _currentProject.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _exportProgress = MutableStateFlow(0)
    val exportProgress: StateFlow<Int> = _exportProgress.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    // Ad Templates list
    val adTemplates = listOf(
        AdTemplate("1", "Product Launch 360", "Product", "Dynamic showcase for new gadgets & e-commerce items", "Amazing new wireless earbuds with active noise cancellation and sleek metal finish", 4),
        AdTemplate("2", "Café & Bakery Promo", "Restaurant", "Warm cozy morning aesthetic for coffee shops and eateries", "Fresh artisan croissants and single-origin pour-over coffee in a sunlit café", 3),
        AdTemplate("3", "Fitness & Workout Reel", "Business", "High-energy fitness challenge and motivational gym promo", "Intense morning cardio workout with professional trainer in modern gym", 5),
        AdTemplate("4", "Fashion Lookbook", "Social Media", "Trendy stylish model showcase with smooth modern transitions", "Spring streetwear collection fashion shoot in urban downtown alley", 4),
        AdTemplate("5", "App & SaaS Explainer", "Technology", "Clean futuristic software feature demonstration", "Sleek mobile app interface with intuitive gesture animations", 4)
    )

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun selectProject(project: Project?) {
        _currentProject.value = project
    }

    fun createNewProject(title: String, description: String, aspectRatio: String) {
        val newProj = Project(
            title = title,
            description = description,
            aspectRatio = aspectRatio,
            scenes = listOf(
                Scene(sceneNumber = 1, prompt = description.ifEmpty { "Opening hook scene" }, duration = 4.0f)
            ),
            tracks = listOf(
                TrackItem(trackType = TrackType.VIDEO, name = "Main Video Clip", duration = 4.0f),
                TrackItem(trackType = TrackType.MUSIC, name = "Background Beat", duration = 4.0f)
            )
        )
        _projects.value = listOf(newProj) + _projects.value
        _currentProject.value = newProj
        navigateTo(AppScreen.VIDEO_EDITOR)
    }

    // AI Storyboard Generation via Firebase AI Logic (Structured JSON responseSchema)
    private val storyboardSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Video project title"),
            "scenes" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "sceneNumber" to Schema.integer(description = "Scene sequence number"),
                        "prompt" to Schema.string(description = "Visual description prompt for video generation"),
                        "duration" to Schema.double(description = "Scene duration in seconds"),
                        "voiceText" to Schema.string(description = "Voiceover narration script for this scene")
                    )
                ),
                description = "List of storyboard scenes"
            )
        )
    )

    private val storyboardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storyboardSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    fun generateAiStoryboard(topic: String, style: String, numScenes: Int = 4) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val prompt = "Create a professional video storyboard for topic: '$topic' in '$style' style with exactly $numScenes scenes."
                val response = storyboardModel.generateContent(prompt)
                val jsonText = response.text.orEmpty()
                if (jsonText.isNotBlank()) {
                    val jsonObj = JSONObject(jsonText)
                    val scenesArray = jsonObj.optJSONArray("scenes")
                    val scenesList = mutableListOf<Scene>()
                    if (scenesArray != null) {
                        for (i in 0 until scenesArray.length()) {
                            val obj = scenesArray.getJSONObject(i)
                            scenesList.add(
                                Scene(
                                    sceneNumber = obj.optInt(
                                        "sceneNumber",
                                        i + 1
                                    ),
                                    prompt = obj.optString("prompt", "Scene ${i + 1}"),
                                    duration = obj.optDouble("duration", 4.0).toFloat(),
                                    voiceText = obj.optString("voiceText", ""),
                                    style = style
                                )
                            )
                        }
                    }

                    val proj = Project(
                        title = jsonObj.optString("title", topic),
                        description = topic,
                        scenes = scenesList,
                        tracks = scenesList.mapIndexed { idx, s ->
                            TrackItem(trackType = TrackType.VIDEO, name = "Scene ${idx + 1} Clip", startTime = idx * 4f, duration = s.duration)
                        }
                    )
                    _projects.value = listOf(proj) + _projects.value
                    _currentProject.value = proj
                    _aiState.value = AiUiState.Success("Successfully generated AI Storyboard with ${scenesList.size} scenes!", jsonObj)
                } else {
                    _aiState.value = AiUiState.Error("AI returned empty response.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "AI Storyboard generation failed", e)
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Failed to generate storyboard.")
            }
        }
    }

    fun generateVoiceOver(text: String, voiceStyle: String) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val model = Firebase.ai.generativeModel(modelName = "gemini-3.5-flash-lite")
                val response = model.generateContent("Analyze and polish this voiceover script for emotional impact ($voiceStyle style): $text")
                val polished = response.text ?: text
                _aiState.value = AiUiState.Success("Voice script refined: $polished")
            } catch (e: Exception) {
                _aiState.value = AiUiState.Error(e.localizedMessage ?: "Voice generation failed.")
            }
        }
    }

    fun startExport(resolution: String, format: String) {
        viewModelScope.launch {
            _isExporting.value = true
            _exportProgress.value = 0
            for (i in 1..100) {
                kotlinx.coroutines.delay(40)
                _exportProgress.value = i
            }
            _isExporting.value = false
            navigateTo(AppScreen.DASHBOARD)
        }
    }
}
