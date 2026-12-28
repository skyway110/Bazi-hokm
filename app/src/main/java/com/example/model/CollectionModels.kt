package com.example.model

enum class CardBackDesign(
    val id: String,
    val title: String,
    val subtitle: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val unlockLevel: Int
) {
    ISLIMI("islimi", "اسلیمی سنتی", "نقش‌ونگار ظریف تذهیب ایرانی", 0xFF0E3B50, 0xFF1A6178, 0xFFE6B655, 1),
    ESFAHAN_TILE("esfahan_tile", "کاشی فیروزه اصفهان", "هندسه فیروزه‌ای میدان نقش‌جهان", 0xFF086972, 0xFF17B9A8, 0xFFF3E2B3, 1),
    PERSIAN_MINIATURE("miniature", "نگارگری ایرانی", "الهام از مینیاتور و شعر حافظ", 0xFF6B1D2E, 0xFF9C2E45, 0xFFF4D078, 2),
    ANCIENT_GEO("ancient_geo", "نقوش باستانی", "گره‌چینی اصیل تخت‌جمشید", 0xFF2E233A, 0xFF53406A, 0xFFD9B467, 2),
    FLORAL_GOLOMORGH("floral", "گل و مرغ", "طرح بهاری لطیف با شاخه‌های طلایی", 0xFF1B4332, 0xFF2D6A4F, 0xFFF5B7B1, 3),
    ROYAL_GOLD("royal_gold", "طلا و فیروزه مجلل", "لوکس، درباری و درخشان", 0xFF0C2338, 0xFF0FA3B1, 0xFFFFD166, 4),
    PERSIAN_CARPET("carpet", "فرش تبریز", "ترنج قرمز لاکی با حاشیه اصیل", 0xFF7B1623, 0xFFAA2135, 0xFFE8C884, 5),
    MODERN_ART("modern_art", "هنر معاصر ایران", "ترکیب مدرن خط و هندسه مینیمال", 0xFF1A202C, 0xFF2B6CB0, 0xFFECC94B, 6);

    companion object {
        fun byId(id: String): CardBackDesign = entries.find { it.id == id } ?: ISLIMI
    }
}

enum class GameEnvironment(
    val id: String,
    val title: String,
    val subtitle: String,
    val seasonBadge: String?,
    val tableWoodHex: Long,
    val feltPrimaryHex: Long,
    val feltEdgeHex: Long,
    val accentHex: Long,
    val unlockLevel: Int,
    val defaultPlaylist: MusicPlaylist
) {
    TRADITIONAL_HOUSE(
        "traditional_house",
        "خانه سنتی ایرانی",
        "پنجره ارسی، سماور برنجی و فرش دستباف",
        null,
        0xFF3E2414,
        0xFF124844,
        0xFF0A2826,
        0xFFE6B655,
        1,
        MusicPlaylist.CLASSICAL
    ),
    PERSIAN_GARDEN(
        "persian_garden",
        "باغ ایرانی و حوض",
        "فواره فیروزه‌ای، سرو بلند و بوی یاس",
        "تابستانی",
        0xFF3B2819,
        0xFF0F4C5C,
        0xFF082A33,
        0xFF7DE2D1,
        1,
        MusicPlaylist.GARDEN_AMBIENCE
    ),
    MODERN_LIVING(
        "modern_living",
        "نشیمن لوکس معاصر",
        "معماری مدرن ایرانی با نورپردازی طلایی",
        null,
        0xFF27221E,
        0xFF1E2D3D,
        0xFF0E1721,
        0xFFF2C97D,
        2,
        MusicPlaylist.RELAXING
    ),
    YALDA_NIGHT(
        "yalda_night",
        "شب یلدا",
        "دیوان حافظ، انار سرخ، هندوانه و شمع",
        "ویژه",
        0xFF31181C,
        0xFF4A1322,
        0xFF260912,
        0xFFF7C97E,
        1,
        MusicPlaylist.YALDA
    ),
    TRADITIONAL_CAFE(
        "traditional_cafe",
        "کافه‌قنادی سنتی",
        "طاق آجری، فانوس‌های رنگی و چای تازه‌دم",
        null,
        0xFF3B2314,
        0xFF163F4B,
        0xFF0C2229,
        0xFFF4B860,
        2,
        MusicPlaylist.GATHERING
    ),
    COURTYARD_NOWRUZ(
        "courtyard_nowruz",
        "حیاط بهاری نوروز",
        "سفره هفت‌سین، سنبل، تنگ ماهی و عطر بهار",
        "نوروز",
        0xFF3D2B1F,
        0xFF184D47,
        0xFF0D2B28,
        0xFFFFD166,
        1,
        MusicPlaylist.GATHERING
    );

    companion object {
        fun byId(id: String): GameEnvironment = entries.find { it.id == id } ?: TRADITIONAL_HOUSE
    }
}

