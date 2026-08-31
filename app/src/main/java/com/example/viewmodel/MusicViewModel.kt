package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.CatalogData
import com.example.data.local.CustomPlaylistEntity
import com.example.data.local.DownloadedItemEntity
import com.example.data.local.PlayHistoryEntity
import com.example.data.local.SoundPulseDatabase
import com.example.data.model.AudioEqualizerPreset
import com.example.data.model.AudioQuality
import com.example.data.model.LyricLine
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.model.RepeatMode
import com.example.data.model.SmartDevice
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TrackItem
import com.example.data.repository.MusicRepository
import com.example.engine.RecommendationSection
import com.example.engine.SmartRecommendationEngine
import com.example.engine.TasteProfile
import com.example.player.AudioSynthesizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerUiState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 1L,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f,
    val activeLyricsIndex: Int = 0,
    val currentLyricsLine: LyricLine? = null,
    val isFullPlayerVisible: Boolean = false,
    val isLyricsExpanded: Boolean = false,
    val isDevicesModalVisible: Boolean = false,
    val isEqualizerModalVisible: Boolean = false,
    val isSleepTimerModalVisible: Boolean = false,
    val isCreatePlaylistModalVisible: Boolean = false,
    val sleepTimerMinutesLeft: Int? = null,
    val isAdActive: Boolean = false,
    val adCountdownSeconds: Int = 0,
    val playQueue: List<TrackItem> = emptyList()
)

data class AppSettingsUiState(
    val isPremium: Boolean = true,
    val isOfflineMode: Boolean = false,
    val selectedQuality: AudioQuality = AudioQuality.HIFI_FLAC,
    val equalizerPreset: AudioEqualizerPreset = AudioEqualizerPreset.BASS_BOOST,
    val bassBoost: Float = 0.85f,
    val isSpatialAudio: Boolean = true,
    val currentDevice: SmartDevice = CatalogData.SMART_DEVICES[0]
)

