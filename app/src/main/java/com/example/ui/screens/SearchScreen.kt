package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaType
import com.example.data.model.TrackItem
import com.example.ui.components.TrackListItem
import com.example.ui.theme.SpotifyCard
import com.example.ui.theme.SpotifyCardElevated
import com.example.ui.theme.SpotifyDark
import com.example.ui.theme.SpotifyGreenBright
import com.example.ui.theme.TextGray
import com.example.ui.theme.TextWhite

data class BrowseCategory(
    val title: String,
    val color: Long,
    val emoji: String,
    val genreFilter: String
)

@Composable
fun SearchScreen(
    tracks: List<TrackItem>,
    currentTrackId: String?,
    isPlaying: Boolean,
    downloadedTrackIds: List<String>,
    favoriteTrackIds: List<String>,
    searchQuery: String,
    selectedCategory: MediaType?,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelect: (MediaType?) -> Unit,
    onTrackClick: (TrackItem) -> Unit,
    onFavoriteToggle: (TrackItem) -> Unit,
    onDownloadToggle: (TrackItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf(
        BrowseCategory("Eletrônica & Synth", 0xFF7928CA, "🌌", "Synthwave"),
        BrowseCategory("Lo-Fi & Foco", 0xFF10B981, "☕", "Lo-Fi"),
        BrowseCategory("MPB & Brasil", 0xFFF59E0B, "🏖️", "MPB"),
        BrowseCategory("Podcasts Tech", 0xFF8B5CF6, "🎙️", "Tecnologia"),
        BrowseCategory("Audiolivros", 0xFF6366F1, "📚", "Desenvolvimento"),
        BrowseCategory("Hi-Fi Lossless", 0xFF3B82F6, "💎", "Eletrônica"),
        BrowseCategory("Acústico & Folk", 0xFFD97706, "🎸", "Acoustic"),
        BrowseCategory("Saúde & Mente", 0xFF06B6D4, "🧠", "Saúde"),
        BrowseCategory("Pop Global", 0xFFEC4899, "🔥", "Pop"),
        BrowseCategory("Ficção Científica", 0xFF312E81, "🚀", "Ficção")
    )

    val searchResults = if (searchQuery.isBlank() && selectedCategory == null) {
        emptyList()
    } else {
        tracks.filter { track ->
            val matchQuery = searchQuery.isBlank() ||
                track.title.contains(searchQuery, ignoreCase = true) ||
                track.artist.contains(searchQuery, ignoreCase = true) ||
                track.album.contains(searchQuery, ignoreCase = true) ||
                track.genre.contains(searchQuery, ignoreCase = true)

            val matchCategory = selectedCategory == null || track.mediaType == selectedCategory
            matchQuery && matchCategory
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpotifyDark)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Buscar",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = TextWhite
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Search Text Input Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("O que você quer ouvir? Músicas, artistas, podcasts...") },
            leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar", tint = TextGray)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Limpar busca", tint = TextWhite)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = SpotifyCardElevated,
                unfocusedContainerColor = SpotifyCardElevated,
                focusedBorderColor = SpotifyGreenBright,
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input_field")
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Category Filter Row
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChipItem(
                label = "Tudo",
                isSelected = (selectedCategory == null),
                onClick = { onCategorySelect(null) }
            )
            FilterChipItem(
                label = "Músicas",
                isSelected = (selectedCategory == MediaType.MUSIC),
                onClick = { onCategorySelect(MediaType.MUSIC) }
            )
            FilterChipItem(
                label = "Podcasts",
                isSelected = (selectedCategory == MediaType.PODCAST),
                onClick = { onCategorySelect(MediaType.PODCAST) }
            )
            FilterChipItem(
                label = "Audiolivros",
                isSelected = (selectedCategory == MediaType.AUDIOBOOK),
                onClick = { onCategorySelect(MediaType.AUDIOBOOK) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (searchQuery.isNotBlank() || selectedCategory != null) {
            // Search Results List
            if (searchResults.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Nenhum resultado encontrado para '$searchQuery'",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextWhite
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tente buscar por gênero, título de podcast ou artista.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextGray
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(searchResults) { track ->
                        val isCurrent = (track.id == currentTrackId)
                        val isFav = favoriteTrackIds.contains(track.id)
                        val isDl = downloadedTrackIds.contains(track.id)

                        TrackListItem(
                            track = track,
                            isPlaying = isPlaying,
                            isCurrentTrack = isCurrent,
                            isFavorite = isFav,
                            isDownloaded = isDl,
                            onTrackClick = { onTrackClick(track) },
                            onFavoriteToggle = { onFavoriteToggle(track) },
                            onDownloadToggle = { onDownloadToggle(track) }
                        )
                    }
                }
            }
        } else {
            // Browse Categories Grid
            Text(
                text = "Navegar por Seções",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 120.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(categories) { category ->
                    BrowseCategoryCard(
                        category = category,
                        onClick = { onSearchQueryChange(category.genreFilter) }
                    )
                }
            }
        }
    }
}

@Composable
fun BrowseCategoryCard(
    category: BrowseCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(category.color))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("category_card_${category.title}")
    ) {
        Text(
            text = category.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextWhite,
            modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(0.7f)
        )

        Text(
            text = category.emoji,
            fontSize = 36.sp,
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}