enum class MusicPlaylist(val id: String, val title: String, val mood: String) {
    CLASSICAL("classical", "موسیقی دستگاهی سنتی", "نوای تار و سنتور در دستگاه شور"),
    RELAXING("relaxing", "آرامش‌بخش ایرانی", "سه‌تار و نی ملایم و دلنشین"),
    GATHERING("gathering", "دورهمی شاد ایرانی", "ریتم گرم و صمیمی تنبک و سنتور"),
    YALDA("yalda", "موسیقی شب یلدا", "ملودی شاعرانه و نوستالژیک شب‌های بلند"),
    GARDEN_AMBIENCE("garden", "آوای باغ ایرانی", "صدای آب فواره و پرندگان در سحرگاه");

    companion object {
        fun byId(id: String): MusicPlaylist = entries.find { it.id == id } ?: CLASSICAL
    }
}

enum class GraphicsQuality(val title: String) {
    LOW("کم"),
    MEDIUM("متوسط"),
    HIGH("بالا"),
    ULTRA("فوق‌العاده")
}

enum class AnimationSpeed(val title: String, val factor: Float) {
    SLOW("آرام", 1.35f),
    NORMAL("متعادل", 1.0f),
    FAST("سریع", 0.65f)
}

data class AudioSettings(
    val masterVolume: Float = 0.85f,
    val musicVolume: Float = 0.50f,
    val cardSfxVolume: Float = 0.90f,
    val voiceVolume: Float = 0.75f,
    val ambienceVolume: Float = 0.55f,
    val uiVolume: Float = 0.65f,
    val masterMuted: Boolean = false,
    val musicMuted: Boolean = false,
    val cardSfxMuted: Boolean = false,
    val voiceMuted: Boolean = false,
    val ambienceMuted: Boolean = false,
    val uiMuted: Boolean = false,
    val playlist: MusicPlaylist = MusicPlaylist.CLASSICAL
)

data class AppSettings(
    val audio: AudioSettings = AudioSettings(),
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val animationSpeed: AnimationSpeed = AnimationSpeed.NORMAL,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val showHints: Boolean = true,
    val cinematicCamera: Boolean = true,
    val cameraIntensity: Float = 0.75f,
    val autoPlaySingleLegalCard: Boolean = false,
    val uiScale: Float = 1.0f,
    val colorBlindMode: Boolean = false,
    val simplifiedAnimations: Boolean = false,
    val subtitlesEnabled: Boolean = true,
    val defaultTargetScore: Int = 7
)

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val xpReward: Int,
    val unlocked: Boolean
)

data class DailyChallenge(
    val id: String,
    val title: String,
    val target: Int,
    val progress: Int,
    val xpReward: Int
) {
    val completed: Boolean get() = progress >= target
}

data class PlayerProgress(
    val playerName: String = "امیر",
    val playerGender: Gender = Gender.MALE,
    val playerOutfit: OutfitStyle = OutfitStyle.CLASSIC_TURQUOISE,
    val playerPersonality: Personality = Personality.STRATEGIC,
    val selectedEnvironmentId: String = GameEnvironment.TRADITIONAL_HOUSE.id,
    val selectedCardBackId: String = CardBackDesign.ISLIMI.id,
    val favoriteCardBacks: Set<String> = setOf(CardBackDesign.ISLIMI.id),
    val xp: Int = 0,
    val gamesPlayed: Int = 0,
    val gamesWon: Int = 0,
    val roundsWon: Int = 0,
    val kotWins: Int = 0,
    val hakemWins: Int = 0,
    val tournamentsWon: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val trumpUsage: Map<Suit, Int> = emptyMap(),
    val unlockedAchievementIds: Set<String> = emptySet(),
    val dailyWinsProgress: Int = 0,
    val dailyTricksProgress: Int = 0
) {
    val level: Int get() = (xp / 250) + 1
    val xpIntoLevel: Int get() = xp % 250
    val xpPerLevel: Int get() = 250
    val winRatePercent: Int
        get() = if (gamesPlayed == 0) 0 else ((gamesWon * 100f) / gamesPlayed).toInt()
    val favoriteTrumpSuit: Suit?
        get() = trumpUsage.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.key
}
