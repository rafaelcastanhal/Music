package com.example.data.model

enum class MediaType(val label: String) {
    MUSIC("Música"),
    PODCAST("Podcast"),
    AUDIOBOOK("Audiolivro")
}

enum class AudioQuality(val title: String, val bitDepthRate: String, val badgeText: String, val isPremiumOnly: Boolean) {
    STANDARD_128K("Padrão", "AAC 128 kbps", "SD", false),
    HIGH_320K("Alta Fidelidade", "Ogg Vorbis 320 kbps", "HQ", false),
    HIFI_FLAC("Lossless Master", "FLAC 24-bit / 96 kHz", "HI-RES", true),
    ULTRA_HD("Studio Ultra HD", "DSD 32-bit / 192 kHz", "STUDIO", true)
}

enum class AudioEqualizerPreset(val displayName: String, val bands: List<Float>) {
    FLAT("Normal (Flat)", listOf(0f, 0f, 0f, 0f, 0f, 0f)),
    BASS_BOOST("Grave Potente (Bass+)", listOf(6f, 5f, 2f, 0f, -1f, 1f)),
    VOCAL_CLARITY("Voz Cristalina", listOf(-2f, 0f, 4f, 6f, 3f, 1f)),
    ELECTRONIC_CLUB("Clube / Eletrônica", listOf(5f, 4f, -1f, 2f, 4f, 5f)),
    ACOUSTIC_WARM("Acústico Caloroso", listOf(3f, 2f, 1f, 2f, 3f, 2f)),
    ROCK_STAGE("Rock & Palco", listOf(4f, 2f, -1f, 1f, 3f, 4f))
}

enum class RepeatMode {
    OFF, ALL, ONE
}

enum class DeviceType(val label: String) {
    PHONE("Este Dispositivo"),
    SMART_SPEAKER("Caixa de Som Inteligente"),
    HEADPHONES("Fones de Ouvido Hi-Fi"),
    TV_SOUNDBAR("Soundbar / TV Sala"),
    CAR_CONNECT("CarPlay / Android Auto")
}

data class LyricLine(
    val timeMs: Long,
    val text: String,
    val translation: String? = null
)

data class TrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val coverGradientStart: Long,
    val coverGradientEnd: Long,
    val coverEmoji: String,
    val lyrics: List<LyricLine>,
    val mediaType: MediaType = MediaType.MUSIC,
    val genre: String = "Pop",
    val releaseYear: Int = 2026,
    val hiFiMaster: Boolean = true,
    val isExplicit: Boolean = false,
    val audioMelodyPattern: Int = 1, // Determines synthesized tone harmony pattern
    val description: String? = null,
    val chapterOrEpisodeInfo: String? = null
)

data class SmartDevice(
    val id: String,
    val name: String,
    val type: DeviceType,
    val isCurrent: Boolean = false,
    val isLosslessSupported: Boolean = true,
    val location: String = "Rede Wi-Fi Local"
)

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val priceFormatted: String,
    val period: String,
    val badge: String? = null,
    val description: String = "",
    val features: List<String>,
    val isCurrent: Boolean = false
)

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val coverEmoji: String,
    val gradientColor: Long,
    val trackIds: List<String> = emptyList(),
    val tracks: List<TrackItem> = emptyList(),
    val isCustom: Boolean = false,
    val isOfflineDownloaded: Boolean = false
)

