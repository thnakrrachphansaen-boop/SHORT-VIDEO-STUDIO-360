package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AdTemplate
import com.example.model.Project
import com.example.model.Scene
import com.example.model.TrackItem
import com.example.model.TrackType
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale

private const val TAG = "StudioViewModel"
private const val PREFS_NAME = "short_video_studio"
private const val PROJECTS_KEY = "saved_projects"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String, val jsonResult: JSONObject? = null) : AiUiState
    data class Error(val message: String) : AiUiState
}

enum class AppScreen {
    DASHBOARD, NEW_PROJECT, AI_TEXT_TO_VIDEO, AI_IMAGE_TO_VIDEO, VIDEO_EDITOR,
    AI_VOICE_STUDIO, AUTO_CAPTION, MUSIC_STUDIO, AD_TEMPLATES, MY_PROJECTS,
    EXPORT_CENTER, SETTINGS
}

class StudioViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = application.getSharedPreferences(PREFS_NAME, Application.MODE_PRIVATE)

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _projects = MutableStateFlow(loadProjects())
    val projects: StateFlow<List<Project>> = _projects.asStateFlow()

    private val _currentProject = MutableStateFlow<Project?>(null)
    val currentProject: StateFlow<Project?> = _currentProject.asStateFlow()

    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiState: StateFlow<AiUiState> = _aiState.asStateFlow()

    private val _exportProgress = MutableStateFlow(0)
    val exportProgress: StateFlow<Int> = _exportProgress.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _cacheSizeLabel = MutableStateFlow(formatBytes(directorySize(getApplication<Application>().cacheDir)))
    val cacheSizeLabel: StateFlow<String> = _cacheSizeLabel.asStateFlow()

    val adTemplates = listOf(
        AdTemplate("1", "Product Launch 360", "Product", "Dynamic showcase for new gadgets & e-commerce items", "Amazing new wireless earbuds with active noise cancellation and sleek metal finish", 4),
        AdTemplate("2", "Café & Bakery Promo", "Restaurant", "Warm cozy morning aesthetic for coffee shops and eateries", "Fresh artisan croissants and single-origin pour-over coffee in a sunlit café", 3),
        AdTemplate("3", "Fitness & Workout Reel", "Business", "High-energy fitness challenge and motivational gym promo", "Intense morning cardio workout with professional trainer in modern gym", 5),
        AdTemplate("4", "Fashion Lookbook", "Social Media", "Trendy stylish model showcase with smooth modern transitions", "Spring streetwear collection fashion shoot in urban downtown alley", 4),
        AdTemplate("5", "App & SaaS Explainer", "Technology", "Clean futuristic software feature demonstration", "Sleek mobile app interface with intuitive gesture animations", 4)
    )

    init { refreshCacheSize() }

    fun navigateTo(screen: AppScreen) { _currentScreen.value = screen }
    fun selectProject(project: Project?) { _currentProject.value = project }

    fun createNewProject(title: String, description: String, aspectRatio: String) {
        val newProject = Project(
            title = title,
            description = description,
            aspectRatio = aspectRatio,
            scenes = listOf(Scene(sceneNumber = 1, prompt = description.ifEmpty { "Opening hook scene" }, duration = 4f)),
            tracks = listOf(
                TrackItem(trackType = TrackType.VIDEO, name = "คลิปวิดีโอหลัก", duration = 4f),
                TrackItem(trackType = TrackType.MUSIC, name = "เพลงประกอบ", duration = 4f)
            )
        )
        _projects.value = listOf(newProject) + _projects.value
        persistProjects()
        _currentProject.value = newProject
        navigateTo(AppScreen.VIDEO_EDITOR)
    }

    fun addMediaFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val context = getApplication<Application>()
        val importedTracks = uris.mapNotNull { uri ->
            try {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                val type = when {
                    mimeType.startsWith("video/") -> TrackType.VIDEO
                    mimeType.startsWith("image/") -> TrackType.IMAGE
                    else -> null
                } ?: return@mapNotNull null
                val displayName = context.contentResolver.query(
                    uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "ไฟล์สื่อ"
                TrackItem(trackType = type, name = displayName, startTime = 0f, duration = 5f, uri = uri.toString())
            } catch (error: Exception) {
                Log.e(TAG, "Unable to import media: $uri", error)
                null
            }
        }
        if (importedTracks.isEmpty()) {
            _aiState.value = AiUiState.Error("ไม่พบไฟล์ภาพหรือวิดีโอที่รองรับ")
            return
        }
        val existing = _currentProject.value
        val project = if (existing == null) {
            Project(
                title = "โปรเจกต์ใหม่", description = "นำเข้าไฟล์จากอุปกรณ์",
                tracks = importedTracks,
                durationSeconds = importedTracks.sumOf { it.duration.toInt() }.coerceAtLeast(1),
                thumbnailUri = importedTracks.firstOrNull { it.trackType == TrackType.IMAGE }?.uri.orEmpty()
            )
        } else {
            val baseTime = existing.tracks.sumOf { it.duration.toDouble() }.toFloat()
            val mergedTracks = existing.tracks + importedTracks.mapIndexed { index, track ->
                track.copy(startTime = baseTime + index * 5f)
            }
            existing.copy(
                tracks = mergedTracks,
                durationSeconds = mergedTracks.sumOf { it.duration.toInt() }.coerceAtLeast(1),
                thumbnailUri = existing.thumbnailUri.ifBlank {
                    importedTracks.firstOrNull { it.trackType == TrackType.IMAGE }?.uri.orEmpty()
                },
                updatedAt = System.currentTimeMillis()
            )
        }
        _projects.value = listOf(project) + _projects.value.filterNot { it.id == project.id }
        _currentProject.value = project
        persistProjects()
        _aiState.value = AiUiState.Success("นำเข้าไฟล์สื่อ ${importedTracks.size} รายการแล้ว")
    }

    fun addAudioFile(uri: Uri) {
        val context = getApplication<Application>()
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (error: Exception) {
            Log.w(TAG, "Audio URI permission could not be persisted: $uri", error)
        }
        val displayName = context.contentResolver.query(
            uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "ไฟล์เสียง"
        val audioTrack = TrackItem(
            trackType = TrackType.MUSIC,
            name = displayName,
            startTime = _currentProject.value?.tracks?.sumOf { it.duration.toDouble() }?.toFloat() ?: 0f,
            duration = 5f,
            uri = uri.toString()
        )
        val existing = _currentProject.value
        val project = if (existing == null) {
            Project(title = "โปรเจกต์ใหม่", description = "นำเข้าเสียงประกอบ", tracks = listOf(audioTrack))
        } else {
            existing.copy(
                tracks = existing.tracks + audioTrack,
                durationSeconds = (audioTrack.startTime + audioTrack.duration).toInt().coerceAtLeast(1),
                updatedAt = System.currentTimeMillis()
            )
        }
        _currentProject.value = project
        _projects.value = listOf(project) + _projects.value.filterNot { it.id == project.id }
        persistProjects()
        _aiState.value = AiUiState.Success("เพิ่มไฟล์เสียงลงในไทม์ไลน์แล้ว: $displayName")
    }

    fun removeTrack(trackId: String) {
        val project = _currentProject.value ?: return
        val tracks = project.tracks.filterNot { it.id == trackId }
        val updated = project.copy(
            tracks = tracks,
            durationSeconds = tracks.sumOf { it.duration.toInt() }.coerceAtLeast(1),
            updatedAt = System.currentTimeMillis()
        )
        _currentProject.value = updated
        _projects.value = _projects.value.map { if (it.id == updated.id) updated else it }
        persistProjects()
    }

    fun updateTrackSettings(trackId: String, duration: Float? = null, volume: Float? = null, speed: Float? = null) {
        val project = _currentProject.value ?: return
        val tracks = project.tracks.map { track ->
            if (track.id != trackId) track else track.copy(
                duration = duration?.coerceIn(0.5f, 600f) ?: track.duration,
                volume = volume?.coerceIn(0f, 1f) ?: track.volume,
                speed = speed?.coerceIn(0.25f, 4f) ?: track.speed
            )
        }
        val updated = project.copy(
            tracks = tracks,
            durationSeconds = tracks.maxOfOrNull { (it.startTime + it.duration).toInt() }?.coerceAtLeast(1) ?: 1,
            updatedAt = System.currentTimeMillis()
        )
        _currentProject.value = updated
        _projects.value = _projects.value.map { if (it.id == updated.id) updated else it }
        persistProjects()
    }

    fun moveTrack(trackId: String, direction: Int) {
        val project = _currentProject.value ?: return
        val tracks = project.tracks.toMutableList()
        val index = tracks.indexOfFirst { it.id == trackId }
        val target = index + direction.coerceIn(-1, 1)
        if (index < 0 || target !in tracks.indices) return
        val item = tracks.removeAt(index)
        tracks.add(target, item)
        var cursor = 0f
        val arranged = tracks.map { track ->
            track.copy(startTime = cursor).also { cursor += it.duration }
        }
        val updated = project.copy(
            tracks = arranged,
            durationSeconds = cursor.toInt().coerceAtLeast(1),
            updatedAt = System.currentTimeMillis()
        )
        _currentProject.value = updated
        _projects.value = _projects.value.map { if (it.id == updated.id) updated else it }
        persistProjects()
    }

    fun deleteProject(projectId: String) {
        _projects.value = _projects.value.filterNot { it.id == projectId }
        if (_currentProject.value?.id == projectId) _currentProject.value = null
        persistProjects()
    }

    fun clearMediaCache() {
        val cacheDirectory = getApplication<Application>().cacheDir
        cacheDirectory.listFiles()?.forEach { it.deleteRecursively() }
        refreshCacheSize()
    }

    private fun refreshCacheSize() {
        _cacheSizeLabel.value = formatBytes(directorySize(getApplication<Application>().cacheDir))
    }

    private fun directorySize(file: File): Long =
        if (file.isFile) file.length() else file.listFiles()?.sumOf { directorySize(it) } ?: 0L

    private fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }

    private fun persistProjects() {
        val array = JSONArray()
        _projects.value.forEach { project ->
            val scenes = JSONArray()
            project.scenes.forEach { scene ->
                scenes.put(JSONObject().apply {
                    put("id", scene.id); put("sceneNumber", scene.sceneNumber)
                    put("prompt", scene.prompt); put("duration", scene.duration.toDouble())
                    put("imageUri", scene.imageUri); put("voiceText", scene.voiceText); put("style", scene.style)
                })
            }
            val tracks = JSONArray()
            project.tracks.forEach { track ->
                tracks.put(JSONObject().apply {
                    put("id", track.id); put("trackType", track.trackType.name); put("name", track.name)
                    put("startTime", track.startTime.toDouble()); put("duration", track.duration.toDouble())
                    put("uri", track.uri); put("volume", track.volume.toDouble()); put("speed", track.speed.toDouble())
                })
            }
            array.put(JSONObject().apply {
                put("id", project.id); put("title", project.title); put("description", project.description)
                put("aspectRatio", project.aspectRatio); put("createdAt", project.createdAt)
                put("updatedAt", project.updatedAt); put("durationSeconds", project.durationSeconds)
                put("status", project.status); put("thumbnailUri", project.thumbnailUri)
                put("scenes", scenes); put("tracks", tracks)
            })
        }
        preferences.edit().putString(PROJECTS_KEY, array.toString()).apply()
    }

    private fun loadProjects(): List<Project> {
        val saved = preferences.getString(PROJECTS_KEY, null) ?: return emptyList()
        return try {
            val array = JSONArray(saved)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val scenesJson = item.optJSONArray("scenes") ?: JSONArray()
                val tracksJson = item.optJSONArray("tracks") ?: JSONArray()
                val scenes = (0 until scenesJson.length()).map { sceneIndex ->
                    val scene = scenesJson.getJSONObject(sceneIndex)
                    Scene(
                        id = scene.optString("id"), sceneNumber = scene.optInt("sceneNumber", sceneIndex + 1),
                        prompt = scene.optString("prompt"), duration = scene.optDouble("duration", 3.0).toFloat(),
                        imageUri = scene.optString("imageUri"), voiceText = scene.optString("voiceText"),
                        style = scene.optString("style", "Cinematic")
                    )
                }
                val tracks = (0 until tracksJson.length()).mapNotNull { trackIndex ->
                    val track = tracksJson.getJSONObject(trackIndex)
                    val type = runCatching { TrackType.valueOf(track.optString("trackType")) }.getOrNull()
                        ?: return@mapNotNull null
                    TrackItem(
                        id = track.optString("id"), trackType = type, name = track.optString("name"),
                        startTime = track.optDouble("startTime").toFloat(), duration = track.optDouble("duration", 5.0).toFloat(),
                        uri = track.optString("uri"), volume = track.optDouble("volume", 1.0).toFloat(),
                        speed = track.optDouble("speed", 1.0).toFloat()
                    )
                }
                Project(
                    id = item.optString("id"), title = item.optString("title", "โปรเจกต์ไม่มีชื่อ"),
                    description = item.optString("description"), aspectRatio = item.optString("aspectRatio", "9:16"),
                    createdAt = item.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = item.optLong("updatedAt", System.currentTimeMillis()),
                    durationSeconds = item.optInt("durationSeconds", 15), status = item.optString("status", "ฉบับร่าง"),
                    scenes = scenes, tracks = tracks, thumbnailUri = item.optString("thumbnailUri")
                )
            }
        } catch (error: Exception) {
            Log.e(TAG, "Unable to restore saved projects", error)
            emptyList()
        }
    }

    private val storyboardSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Video project title"),
            "scenes" to Schema.array(items = Schema.obj(properties = mapOf(
                "sceneNumber" to Schema.integer(description = "Scene sequence number"),
                "prompt" to Schema.string(description = "Visual description prompt for video generation"),
                "duration" to Schema.double(description = "Scene duration in seconds"),
                "voiceText" to Schema.string(description = "Voiceover narration script for this scene")
            )), description = "List of storyboard scenes")
        )
    )

    private val storyboardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = storyboardSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig { thinkingLevel = ThinkingLevel.LOW }
            }
        )
    }

    fun generateAiStoryboard(topic: String, style: String, numScenes: Int = 4) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val response = storyboardModel.generateContent(
                    "สร้างสตอรี่บอร์ดวิดีโอภาษาไทยอย่างมืออาชีพ หัวข้อ: '$topic' รูปแบบ: '$style' จำนวนทั้งหมด $numScenes ฉากพอดี กรุณาเขียนชื่อโครงการ คำอธิบายภาพ และบทบรรยายเสียงเป็นภาษาไทยทั้งหมด ยกเว้นชื่อเฉพาะหรือคำทางเทคนิคที่จำเป็น"
                )
                val jsonText = response.text.orEmpty()
                if (jsonText.isBlank()) {
                    _aiState.value = AiUiState.Error("AI ไม่ได้ส่งผลลัพธ์กลับมา กรุณาลองอีกครั้ง")
                    return@launch
                }
                val jsonObject = JSONObject(jsonText)
                val sceneArray = jsonObject.optJSONArray("scenes")
                val scenes = mutableListOf<Scene>()
                if (sceneArray != null) for (i in 0 until sceneArray.length()) {
                    val item = sceneArray.getJSONObject(i)
                    scenes.add(Scene(
                        sceneNumber = item.optInt("sceneNumber", i + 1),
                        prompt = item.optString("prompt", "ฉากที่ ${i + 1}"),
                        duration = item.optDouble("duration", 4.0).toFloat(),
                        voiceText = item.optString("voiceText"), style = style
                    ))
                }
                val project = Project(
                    title = jsonObject.optString("title", topic), description = topic, scenes = scenes,
                    tracks = scenes.mapIndexed { index, scene ->
                        TrackItem(trackType = TrackType.VIDEO, name = "คลิปฉากที่ ${index + 1}",
                            startTime = index * 4f, duration = scene.duration)
                    }
                )
                _projects.value = listOf(project) + _projects.value
                persistProjects()
                _currentProject.value = project
                _aiState.value = AiUiState.Success("สร้างสตอรี่บอร์ดภาษาไทยเรียบร้อยแล้ว ${scenes.size} ฉาก", jsonObject)
            } catch (error: Exception) {
                Log.e(TAG, "AI Storyboard generation failed", error)
                _aiState.value = AiUiState.Error("ไม่สามารถสร้างสตอรี่บอร์ดได้: ${error.localizedMessage ?: "กรุณาลองอีกครั้ง"}")
            }
        }
    }

    fun generateVoiceOver(text: String, voiceStyle: String) {
        viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                val model = Firebase.ai.generativeModel(modelName = "gemini-3.5-flash-lite")
                val response = model.generateContent("ช่วยปรับบทพากย์ภาษาไทยนี้ให้ลื่นไหล น่าฟัง และสื่ออารมณ์ตามรูปแบบ $voiceStyle โดยคงความหมายเดิมไว้ และตอบกลับเป็นภาษาไทยเท่านั้น: $text")
                _aiState.value = AiUiState.Success("ปรับบทพากย์ภาษาไทยเรียบร้อยแล้ว: ${response.text ?: text}")
            } catch (error: Exception) {
                _aiState.value = AiUiState.Error("ไม่สามารถปรับบทพากย์ได้: ${error.localizedMessage ?: "กรุณาลองอีกครั้ง"}")
            }
        }
    }

    // Real video rendering is intentionally not simulated; the media renderer is a separate milestone.
    fun startExport(resolution: String, format: String) {
        _aiState.value = AiUiState.Error("ระบบเรนเดอร์วิดีโอจริงยังอยู่ระหว่างพัฒนา กรุณารอการเชื่อมต่อ Media Renderer ก่อนส่งออก")
    }
}
