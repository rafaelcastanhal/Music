package com.example.data.catalog

import com.example.data.model.DeviceType
import com.example.data.model.LyricLine
import com.example.data.model.MediaType
import com.example.data.model.Playlist
import com.example.data.model.SmartDevice
import com.example.data.model.SubscriptionPlan
import com.example.data.model.TrackItem

object CatalogData {

    val INITIAL_TRACKS = listOf(
        TrackItem(
            id = "track_1",
            title = "Midnight Horizon",
            artist = "Neon Eclipse",
            album = "Cyber Luminescence",
            durationMs = 214_000L,
            coverGradientStart = 0xFF7928CA,
            coverGradientEnd = 0xFFFF0080,
            coverEmoji = "🌌",
            mediaType = MediaType.MUSIC,
            genre = "Synthwave / Eletrônica",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 1,
            description = "Batidas eletrônicas imersivas com sintetizadores analógicos dos anos 80 e produção moderna 24-bit Hi-Fi.",
            lyrics = listOf(
                LyricLine(0L, "♪ (Intro de sintetizadores espaciais) ♪"),
                LyricLine(8_000L, "Luzes de neon cortam a escuridão"),
                LyricLine(16_000L, "O asfalto reflete o pulsar do coração"),
                LyricLine(24_000L, "Velocidade na pista, o mundo ficou pra trás"),
                LyricLine(32_000L, "No horizonte da meia-noite encontramos nossa paz"),
                LyricLine(42_000L, "♪ Refrão: Midnight horizon, guia o meu caminhar ♪"),
                LyricLine(52_000L, "Onde o som do futuro nunca vai parar"),
                LyricLine(62_000L, "Sons em alta frequência, vibração sem fim"),
                LyricLine(74_000L, "O universo inteiro ressoando em mim"),
                LyricLine(86_000L, "♪ Solo de lead synth cósmico ♪"),
                LyricLine(102_000L, "Deixe a frequência pura te elevar"),
                LyricLine(114_000L, "No SoundPulse Premium nada vai nos atrasar"),
                LyricLine(130_000L, "Midnight horizon... até o amanhecer."),
                LyricLine(150_000L, "♪ (Fade out suave com reverberação FLAC) ♪")
            )
        ),
        TrackItem(
            id = "track_2",
            title = "Chuva de Café & Lo-Fi",
            artist = "Aura Beats",
            album = "Domingo em Tóquio",
            durationMs = 186_000L,
            coverGradientStart = 0xFF10B981,
            coverGradientEnd = 0xFF047857,
            coverEmoji = "☕",
            mediaType = MediaType.MUSIC,
            genre = "Lo-Fi / Chill",
            releaseYear = 2025,
            hiFiMaster = true,
            audioMelodyPattern = 2,
            description = "Textura quente de vinil com acordes de piano de jazz e som suave de chuva lá fora.",
            lyrics = listOf(
                LyricLine(0L, "♪ (Ruído suave de vinil e gotas de chuva) ♪"),
                LyricLine(10_000L, "O café fumega na xícara fria"),
                LyricLine(20_000L, "O relógio da sala esquecendo do dia"),
                LyricLine(30_000L, "Páginas viradas num ritmo lento"),
                LyricLine(40_000L, "A melodia abraça todo pensamento"),
                LyricLine(52_000L, "♪ (Solo de piano acústico Rhodes) ♪"),
                LyricLine(68_000L, "Deixa a chuva cair no vidro lá fora"),
                LyricLine(80_000L, "Acalma a mente, esquece essa pressa agora"),
                LyricLine(95_000L, "Batida perfeita pra focar e sonhar"),
                LyricLine(110_000L, "Em alta fidelidade pra você relaxar"),
                LyricLine(130_000L, "♪ (Saxofone suave em fade out) ♪")
            )
        ),
        TrackItem(
            id = "track_3",
            title = "Ritmo do Sol",
            artist = "Marina & Os Navegantes",
            album = "Cores do Litoral",
            durationMs = 198_000L,
            coverGradientStart = 0xFFF59E0B,
            coverGradientEnd = 0xFFEF4444,
            coverEmoji = "🏖️",
            mediaType = MediaType.MUSIC,
            genre = "MPB / Pop Brasil",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 3,
            description = "Harmonias tropicais com violão de nylon brasileiro e percussão viva.",
            lyrics = listOf(
                LyricLine(0L, "♪ (Acordes de violão brasileiro) ♪"),
                LyricLine(7_000L, "Vento da praia trazendo calor"),
                LyricLine(14_000L, "A brisa do mar sussurrando amor"),
                LyricLine(22_000L, "Pés na areia e sorriso estampado"),
                LyricLine(30_000L, "Tudo é mais leve com você ao meu lado"),
                LyricLine(40_000L, "♪ É o ritmo do sol que faz balançar ♪"),
                LyricLine(50_000L, "Canta essa canção até a lua chegar"),
                LyricLine(62_000L, "Toda essa energia, toda essa vibração"),
                LyricLine(75_000L, "Gravada em estúdio com pura emoção"),
                LyricLine(90_000L, "♪ (Percussão e coro de vozes) ♪"),
                LyricLine(110_000L, "Vem viver esse som, vem se conectar!")
            )
        ),
        TrackItem(
            id = "track_4",
            title = "Quantum Echoes",
            artist = "Aether Void",
            album = "Multiverse Resonance",
            durationMs = 230_000L,
            coverGradientStart = 0xFF3B82F6,
            coverGradientEnd = 0xFF1E1B4B,
            coverEmoji = "🔮",
            mediaType = MediaType.MUSIC,
            genre = "Eletrônica Hi-Res",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 4,
            description = "Produzida em áudio espacial 3D com graves profundos sub-bass e agudos cristalinos.",
            lyrics = listOf(
                LyricLine(0L, "♪ (Camadas de frequências cósmicas 3D) ♪"),
                LyricLine(12_000L, "Viajando nas ondas do éter sem direção"),
                LyricLine(25_000L, "Cada partícula em perfeita sincronização"),
                LyricLine(38_000L, "Ouça o eco no vácuo se propagar"),
                LyricLine(50_000L, "♪ Drop potente com sub-bass 20Hz ♪"),
                LyricLine(70_000L, "Quantum echoes... ressonância pura."),
                LyricLine(90_000L, "Áudio Master em 24-bit sem compressão"),
                LyricLine(110_000L, "Sinta a dimensão no seu fone de ouvido.")
            )
        ),
        TrackItem(
            id = "track_5",
            title = "Acoustic Sunset Road",
            artist = "Lucas Silveira",
            album = "Horizonte Aberto",
            durationMs = 175_000L,
            coverGradientStart = 0xFFD97706,
            coverGradientEnd = 0xFF78350F,
            coverEmoji = "🎸",
            mediaType = MediaType.MUSIC,
            genre = "Acoustic / Folk",
            releaseYear = 2025,
            hiFiMaster = true,
            audioMelodyPattern = 5,
            description = "Voz intimista gravada com microfones valvulados Neumann e violão de madeira nobre.",
            lyrics = listOf(
                LyricLine(0L, "♪ (Arpejos de violão folk) ♪"),
                LyricLine(9_000L, "Estrada aberta, o sol vai descendo"),
                LyricLine(18_000L, "Memórias boas que vou recolhendo"),
                LyricLine(28_000L, "Cada quilômetro tem sua lição"),
                LyricLine(38_000L, "Levando a música no coração"),
                LyricLine(48_000L, "♪ Simplicidade que cura a alma ♪"),
                LyricLine(60_000L, "A noite chega trazendo a calma.")
            )
        ),
        TrackItem(
            id = "podcast_1",
            title = "Ep. 42: O Futuro da Inteligência Artificial em 2026",
            artist = "TechPulse Brasil",
            album = "TechPulse Podcast",
            durationMs = 320_000L,
            coverGradientStart = 0xFF8B5CF6,
            coverGradientEnd = 0xFF4C1D95,
            coverEmoji = "🎙️",
            mediaType = MediaType.PODCAST,
            genre = "Tecnologia & Inovação",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 2,
            chapterOrEpisodeInfo = "Episódio 42 • 38 min • Áudio Cristalino",
            description = "Neste episódio discutimos agentes autônomos, modelos generativos em tempo real e as revoluções do software em 2026.",
            lyrics = listOf(
                LyricLine(0L, "[Abertura] Bem-vindos ao TechPulse Brasil!"),
                LyricLine(10_000L, "Hoje temos uma conversa imperdível sobre IA em 2026."),
                LyricLine(22_000L, "Como os novos agentes de código estão transformando o desenvolvimento?"),
                LyricLine(36_000L, "Aceleração de hardware e processamento local nos celulares."),
                LyricLine(50_000L, "Capítulo 1: O salto dos modelos de raciocínio profundo."),
                LyricLine(70_000L, "Capítulo 2: Impactos práticos na produtividade humana.")
            )
        ),
        TrackItem(
            id = "podcast_2",
            title = "Ep. 18: Segredos do Foco e Neurociência",
            artist = "Mente em Alta Performance",
            album = "NeuroCiência no Dia a Dia",
            durationMs = 290_000L,
            coverGradientStart = 0xFF06B6D4,
            coverGradientEnd = 0xFF0891B2,
            coverEmoji = "🧠",
            mediaType = MediaType.PODCAST,
            genre = "Saúde & Mente",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 1,
            chapterOrEpisodeInfo = "Episódio 18 • 25 min • Dicas Práticas",
            description = "Como a dopamina, os ciclos de sono e os estímulos sonoros afetam sua capacidade de concentração sustentada.",
            lyrics = listOf(
                LyricLine(0L, "[Vinheta] Mente em Alta Performance"),
                LyricLine(8_000L, "Por que é tão difícil manter o foco em um mundo hiperconectado?"),
                LyricLine(20_000L, "Hoje exploramos a neurobiologia da atenção."),
                LyricLine(35_000L, "Técnica dos blocos de 90 minutos de concentração."),
                LyricLine(52_000L, "Como frequências sonoras binaurais auxiliam o estado de fluxo.")
            )
        ),
        TrackItem(
            id = "audiobook_1",
            title = "Capítulo 1: A Revolução do Hábito",
            artist = "Narrado por Carlos Eduardo",
            album = "Audiolivro: Hábitos Atômicos & Produtividade",
            durationMs = 340_000L,
            coverGradientStart = 0xFFF59E0B,
            coverGradientEnd = 0xFFB45309,
            coverEmoji = "📚",
            mediaType = MediaType.AUDIOBOOK,
            genre = "Desenvolvimento Pessoal",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 3,
            chapterOrEpisodeInfo = "Capítulo 1 de 14 • Narração Imersiva em Estúdio",
            description = "Edição em audiolivro narrada com precisão dramática. Pequenas mudanças de 1% que geram resultados transformadores.",
            lyrics = listOf(
                LyricLine(0L, "[Narração] Capítulo 1: O Poder das Mudanças de 1%"),
                LyricLine(12_000L, "O sucesso é o produto de hábitos diários, não de transformações únicas."),
                LyricLine(26_000L, "Se você puder melhorar 1% a cada dia durante um ano..."),
                LyricLine(40_000L, "Você terminará trinta e sete vezes melhor ao final do processo."),
                LyricLine(58_000L, "Os hábitos são os juros compostos do autoaperfeiçoamento.")
            )
        ),
        TrackItem(
            id = "audiobook_2",
            title = "Capítulo 3: Os Portais da Galáxia",
            artist = "Narrado por Helena Martins",
            album = "Audiolivro: Crônicas do Hiperespaço",
            durationMs = 310_000L,
            coverGradientStart = 0xFF6366F1,
            coverGradientEnd = 0xFF312E81,
            coverEmoji = "🚀",
            mediaType = MediaType.AUDIOBOOK,
            genre = "Ficção Científica",
            releaseYear = 2026,
            hiFiMaster = true,
            audioMelodyPattern = 4,
            chapterOrEpisodeInfo = "Capítulo 3 • Efeitos Sonoros Espaciais",
            description = "Uma odisseia épica pelos confins da via láctea com ambientação cinematográfica.",
            lyrics = listOf(
                LyricLine(0L, "[Trilha cinematográfica] Capítulo 3: A Travessia de Órion"),
                LyricLine(15_000L, "A nave Argos desacelerou ao cruzar a nuvem de plasma."),
                LyricLine(30_000L, "Diante da tripulação, o gigantesco anel estelar brilhava em azul cobalto."),
                LyricLine(48_000L, "'Preparem os propulsores quânticos', ordenou a capitã.")
            )
        )
    )

