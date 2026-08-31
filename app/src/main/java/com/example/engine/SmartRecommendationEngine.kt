package com.example.engine

import com.example.data.local.PlayHistoryEntity
import com.example.data.model.MediaType
import com.example.data.model.TrackItem

data class TasteProfile(
    val dominantGenre: String,
    val totalListens: Int,
    val topArtist: String,
    val hiFiListeningRatio: Float = 0.95f
)

data class RecommendationSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconEmoji: String,
    val tracks: List<TrackItem>
)

object SmartRecommendationEngine {

    fun generateRecommendations(
        catalog: List<TrackItem>,
        history: List<PlayHistoryEntity>,
        favorites: Set<String>,
        isOfflineMode: Boolean,
        downloadedIds: Set<String>
    ): List<RecommendationSection> {
        val availablePool = if (isOfflineMode) {
            catalog.filter { downloadedIds.contains(it.id) }
        } else {
            catalog
        }

        if (availablePool.isEmpty()) {
            return emptyList()
        }

        // Count genre affinity from history and favorites
        val genreCounts = mutableMapOf<String, Int>()
        history.forEach {
            genreCounts[it.genre] = (genreCounts[it.genre] ?: 0) + (if (it.completed) 3 else 1)
        }
        favorites.forEach { favId ->
            val track = catalog.find { it.id == favId }
            if (track != null) {
                genreCounts[track.genre] = (genreCounts[track.genre] ?: 0) + 4
            }
        }

        val topGenre = genreCounts.maxByOrNull { it.value }?.key ?: "Synthwave / Eletrônica"

        val musicTracks = availablePool.filter { it.mediaType == MediaType.MUSIC }
        val podcasts = availablePool.filter { it.mediaType == MediaType.PODCAST }
        val audiobooks = availablePool.filter { it.mediaType == MediaType.AUDIOBOOK }

        val sections = mutableListOf<RecommendationSection>()

        // 1. Feito para Você (Smart Personalized Mix)
        val personalizedTracks = musicTracks.sortedByDescending { track ->
            var score = 0
            if (genreCounts.containsKey(track.genre)) score += genreCounts[track.genre]!! * 3
            if (favorites.contains(track.id)) score += 5
            score
        }.ifEmpty { musicTracks }

        sections.add(
            RecommendationSection(
                id = "sec_made_for_you",
                title = "Feito para Você",
                subtitle = "Baseado em suas faixas e gêneros favoritos",
                iconEmoji = "✨",
                tracks = personalizedTracks.take(5)
            )
        )

        // 2. Baseado no seu histórico
        val historyGenreMatches = musicTracks.filter { it.genre.contains(topGenre.take(5), ignoreCase = true) }
        if (historyGenreMatches.isNotEmpty()) {
            sections.add(
                RecommendationSection(
                    id = "sec_history_based",
                    title = "Porque você ouviu $topGenre",
                    subtitle = "Recomendações com acústica e estilo similares",
                    iconEmoji = "🎧",
                    tracks = historyGenreMatches
                )
            )
        }

        // 3. Podcasts & Conhecimento
        if (podcasts.isNotEmpty()) {
            sections.add(
                RecommendationSection(
                    id = "sec_podcasts",
                    title = "Podcasts em Alta",
                    subtitle = "Tecnologia, neurociência e alto desempenho",
                    iconEmoji = "🎙️",
                    tracks = podcasts
                )
            )
        }

        // 4. Audiolivros Imersivos
        if (audiobooks.isNotEmpty()) {
            sections.add(
                RecommendationSection(
                    id = "sec_audiobooks",
                    title = "Audiolivros Essenciais",
                    subtitle = "Narração em estúdio master para ouvir offline",
                    iconEmoji = "📚",
                    tracks = audiobooks
                )
            )
        }

        // 5. Novidades & Hi-Fi Master
        val hiFiMasters = availablePool.filter { it.hiFiMaster }
        if (hiFiMasters.isNotEmpty()) {
            sections.add(
                RecommendationSection(
                    id = "sec_hifi_masters",
                    title = "Áudio Hi-Fi Lossless 24-bit",
                    subtitle = "Qualidade máxima de estúdio sem perdas",
                    iconEmoji = "💎",
                    tracks = hiFiMasters
                )
            )
        }

        return sections
    }

    fun computeTasteProfile(history: List<PlayHistoryEntity>, favorites: Set<String>): TasteProfile {
        if (history.isEmpty() && favorites.isEmpty()) {
            return TasteProfile(
                dominantGenre = "Synthwave & Eletrônica",
                totalListens = 14,
                topArtist = "Neon Eclipse"
            )
        }

        val topGenre = history.groupBy { it.genre }
            .maxByOrNull { it.value.size }?.key ?: "Eletrônica Hi-Res"

        val topArtist = history.groupBy { it.artist }
            .maxByOrNull { it.value.size }?.key ?: "Neon Eclipse"

        return TasteProfile(
            dominantGenre = topGenre,
            totalListens = history.size.coerceAtLeast(1),
            topArtist = topArtist
        )
    }
}