class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val db = SoundPulseDatabase.getInstance(application)
    val repository = MusicRepository(db.musicDao(), viewModelScope)
    private val synthesizer = AudioSynthesizer()

    // Player State
    private val _playerState = MutableStateFlow(PlayerUiState())
    val playerState: StateFlow<PlayerUiState> = _playerState.asStateFlow()

    // Settings State
    private val _settingsState = MutableStateFlow(AppSettingsUiState())
    val settingsState: StateFlow<AppSettingsUiState> = _settingsState.asStateFlow()

    // Catalog & Persistent lists
    val allTracks: StateFlow<List<TrackItem>> = repository.allCatalogTracks
    val downloadedTrackIds = repository.downloadedTrackIds.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val downloadedItems = repository.downloadedItems.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val favoriteTrackIds = repository.favoriteTrackIds.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val recentHistory = repository.recentHistory.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val customPlaylists = repository.customPlaylistsEntities.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val smartDevices = repository.smartDevices
    val subscriptionPlans: List<SubscriptionPlan> = repository.subscriptionPlans

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedSearchCategory = MutableStateFlow<MediaType?>(null)
    val selectedSearchCategory: StateFlow<MediaType?> = _selectedSearchCategory.asStateFlow()

    // Active Playlist View
    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    // Dynamic Recommendations Flow
    val recommendationSections: StateFlow<List<RecommendationSection>> = combine(
        allTracks,
        recentHistory,
        favoriteTrackIds,
        settingsState,
        downloadedTrackIds
    ) { catalog, history, favs, settings, dlIds ->
        SmartRecommendationEngine.generateRecommendations(
            catalog = catalog,
            history = history,
            favorites = favs.toSet(),
            isOfflineMode = settings.isOfflineMode,
            downloadedIds = dlIds.toSet()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasteProfile: StateFlow<TasteProfile> = combine(
        recentHistory,
        favoriteTrackIds
    ) { history, favs ->
        SmartRecommendationEngine.computeTasteProfile(history, favs.toSet())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TasteProfile("Synthwave & Eletrônica", 12, "Neon Eclipse"))

    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var tracksPlayedCounter = 0

    init {
        // Set initial first track
        val firstTrack = CatalogData.INITIAL_TRACKS.firstOrNull()
        if (firstTrack != null) {
            _playerState.value = _playerState.value.copy(
                currentTrack = firstTrack,
                durationMs = firstTrack.durationMs,
                playQueue = CatalogData.INITIAL_TRACKS
            )
        }

        // Listen to settings from Room
        viewModelScope.launch {
            repository.userSettings.collect { saved ->
                if (saved != null) {
                    _settingsState.value = _settingsState.value.copy(
                        isPremium = saved.isPremium,
                        isOfflineMode = saved.isOfflineMode,
                        selectedQuality = try { AudioQuality.valueOf(saved.audioQuality) } catch (_: Exception) { AudioQuality.HIFI_FLAC },
                        equalizerPreset = try { AudioEqualizerPreset.valueOf(saved.equalizerPreset) } catch (_: Exception) { AudioEqualizerPreset.BASS_BOOST },
                        bassBoost = saved.bassBoost,
                        isSpatialAudio = saved.isSpatialAudio
                    )
                }
            }
        }
    }

    fun playTrack(track: TrackItem, queueContext: List<TrackItem>? = null) {
        val currentQueue = queueContext ?: _playerState.value.playQueue.ifEmpty { allTracks.value }

        // Ad check for non-premium users every 4 songs
        if (!_settingsState.value.isPremium && (tracksPlayedCounter > 0 && tracksPlayedCounter % 4 == 0)) {
            triggerAdBreak(track, currentQueue)
            return
        }

        tracksPlayedCounter++
        _playerState.value = _playerState.value.copy(
            currentTrack = track,
            isPlaying = true,
            currentPositionMs = 0L,
            durationMs = track.durationMs,
            playQueue = currentQueue,
            activeLyricsIndex = 0,
            currentLyricsLine = track.lyrics.firstOrNull()
        )

        synthesizer.start(track.audioMelodyPattern, _settingsState.value.bassBoost)
        startProgressTracking()

        // Record history in background
        viewModelScope.launch {
            repository.recordTrackPlayed(track, 15L, false)
        }
    }

    fun togglePlayPause() {
        val current = _playerState.value
        if (current.currentTrack == null) {
            val first = allTracks.value.firstOrNull() ?: return
            playTrack(first)
            return
        }

        val newPlaying = !current.isPlaying
        _playerState.value = current.copy(isPlaying = newPlaying)

        if (newPlaying) {
            synthesizer.start(current.currentTrack.audioMelodyPattern, _settingsState.value.bassBoost)
            startProgressTracking()
        } else {
            synthesizer.pause()
            progressJob?.cancel()
        }
    }

    fun seekTo(positionMs: Long) {
        val current = _playerState.value
        val track = current.currentTrack ?: return
        val clamped = positionMs.coerceIn(0L, track.durationMs)
        
        val activeLyricIdx = findActiveLyricIndex(track.lyrics, clamped)
        _playerState.value = current.copy(
            currentPositionMs = clamped,
            activeLyricsIndex = activeLyricIdx,
            currentLyricsLine = track.lyrics.getOrNull(activeLyricIdx)
        )
    }

    fun skipToNext() {
        val current = _playerState.value
        val queue = current.playQueue.ifEmpty { allTracks.value }
        if (queue.isEmpty()) return

        val nextTrack = if (current.isShuffle) {
            queue.filter { it.id != current.currentTrack?.id }.randomOrNull() ?: queue.first()
        } else {
            val currentIndex = queue.indexOfFirst { it.id == current.currentTrack?.id }
            if (currentIndex >= 0 && currentIndex < queue.size - 1) {
                queue[currentIndex + 1]
            } else {
                queue.first()
            }
        }
        playTrack(nextTrack, queue)
    }

    fun skipToPrevious() {
        val current = _playerState.value
        if (current.currentPositionMs > 5000L) {
            seekTo(0L)
            return
        }
        val queue = current.playQueue.ifEmpty { allTracks.value }
        if (queue.isEmpty()) return

        val currentIndex = queue.indexOfFirst { it.id == current.currentTrack?.id }
        val prevTrack = if (currentIndex > 0) {
            queue[currentIndex - 1]
        } else {
            queue.last()
        }
        playTrack(prevTrack, queue)
    }

    fun toggleShuffle() {
        _playerState.value = _playerState.value.copy(
            isShuffle = !_playerState.value.isShuffle
        )
    }

    fun toggleRepeat() {
        val currentMode = _playerState.value.repeatMode
        val nextMode = when (currentMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _playerState.value = _playerState.value.copy(repeatMode = nextMode)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playerState.value = _playerState.value.copy(playbackSpeed = speed)
    }

    fun toggleFavorite(track: TrackItem) {
        viewModelScope.launch {
            val isFav = favoriteTrackIds.value.contains(track.id)
            repository.toggleFavorite(track.id, isFav)
        }
    }

    fun toggleDownload(track: TrackItem) {
        viewModelScope.launch {
            val isDl = downloadedTrackIds.value.contains(track.id)
            repository.toggleDownload(track, isDl)
        }
    }

    fun setOfflineMode(enabled: Boolean) {
        _settingsState.value = _settingsState.value.copy(isOfflineMode = enabled)
        persistSettings()
    }

    fun setAudioQuality(quality: AudioQuality) {
        _settingsState.value = _settingsState.value.copy(selectedQuality = quality)
        persistSettings()
    }

    fun setEqualizerPreset(preset: AudioEqualizerPreset) {
        _settingsState.value = _settingsState.value.copy(equalizerPreset = preset)
        synthesizer.updateParams(
            _playerState.value.currentTrack?.audioMelodyPattern ?: 1,
            _settingsState.value.bassBoost
        )
        persistSettings()
    }

    fun setBassBoost(level: Float) {
        _settingsState.value = _settingsState.value.copy(bassBoost = level)
        synthesizer.updateParams(
            _playerState.value.currentTrack?.audioMelodyPattern ?: 1,
            level
        )
        persistSettings()
    }

    fun toggleSpatialAudio() {
        val newSpatial = !_settingsState.value.isSpatialAudio
        _settingsState.value = _settingsState.value.copy(isSpatialAudio = newSpatial)
        persistSettings()
    }

    fun selectDevice(device: SmartDevice) {
        repository.selectDevice(device.id)
        _settingsState.value = _settingsState.value.copy(currentDevice = device)
        persistSettings()
    }

    fun togglePremium(isPremium: Boolean) {
        _settingsState.value = _settingsState.value.copy(
            isPremium = isPremium,
            selectedQuality = if (isPremium) AudioQuality.HIFI_FLAC else AudioQuality.STANDARD_128K
        )
        persistSettings()
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        _playerState.value = _playerState.value.copy(
            sleepTimerMinutesLeft = minutes,
            isSleepTimerModalVisible = false
        )

        if (minutes != null && minutes > 0) {
            sleepTimerJob = viewModelScope.launch {
                var remaining = minutes
                while (remaining > 0 && isActive) {
                    delay(60_000L)
                    remaining--
                    _playerState.value = _playerState.value.copy(sleepTimerMinutesLeft = remaining)
                }
                // Stop playback when timer ends
                _playerState.value = _playerState.value.copy(
                    isPlaying = false,
                    sleepTimerMinutesLeft = null
                )
                synthesizer.pause()
            }
        }
    }

    fun openFullPlayer() {
        _playerState.value = _playerState.value.copy(isFullPlayerVisible = true)
    }

    fun closeFullPlayer() {
        _playerState.value = _playerState.value.copy(isFullPlayerVisible = false)
    }

    fun toggleLyricsExpanded() {
        _playerState.value = _playerState.value.copy(
            isLyricsExpanded = !_playerState.value.isLyricsExpanded
        )
    }

    fun showDevicesModal(show: Boolean) {
        _playerState.value = _playerState.value.copy(isDevicesModalVisible = show)
    }

    fun showEqualizerModal(show: Boolean) {
        _playerState.value = _playerState.value.copy(isEqualizerModalVisible = show)
    }

    fun showSleepTimerModal(show: Boolean) {
        _playerState.value = _playerState.value.copy(isSleepTimerModalVisible = show)
    }

    fun showCreatePlaylistModal(show: Boolean) {
        _playerState.value = _playerState.value.copy(isCreatePlaylistModalVisible = show)
    }

    fun createPlaylist(name: String, description: String, emoji: String, colorHex: Long) {
        viewModelScope.launch {
            repository.createCustomPlaylist(name, description, emoji, colorHex)
            _playerState.value = _playerState.value.copy(isCreatePlaylistModalVisible = false)
        }
    }

    fun openPlaylist(playlist: Playlist?) {
        _selectedPlaylist.value = playlist
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSearchCategory(category: MediaType?) {
        _selectedSearchCategory.value = category
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            val stepMs = 300L
            while (_playerState.value.isPlaying && isActive) {
                delay(stepMs)
                val current = _playerState.value
                val track = current.currentTrack ?: break
                val speed = current.playbackSpeed
                val newPos = current.currentPositionMs + (stepMs * speed).toLong()

                if (newPos >= track.durationMs) {
                    handleTrackEnded()
                    break
                } else {
                    val activeLyricIdx = findActiveLyricIndex(track.lyrics, newPos)
                    _playerState.value = current.copy(
                        currentPositionMs = newPos,
                        activeLyricsIndex = activeLyricIdx,
                        currentLyricsLine = track.lyrics.getOrNull(activeLyricIdx)
                    )
                }
            }
        }
    }

    private fun handleTrackEnded() {
        val current = _playerState.value
        val track = current.currentTrack
        if (track != null) {
            viewModelScope.launch {
                repository.recordTrackPlayed(track, track.durationMs / 1000L, true)
            }
        }

        when (current.repeatMode) {
            RepeatMode.ONE -> {
                seekTo(0L)
                synthesizer.start(track?.audioMelodyPattern ?: 1, _settingsState.value.bassBoost)
                startProgressTracking()
            }
            RepeatMode.ALL -> {
                skipToNext()
            }
            RepeatMode.OFF -> {
                val queue = current.playQueue.ifEmpty { allTracks.value }
                val currentIndex = queue.indexOfFirst { it.id == track?.id }
                if (currentIndex >= 0 && currentIndex < queue.size - 1) {
                    skipToNext()
                } else {
                    _playerState.value = current.copy(
                        isPlaying = false,
                        currentPositionMs = 0L
                    )
                    synthesizer.stop()
                }
            }
        }
    }

    private fun triggerAdBreak(nextTrack: TrackItem, queue: List<TrackItem>) {
        _playerState.value = _playerState.value.copy(
            isAdActive = true,
            adCountdownSeconds = 5,
            isPlaying = false
        )
        synthesizer.pause()

        viewModelScope.launch {
            var count = 5
            while (count > 0 && isActive) {
                delay(1000L)
                count--
                _playerState.value = _playerState.value.copy(adCountdownSeconds = count)
            }
            _playerState.value = _playerState.value.copy(isAdActive = false)
            playTrack(nextTrack, queue)
        }
    }

    private fun findActiveLyricIndex(lyrics: List<LyricLine>, positionMs: Long): Int {
        if (lyrics.isEmpty()) return 0
        var activeIndex = 0
        for (i in lyrics.indices) {
            if (positionMs >= lyrics[i].timeMs) {
                activeIndex = i
            } else {
                break
            }
        }
        return activeIndex
    }

    private fun persistSettings() {
        viewModelScope.launch {
            val s = _settingsState.value
            repository.saveSettings(
                isPremium = s.isPremium,
                isOfflineMode = s.isOfflineMode,
                audioQuality = s.selectedQuality.name,
                equalizerPreset = s.equalizerPreset.name,
                isSpatialAudio = s.isSpatialAudio,
                bassBoost = s.bassBoost,
                selectedDeviceId = s.currentDevice.id
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        synthesizer.release()
        progressJob?.cancel()
        sleepTimerJob?.cancel()
    }
}