    val INITIAL_PLAYLISTS by lazy {
        listOf(
            Playlist(
                id = "pl_daily_mix_1",
                name = "Mix Diário 1",
                description = "Neon Eclipse, Aether Void e novidades sintetizadas para o seu dia.",
                coverEmoji = "✨",
                gradientColor = 0xFF7928CA,
                trackIds = listOf("track_1", "track_4", "track_2"),
                tracks = listOf(INITIAL_TRACKS[0], INITIAL_TRACKS[3], INITIAL_TRACKS[1])
            ),
            Playlist(
                id = "pl_focus_lofi",
                name = "Foco & Relax Lo-Fi",
                description = "Batidas suaves sem distrações para trabalhar e estudar com clareza.",
                coverEmoji = "🎧",
                gradientColor = 0xFF10B981,
                trackIds = listOf("track_2", "track_4", "track_0".take(7)),
                tracks = listOf(INITIAL_TRACKS[1], INITIAL_TRACKS[3], INITIAL_TRACKS[0])
            ),
            Playlist(
                id = "pl_brazil_vibes",
                name = "Brasil Pop & Acústico",
                description = "O melhor da música brasileira com calor e alta fidelidade.",
                coverEmoji = "🇧🇷",
                gradientColor = 0xFFF59E0B,
                trackIds = listOf("track_3", "track_2"),
                tracks = listOf(INITIAL_TRACKS[2], INITIAL_TRACKS[1])
            ),
            Playlist(
                id = "pl_podcasts_top",
                name = "Podcasts em Destaque",
                description = "Episódios imperdíveis sobre tecnologia, ciência e mente.",
                coverEmoji = "🎙️",
                gradientColor = 0xFF8B5CF6,
                trackIds = listOf("podcast_1", "podcast_2"),
                tracks = listOf(INITIAL_TRACKS[4], INITIAL_TRACKS[5])
            )
        )
    }


