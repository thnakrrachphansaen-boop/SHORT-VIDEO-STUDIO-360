package com.example.model

import java.util.UUID

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val aspectRatio: String = "9:16", // 9:16, 16:9, 1:1
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 15,
    val status: String = "Draft", // Draft, Processing, Completed
    val scenes: List<Scene> = emptyList(),
    val tracks: List<TrackItem> = emptyList(),
    val thumbnailUri: String = ""
)

data class Scene(
    val id: String = UUID.randomUUID().toString(),
    val sceneNumber: Int,
    val prompt: String,
    val duration: Float = 3.0f,
    val imageUri: String = "",
    val voiceText: String = "",
    val style: String = "Cinematic"
)

data class TrackItem(
    val id: String = UUID.randomUUID().toString(),
    val trackType: TrackType,
    val name: String,
    val startTime: Float = 0f,
    val duration: Float = 5f,
    val uri: String = "",
    val volume: Float = 1.0f,
    val speed: Float = 1.0f
)

enum class TrackType {
    VIDEO, IMAGE, TEXT, VOICE, MUSIC, SFX
}

data class AdTemplate(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val samplePrompt: String,
    val defaultScenesCount: Int
)
