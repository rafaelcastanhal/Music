package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_items")
data class DownloadedItemEntity(
    @PrimaryKey val trackId: String,
    val title: String,
    val artist: String,
    val mediaType: String,
    val downloadedAt: Long = System.currentTimeMillis(),
    val sizeBytes: Long = 12_500_000L, // approx 12.5MB per track
    val qualityTag: String = "Hi-Fi FLAC 24-bit"
)

@Entity(tableName = "play_history")
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val title: String,
    val artist: String,
    val genre: String,
    val mediaType: String,
    val playedAt: Long = System.currentTimeMillis(),
    val listenedSeconds: Long,
    val completed: Boolean
)

@Entity(tableName = "custom_playlists")
data class CustomPlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val colorHex: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val isDownloaded: Boolean = false
)

@Entity(tableName = "playlist_tracks", primaryKeys = ["playlistId", "trackId"])
data class PlaylistTrackEntity(
    val playlistId: String,
    val trackId: String,
    val orderIndex: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_tracks")
data class FavoriteEntity(
    @PrimaryKey val trackId: String,
    val favoritedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isPremium: Boolean = true,
    val isOfflineMode: Boolean = false,
    val audioQuality: String = "HIFI_FLAC",
    val equalizerPreset: String = "BASS_BOOST",
    val isSpatialAudio: Boolean = true,
    val bassBoost: Float = 0.8f,
    val selectedDeviceId: String = "device_phone"
)