    val SMART_DEVICES = listOf(
        SmartDevice(
            id = "device_phone",
            name = "Alto-falante do Celular",
            type = DeviceType.PHONE,
            isCurrent = true,
            isLosslessSupported = true,
            location = "Saída Local"
        ),
        SmartDevice(
            id = "device_sony_wh1000",
            name = "Sony WH-1000XM5",
            type = DeviceType.HEADPHONES,
            isCurrent = false,
            isLosslessSupported = true,
            location = "Bluetooth LDAC (990 kbps)"
        ),
        SmartDevice(
            id = "device_soundbar_living",
            name = "Soundbar Sala 7.1.2 (AirPlay/Cast)",
            type = DeviceType.TV_SOUNDBAR,
            isCurrent = false,
            isLosslessSupported = true,
            location = "Wi-Fi 5GHz (Sala de Estar)"
        ),
        SmartDevice(
            id = "device_echo_studio",
            name = "Echo Studio Hi-Fi",
            type = DeviceType.SMART_SPEAKER,
            isCurrent = false,
            isLosslessSupported = true,
            location = "Spotify Connect (Escritório)"
        ),
        SmartDevice(
            id = "device_carplay",
            name = "CarPlay / Car Audio Pro",
            type = DeviceType.CAR_CONNECT,
            isCurrent = false,
            isLosslessSupported = false,
            location = "Conexão Veicular"
        )
    )

