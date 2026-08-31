package com.example.data.repository

import com.example.data.catalog.CatalogData
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.DownloadedItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlayHistoryEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.UserSettingsEntity
import com.example.data.model.AudioEqualizerPreset
import com.example.data.model.AudioQuality
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.model.SmartDevice
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TrackItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class MusicRepository(
    private val musicDao: MusicDao,
    private val externalScope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {

    private val _allCatalogTracks = MutableStateFlow(CatalogData.INITIAL_TRACKS)
    val allCatalogTracks: StateFlow<List<TrackItem>> = _allCatalogTracks

    val downloadedTrackIds: Flow<List<String>> = musicDao.getAllDownloadedTrackIds()
    val downloadedItems: Flow<List<DownloadedItemEntity>> = musicDao.getAllDownloads()
    val favoriteTrackIds: Flow<List<String>> = musicDao.getAllFavoriteTrackIds()
    val recentHistory: Flow<List<PlayHistoryEntity>> = musicDao.getRecentHistory(30)
    val customPlaylistsEntities: Flow<List<CustomPlaylistEntity>> = musicDao.getAllCustomPlaylists()
    val userSettings: Flow<UserSettingsEntity?> = musicDao.getUserSettings()

    // Smart Devices & Plans
    private val _smartDevices = MutableStateFlow(CatalogData.SMART_DEVICES)
    val smartDevices: StateFlow<List<SmartDevice>> = _smartDevices

    val subscriptionPlans: List<SubscriptionPlan> = CatalogData.SUBSCRIPTION_PLANS

    init {
        // Initialize default downloads if empty so user immediately has offline music ready
        externalScope.launch {
            try {
                // Ensure at least 2 tracks are pre-cached for offline showcase
                musicDao.insertDownload(
                    DownloadedItemEntity(
                        trackId = "track_1",
                        title = "Midnight Horizon",
                        artist = "Neon Eclipse",
                        mediaType = "MUSIC",
                        sizeBytes = 14_200_000L,
                        qualityTag = "Hi-Fi Lossless FLAC"
                    )
                )
                musicDao.insertDownload(
                    DownloadedItemEntity(
                        trackId = "podcast_1",
                        title = "Ep. 42: O Futuro da IA em 2026",
                        artist = "TechPulse Brasil",
                        mediaType = "PODCAST",
                        sizeBytes = 22_500_000L,
                        qualityTag = "Hi-Res Audio 320k"
                    )
                )
                // Default liked track
                musicDao.insertFavorite(FavoriteEntity(trackId = "track_1"))
                musicDao.insertFavorite(FavoriteEntity(trackId = "track_2"))
            } catch (_: Exception) {}
        }
    }

    fun getTrackById(id: String): TrackItem? {
        return _allCatalogTracks.value.find { it.id == id }
    }

    suspend fun toggleFavorite(trackId: String, isFav: Boolean) {
        if (isFav) {
            musicDao.deleteFavorite(trackId)
        } else {
            musicDao.insertFavorite(FavoriteEntity(trackId = trackId))
        }
    }

    suspend fun toggleDownload(track: TrackItem, isDownloaded: Boolean) {
        if (isDownloaded) {
            musicDao.deleteDownload(track.id)
        } else {
            musicDao.insertDownload(
                DownloadedItemEntity(
                    trackId = track.id,
                    title = track.title,
                    artist = track.artist,
                    mediaType = track.mediaType.name,
                    sizeBytes = if (track.hiFiMaster) 18_400_000L else 9_200_000L,
                    qualityTag = if (track.hiFiMaster) "Hi-Fi FLAC 24-bit" else "High 320 kbps"
                )
            )
        }
    }

    suspend fun recordTrackPlayed(track: TrackItem, durationListenedSec: Long, completed: Boolean) {
        musicDao.insertHistory(
            PlayHistoryEntity(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                genre = track.genre,
                mediaType = track.mediaType.name,
                listenedSeconds = durationListenedSec,
                completed = completed
            )
        )
    }

    suspend fun createCustomPlaylist(name: String, description: String, emoji: String, colorHex: Long) {
        val id = "pl_custom_" + UUID.randomUUID().toString().take(8)
        musicDao.insertPlaylist(
            CustomPlaylistEntity(
                id = id,
                name = name,
                description = description,
                emoji = emoji,
                colorHex = colorHex
            )
        )
    }

    suspend fun addTrackToPlaylist(playlistId: String, trackId: String) {
        musicDao.addTrackToPlaylist(PlaylistTrackEntity(playlistId = playlistId, trackId = trackId))
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        musicDao.removeTrackFromPlaylist(playlistId = playlistId, trackId = trackId)
    }

    suspend fun deletePlaylist(playlistId: String) {
        musicDao.deletePlaylist(playlistId)
    }

    fun selectDevice(deviceId: String) {
        _smartDevices.value = _smartDevices.value.map {
            it.copy(isCurrent = (it.id == deviceId))
        }
    }

    suspend fun saveSettings(
        isPremium: Boolean,
        isOfflineMode: Boolean,
        audioQuality: String,
        equalizerPreset: String,
        isSpatialAudio: Boolean,
        bassBoost: Float,
        selectedDeviceId: String
    ) {
        musicDao.saveUserSettings(
            UserSettingsEntity(
                id = 1,
                isPremium = isPremium,
                isOfflineMode = isOfflineMode,
                audioQuality = audioQuality,
                equalizerPreset = equalizerPreset,
                isSpatialAudio = isSpatialAudio,
                bassBoost = bassBoost,
                selectedDeviceId = selectedDeviceId
            )
        )
    }
}
