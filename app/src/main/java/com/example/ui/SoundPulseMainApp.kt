package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Playlist
import com.example.ui.components.AdBreakBanner
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.EqualizerModal
import com.example.ui.components.MiniPlayer
import com.example.ui.components.PlayerExpandedScreen
import com.example.ui.components.SleepTimerDialog
import com.example.ui.components.SmartDevicePickerModal
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.HiFiGold
import com.example.ui.theme.SpotifyBlack
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreen
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite
import com.example.viewmodel.MusicViewModel

enum class MainTab(val title: String) {
    HOME("Início"),
    SEARCH("Buscar"),
    LIBRARY("Sua Biblioteca"),
    PREMIUM("Premium")
}

@Composable
fun SoundPulseMainApp(
    viewModel: MusicViewModel,
    modifier: Modifier = Modifier
) {
    val playerState by viewModel.playerState.collectAsState()
    val settingsState by viewModel.settingsState.collectAsState()

    val allTracks by viewModel.allTracks.collectAsState()
    val downloadedTrackIds by viewModel.downloadedTrackIds.collectAsState()
    val downloadedItems by viewModel.downloadedItems.collectAsState()
    val favoriteTrackIds by viewModel.favoriteTrackIds.collectAsState()
    val customPlaylists by viewModel.customPlaylists.collectAsState()
    val recommendationSections by viewModel.recommendationSections.collectAsState()
    val tasteProfile by viewModel.tasteProfile.collectAsState()
    val smartDevices by viewModel.smartDevices.collectAsState()
    val selectedPlaylist by viewModel.selectedPlaylist.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedSearchCategory.collectAsState()

    var currentTab by remember { mutableStateOf(MainTab.HOME) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = SpotifyDark,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
            ) {
                // Mini Player (docked above bottom navigation bar)
                if (playerState.currentTrack != null && !playerState.isFullPlayerVisible) {
                    val track = playerState.currentTrack!!
                    val isFav = favoriteTrackIds.contains(track.id)

                    MiniPlayer(
                        track = track,
                        isPlaying = playerState.isPlaying,
                        currentPositionMs = playerState.currentPositionMs,
                        durationMs = playerState.durationMs,
                        isFavorite = isFav,
                        currentDevice = settingsState.currentDevice,
                        onPlayPauseClick = { viewModel.togglePlayPause() },
                        onSkipNextClick = { viewModel.skipToNext() },
                        onSkipPreviousClick = { viewModel.skipToPrevious() },
                        onFavoriteToggle = { viewModel.toggleFavorite(track) },
                        onExpandClick = { viewModel.openFullPlayer() }
                    )
                }

                // Bottom Navigation Bar
                NavigationBar(
                    containerColor = SpotifyBlack,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    NavigationBarItem(
                        selected = (currentTab == MainTab.HOME && selectedPlaylist == null),
                        onClick = {
                            viewModel.openPlaylist(null)
                            currentTab = MainTab.HOME
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.HOME && selectedPlaylist == null) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Início"
                            )
                        },
                        label = {
                            Text(
                                text = "Início",
                                fontSize = 11.sp,
                                fontWeight = if (currentTab == MainTab.HOME) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextWhite,
                            selectedTextColor = TextWhite,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("nav_tab_home")
                    )

                    NavigationBarItem(
                        selected = (currentTab == MainTab.SEARCH && selectedPlaylist == null),
                        onClick = {
                            viewModel.openPlaylist(null)
                            currentTab = MainTab.SEARCH
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.SEARCH && selectedPlaylist == null) Icons.Filled.Search else Icons.Outlined.Search,
                                contentDescription = "Buscar"
                            )
                        },
                        label = {
                            Text(
                                text = "Buscar",
                                fontSize = 11.sp,
                                fontWeight = if (currentTab == MainTab.SEARCH) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextWhite,
                            selectedTextColor = TextWhite,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("nav_tab_search")
                    )

                    NavigationBarItem(
                        selected = (currentTab == MainTab.LIBRARY && selectedPlaylist == null),
                        onClick = {
                            viewModel.openPlaylist(null)
                            currentTab = MainTab.LIBRARY
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.LIBRARY && selectedPlaylist == null) Icons.Filled.LibraryMusic else Icons.Outlined.LibraryMusic,
                                contentDescription = "Biblioteca"
                            )
                        },
                        label = {
                            Text(
                                text = "Sua Biblioteca",
                                fontSize = 11.sp,
                                fontWeight = if (currentTab == MainTab.LIBRARY) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextWhite,
                            selectedTextColor = TextWhite,
                            unselectedIconColor = TextGray,
                            unselectedTextColor = TextGray,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("nav_tab_library")
                    )

                    NavigationBarItem(
                        selected = (currentTab == MainTab.PREMIUM && selectedPlaylist == null),
                        onClick = {
                            viewModel.openPlaylist(null)
                            currentTab = MainTab.PREMIUM
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.PREMIUM && selectedPlaylist == null) Icons.Filled.WorkspacePremium else Icons.Outlined.WorkspacePremium,
                                contentDescription = "Premium",
                                tint = if (settingsState.isPremium) HiFiGold else if (currentTab == MainTab.PREMIUM) TextWhite else TextGray
                            )
                        },
                        label = {
                            Text(
                                text = "Premium",
                                fontSize = 11.sp,
                                fontWeight = if (currentTab == MainTab.PREMIUM) FontWeight.Bold else FontWeight.Normal,
                                color = if (settingsState.isPremium) HiFiGold else if (currentTab == MainTab.PREMIUM) TextWhite else TextGray
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (settingsState.isPremium) HiFiGold else TextWhite,
                            selectedTextColor = if (settingsState.isPremium) HiFiGold else TextWhite,
                            unselectedIconColor = if (settingsState.isPremium) HiFiGold.copy(alpha = 0.7f) else TextGray,
                            unselectedTextColor = if (settingsState.isPremium) HiFiGold.copy(alpha = 0.7f) else TextGray,
                            indicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.testTag("nav_tab_premium")
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Screen Content Switcher
            if (selectedPlaylist != null) {
                PlaylistDetailScreen(
                    playlist = selectedPlaylist!!,
                    currentTrackId = playerState.currentTrack?.id,
                    isPlaying = playerState.isPlaying,
                    downloadedTrackIds = downloadedTrackIds,
                    favoriteTrackIds = favoriteTrackIds,
                    onBackClick = { viewModel.openPlaylist(null) },
                    onTrackClick = { track, queue -> viewModel.playTrack(track, queue) },
                    onPlayAllClick = {
                        val first = selectedPlaylist!!.tracks.firstOrNull()
                        if (first != null) viewModel.playTrack(first, selectedPlaylist!!.tracks)
                    },
                    onShuffleAllClick = {
                        val random = selectedPlaylist!!.tracks.randomOrNull()
                        if (random != null) {
                            if (!playerState.isShuffle) viewModel.toggleShuffle()
                            viewModel.playTrack(random, selectedPlaylist!!.tracks)
                        }
                    },
                    onFavoriteToggle = { viewModel.toggleFavorite(it) },
                    onDownloadToggle = { viewModel.toggleDownload(it) }
                )
            } else {
                when (currentTab) {
                    MainTab.HOME -> {
                        HomeScreen(
                            tracks = allTracks,
                            currentTrackId = playerState.currentTrack?.id,
                            isPlaying = playerState.isPlaying,
                            isOfflineMode = settingsState.isOfflineMode,
                            downloadedTrackIds = downloadedTrackIds,
                            favoriteTrackIds = favoriteTrackIds,
                            recommendationSections = recommendationSections,
                            tasteProfile = tasteProfile,
                            onTrackClick = { viewModel.playTrack(it) },
                            onPlaylistClick = { viewModel.openPlaylist(it) },
                            onOpenSettings = { viewModel.showEqualizerModal(true) },
                            onToggleOfflineMode = { viewModel.setOfflineMode(it) }
                        )
                    }
                    MainTab.SEARCH -> {
                        SearchScreen(
                            tracks = allTracks,
                            currentTrackId = playerState.currentTrack?.id,
                            isPlaying = playerState.isPlaying,
                            downloadedTrackIds = downloadedTrackIds,
                            favoriteTrackIds = favoriteTrackIds,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            onCategorySelect = { viewModel.setSearchCategory(it) },
                            onTrackClick = { viewModel.playTrack(it) },
                            onFavoriteToggle = { viewModel.toggleFavorite(it) },
                            onDownloadToggle = { viewModel.toggleDownload(it) }
                        )
                    }
                    MainTab.LIBRARY -> {
                        LibraryScreen(
                            allTracks = allTracks,
                            customPlaylists = customPlaylists,
                            downloadedItems = downloadedItems,
                            downloadedTrackIds = downloadedTrackIds,
                            favoriteTrackIds = favoriteTrackIds,
                            currentTrackId = playerState.currentTrack?.id,
                            isPlaying = playerState.isPlaying,
                            isOfflineMode = settingsState.isOfflineMode,
                            onTrackClick = { viewModel.playTrack(it) },
                            onPlaylistClick = { viewModel.openPlaylist(it) },
                            onCreatePlaylistClick = { viewModel.showCreatePlaylistModal(true) },
                            onFavoriteToggle = { viewModel.toggleFavorite(it) },
                            onDownloadToggle = { viewModel.toggleDownload(it) },
                            onToggleOfflineMode = { viewModel.setOfflineMode(it) }
                        )
                    }
                    MainTab.PREMIUM -> {
                        PremiumScreen(
                            isPremium = settingsState.isPremium,
                            plans = viewModel.subscriptionPlans,
                            onTogglePremium = { viewModel.togglePremium(it) }
                        )
                    }
                }
            }

            // Ad Break Floating Notification when free user hits commercial
            AdBreakBanner(
                isVisible = playerState.isAdActive,
                countdownSeconds = playerState.adCountdownSeconds,
                onUpgradeClick = {
                    currentTab = MainTab.PREMIUM
                    viewModel.openPlaylist(null)
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )

            // Full Expanded Player Overlay
            AnimatedVisibility(
                visible = playerState.isFullPlayerVisible && playerState.currentTrack != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                val track = playerState.currentTrack!!
                val isFav = favoriteTrackIds.contains(track.id)
                val isDl = downloadedTrackIds.contains(track.id)

                PlayerExpandedScreen(
                    track = track,
                    isPlaying = playerState.isPlaying,
                    currentPositionMs = playerState.currentPositionMs,
                    durationMs = playerState.durationMs,
                    isShuffle = playerState.isShuffle,
                    repeatMode = playerState.repeatMode,
                    playbackSpeed = playerState.playbackSpeed,
                    isFavorite = isFav,
                    isDownloaded = isDl,
                    audioQuality = settingsState.selectedQuality,
                    currentDevice = settingsState.currentDevice,
                    activeLyricsIndex = playerState.activeLyricsIndex,
                    isLyricsExpanded = playerState.isLyricsExpanded,
                    sleepTimerMinutesLeft = playerState.sleepTimerMinutesLeft,
                    onCloseClick = { viewModel.closeFullPlayer() },
                    onPlayPauseClick = { viewModel.togglePlayPause() },
                    onSeekTo = { viewModel.seekTo(it) },
                    onSkipNext = { viewModel.skipToNext() },
                    onSkipPrevious = { viewModel.skipToPrevious() },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onToggleRepeat = { viewModel.toggleRepeat() },
                    onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                    onFavoriteToggle = { viewModel.toggleFavorite(track) },
                    onDownloadToggle = { viewModel.toggleDownload(track) },
                    onToggleLyricsExpanded = { viewModel.toggleLyricsExpanded() },
                    onOpenDevicesModal = { viewModel.showDevicesModal(true) },
                    onOpenEqualizerModal = { viewModel.showEqualizerModal(true) },
                    onOpenSleepTimerModal = { viewModel.showSleepTimerModal(true) }
                )
            }
        }
    }

    // Smart Device Picker Modal Sheet
    if (playerState.isDevicesModalVisible) {
        SmartDevicePickerModal(
            devices = smartDevices,
            currentDeviceId = settingsState.currentDevice.id,
            onSelectDevice = { viewModel.selectDevice(it) },
            onDismiss = { viewModel.showDevicesModal(false) }
        )
    }

    // Equalizer & Audio Quality Modal Sheet
    if (playerState.isEqualizerModalVisible) {
        EqualizerModal(
            selectedQuality = settingsState.selectedQuality,
            currentPreset = settingsState.equalizerPreset,
            bassBoostLevel = settingsState.bassBoost,
            isSpatialAudio = settingsState.isSpatialAudio,
            isPremiumUser = settingsState.isPremium,
            onQualitySelected = { viewModel.setAudioQuality(it) },
            onPresetSelected = { viewModel.setEqualizerPreset(it) },
            onBassBoostChange = { viewModel.setBassBoost(it) },
            onSpatialAudioToggle = { viewModel.toggleSpatialAudio() },
            onOpenPremium = {
                viewModel.showEqualizerModal(false)
                viewModel.closeFullPlayer()
                currentTab = MainTab.PREMIUM
            },
            onDismiss = { viewModel.showEqualizerModal(false) }
        )
    }

    // Sleep Timer Dialog
    if (playerState.isSleepTimerModalVisible) {
        SleepTimerDialog(
            currentMinutesLeft = playerState.sleepTimerMinutesLeft,
            onSetTimer = { viewModel.setSleepTimer(it) },
            onDismiss = { viewModel.showSleepTimerModal(false) }
        )
    }

    // Create Playlist Dialog
    if (playerState.isCreatePlaylistModalVisible) {
        CreatePlaylistDialog(
            onDismiss = { viewModel.showCreatePlaylistModal(false) },
            onCreate = { name, desc, emoji, colorHex ->
                viewModel.createPlaylist(name, desc, emoji, colorHex)
            }
        )
    }
}