    val SUBSCRIPTION_PLANS = listOf(
        SubscriptionPlan(
            id = "plan_individual",
            name = "Premium Individual",
            priceFormatted = "R$ 21,90",
            period = "por mês",
            badge = "MAIS POPULAR",
            features = listOf(
                "Música 100% sem anúncios e sem interrupções",
                "Downloads ilimitados para ouvir offline em qualquer lugar",
                "Áudio Hi-Fi Lossless FLAC 24-bit / 96kHz em estúdio",
                "Pular faixas ilimitadas e tocar qualquer música sob demanda",
                "Suporte a podcasts e audiolivros sem conexão",
                "Integração total com dispositivos inteligentes Connect"
            ),
            isCurrent = true
        ),
        SubscriptionPlan(
            id = "plan_duo",
            name = "Premium Duo",
            priceFormatted = "R$ 27,90",
            period = "por mês",
            badge = "2 CONTAS",
            features = listOf(
                "2 contas Premium individuais para pessoas na mesma casa",
                "Duo Mix: playlist compartilhada atualizada com o gosto de ambos",
                "Sem anúncios e downloads offline em ambos os aparelhos",
                "Qualidade de streaming Ultra HD Lossless"
            )
        ),
        SubscriptionPlan(
            id = "plan_family",
            name = "Premium Família",
            priceFormatted = "R$ 34,90",
            period = "por mês",
            badge = "ATÉ 6 CONTAS",
            features = listOf(
                "Até 6 contas Premium para membros da família",
                "Controle parental para filtrar músicas com conteúdo explícito",
                "SoundPulse Kids incluso com histórias e músicas infantis",
                "Downloads offline individuais em cada dispositivo"
            )
        ),
        SubscriptionPlan(
            id = "plan_student",
            name = "Premium Universitário",
            priceFormatted = "R$ 11,90",
            period = "por mês",
            badge = "50% DE DESCONTO",
            features = listOf(
                "Desconto especial para estudantes universitários elegíveis",
                "Todos os benefícios do plano Premium Individual",
                "Áudio Hi-Res Lossless e modo offline completo"
            )
        )
    )
}
