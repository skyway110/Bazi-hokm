package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AchievementItem
import com.example.model.AnimationSpeed
import com.example.model.AppSettings
import com.example.model.AudioSettings
import com.example.model.CardBackDesign
import com.example.model.DailyChallenge
import com.example.model.Difficulty
import com.example.model.GameEnvironment
import com.example.model.Gender
import com.example.model.GraphicsQuality
import com.example.model.MusicPlaylist
import com.example.model.OutfitStyle
import com.example.model.Personality
import com.example.model.PlayerProgress
import com.example.model.Suit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hokmDataStore by preferencesDataStore(name = "hokmhoneh_prefs")

class GameRepository(
    private val context: Context,
    private val matchHistoryDao: MatchHistoryDao
) {
    private object Keys {
        // Audio
        val MASTER_VOL = floatPreferencesKey("master_vol")
        val MUSIC_VOL = floatPreferencesKey("music_vol")
        val CARD_SFX_VOL = floatPreferencesKey("card_sfx_vol")
        val VOICE_VOL = floatPreferencesKey("voice_vol")
        val AMBIENCE_VOL = floatPreferencesKey("ambience_vol")
        val UI_VOL = floatPreferencesKey("ui_vol")
        val MASTER_MUTE = booleanPreferencesKey("master_mute")
        val MUSIC_MUTE = booleanPreferencesKey("music_mute")
        val CARD_SFX_MUTE = booleanPreferencesKey("card_sfx_mute")
        val VOICE_MUTE = booleanPreferencesKey("voice_mute")
        val AMBIENCE_MUTE = booleanPreferencesKey("ambience_mute")
        val UI_MUTE = booleanPreferencesKey("ui_mute")
        val PLAYLIST = stringPreferencesKey("playlist")

        // Gameplay & Graphics & Accessibility
        val GRAPHICS = stringPreferencesKey("graphics_quality")
        val ANIM_SPEED = stringPreferencesKey("animation_speed")
        val DIFFICULTY = stringPreferencesKey("difficulty")
        val SHOW_HINTS = booleanPreferencesKey("show_hints")
        val CINEMATIC_CAM = booleanPreferencesKey("cinematic_cam")
        val CAM_INTENSITY = floatPreferencesKey("cam_intensity")
        val AUTO_SINGLE = booleanPreferencesKey("auto_single")
        val UI_SCALE = floatPreferencesKey("ui_scale")
        val COLOR_BLIND = booleanPreferencesKey("color_blind")
        val SIMPLE_ANIMS = booleanPreferencesKey("simple_anims")
        val SUBTITLES = booleanPreferencesKey("subtitles")
        val TARGET_SCORE = intPreferencesKey("target_score")

        // Profile & Progress
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val PLAYER_GENDER = stringPreferencesKey("player_gender")
        val PLAYER_OUTFIT = stringPreferencesKey("player_outfit")
        val PLAYER_PERSONALITY = stringPreferencesKey("player_personality")
        val ENV_ID = stringPreferencesKey("selected_env_id")
        val CARD_BACK_ID = stringPreferencesKey("selected_card_back_id")
        val FAV_CARD_BACKS = stringSetPreferencesKey("fav_card_backs")
        val XP = intPreferencesKey("xp")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val GAMES_WON = intPreferencesKey("games_won")
        val ROUNDS_WON = intPreferencesKey("rounds_won")
        val KOT_WINS = intPreferencesKey("kot_wins")
        val HAKEM_WINS = intPreferencesKey("hakem_wins")
        val TOURNAMENTS_WON = intPreferencesKey("tournaments_won")
        val STREAK_CURR = intPreferencesKey("streak_curr")
        val STREAK_BEST = intPreferencesKey("streak_best")
        val TRUMP_HEARTS = intPreferencesKey("trump_hearts")
        val TRUMP_DIAMONDS = intPreferencesKey("trump_diamonds")
        val TRUMP_CLUBS = intPreferencesKey("trump_clubs")
        val TRUMP_SPADES = intPreferencesKey("trump_spades")
        val ACHIEVEMENTS = stringSetPreferencesKey("achievements")
        val DAILY_WINS = intPreferencesKey("daily_wins")
        val DAILY_TRICKS = intPreferencesKey("daily_tricks")
    }

    val matchHistoryFlow: Flow<List<MatchHistoryEntity>> = matchHistoryDao.observeHistory()

    val settingsFlow: Flow<AppSettings> = context.hokmDataStore.data.map { p ->
        AppSettings(
            audio = AudioSettings(
                masterVolume = p[Keys.MASTER_VOL] ?: 0.85f,
                musicVolume = p[Keys.MUSIC_VOL] ?: 0.50f,
                cardSfxVolume = p[Keys.CARD_SFX_VOL] ?: 0.90f,
                voiceVolume = p[Keys.VOICE_VOL] ?: 0.75f,
                ambienceVolume = p[Keys.AMBIENCE_VOL] ?: 0.55f,
                uiVolume = p[Keys.UI_VOL] ?: 0.65f,
                masterMuted = p[Keys.MASTER_MUTE] ?: false,
                musicMuted = p[Keys.MUSIC_MUTE] ?: false,
                cardSfxMuted = p[Keys.CARD_SFX_MUTE] ?: false,
                voiceMuted = p[Keys.VOICE_MUTE] ?: false,
                ambienceMuted = p[Keys.AMBIENCE_MUTE] ?: false,
                uiMuted = p[Keys.UI_MUTE] ?: false,
                playlist = MusicPlaylist.byId(p[Keys.PLAYLIST] ?: MusicPlaylist.CLASSICAL.id)
            ),
            graphicsQuality = p[Keys.GRAPHICS]?.let { n -> GraphicsQuality.entries.find { it.name == n } }
                ?: GraphicsQuality.HIGH,
            animationSpeed = p[Keys.ANIM_SPEED]?.let { n -> AnimationSpeed.entries.find { it.name == n } }
                ?: AnimationSpeed.NORMAL,
            difficulty = p[Keys.DIFFICULTY]?.let { n -> Difficulty.entries.find { it.name == n } }
                ?: Difficulty.NORMAL,
            showHints = p[Keys.SHOW_HINTS] ?: true,
            cinematicCamera = p[Keys.CINEMATIC_CAM] ?: true,
            cameraIntensity = p[Keys.CAM_INTENSITY] ?: 0.75f,
            autoPlaySingleLegalCard = p[Keys.AUTO_SINGLE] ?: false,
            uiScale = p[Keys.UI_SCALE] ?: 1.0f,
            colorBlindMode = p[Keys.COLOR_BLIND] ?: false,
            simplifiedAnimations = p[Keys.SIMPLE_ANIMS] ?: false,
            subtitlesEnabled = p[Keys.SUBTITLES] ?: true,
            defaultTargetScore = p[Keys.TARGET_SCORE] ?: 7
        )
    }

    val progressFlow: Flow<PlayerProgress> = context.hokmDataStore.data.map { p ->
        val trumpMap = mapOf(
            Suit.HEARTS to (p[Keys.TRUMP_HEARTS] ?: 0),
            Suit.DIAMONDS to (p[Keys.TRUMP_DIAMONDS] ?: 0),
            Suit.CLUBS to (p[Keys.TRUMP_CLUBS] ?: 0),
            Suit.SPADES to (p[Keys.TRUMP_SPADES] ?: 0)
        )
        PlayerProgress(
            playerName = p[Keys.PLAYER_NAME] ?: "امیر",
            playerGender = p[Keys.PLAYER_GENDER]?.let { g -> Gender.entries.find { it.name == g } } ?: Gender.MALE,
            playerOutfit = p[Keys.PLAYER_OUTFIT]?.let { o -> OutfitStyle.entries.find { it.name == o } }
                ?: OutfitStyle.CLASSIC_TURQUOISE,
            playerPersonality = p[Keys.PLAYER_PERSONALITY]?.let { per -> Personality.entries.find { it.name == per } }
                ?: Personality.STRATEGIC,
            selectedEnvironmentId = p[Keys.ENV_ID] ?: GameEnvironment.TRADITIONAL_HOUSE.id,
            selectedCardBackId = p[Keys.CARD_BACK_ID] ?: CardBackDesign.ISLIMI.id,
            favoriteCardBacks = p[Keys.FAV_CARD_BACKS] ?: setOf(CardBackDesign.ISLIMI.id),
            xp = p[Keys.XP] ?: 0,
            gamesPlayed = p[Keys.GAMES_PLAYED] ?: 0,
            gamesWon = p[Keys.GAMES_WON] ?: 0,
            roundsWon = p[Keys.ROUNDS_WON] ?: 0,
            kotWins = p[Keys.KOT_WINS] ?: 0,
            hakemWins = p[Keys.HAKEM_WINS] ?: 0,
            tournamentsWon = p[Keys.TOURNAMENTS_WON] ?: 0,
            currentWinStreak = p[Keys.STREAK_CURR] ?: 0,
            bestWinStreak = p[Keys.STREAK_BEST] ?: 0,
            trumpUsage = trumpMap,
            unlockedAchievementIds = p[Keys.ACHIEVEMENTS] ?: emptySet(),
            dailyWinsProgress = p[Keys.DAILY_WINS] ?: 0,
            dailyTricksProgress = p[Keys.DAILY_TRICKS] ?: 0
        )
    }

    suspend fun saveSettings(s: AppSettings) {
        context.hokmDataStore.edit { p ->
            p[Keys.MASTER_VOL] = s.audio.masterVolume
            p[Keys.MUSIC_VOL] = s.audio.musicVolume
            p[Keys.CARD_SFX_VOL] = s.audio.cardSfxVolume
            p[Keys.VOICE_VOL] = s.audio.voiceVolume
            p[Keys.AMBIENCE_VOL] = s.audio.ambienceVolume
            p[Keys.UI_VOL] = s.audio.uiVolume
            p[Keys.MASTER_MUTE] = s.audio.masterMuted
            p[Keys.MUSIC_MUTE] = s.audio.musicMuted
            p[Keys.CARD_SFX_MUTE] = s.audio.cardSfxMuted
            p[Keys.VOICE_MUTE] = s.audio.voiceMuted
            p[Keys.AMBIENCE_MUTE] = s.audio.ambienceMuted
            p[Keys.UI_MUTE] = s.audio.uiMuted
            p[Keys.PLAYLIST] = s.audio.playlist.id
            p[Keys.GRAPHICS] = s.graphicsQuality.name
            p[Keys.ANIM_SPEED] = s.animationSpeed.name
            p[Keys.DIFFICULTY] = s.difficulty.name
            p[Keys.SHOW_HINTS] = s.showHints
            p[Keys.CINEMATIC_CAM] = s.cinematicCamera
            p[Keys.CAM_INTENSITY] = s.cameraIntensity
            p[Keys.AUTO_SINGLE] = s.autoPlaySingleLegalCard
            p[Keys.UI_SCALE] = s.uiScale
            p[Keys.COLOR_BLIND] = s.colorBlindMode
            p[Keys.SIMPLE_ANIMS] = s.simplifiedAnimations
            p[Keys.SUBTITLES] = s.subtitlesEnabled
            p[Keys.TARGET_SCORE] = s.defaultTargetScore
        }
    }

    suspend fun saveProfile(name: String, gender: Gender, outfit: OutfitStyle, personality: Personality) {
        context.hokmDataStore.edit { p ->
            p[Keys.PLAYER_NAME] = name.trim().ifBlank { "امیر" }
            p[Keys.PLAYER_GENDER] = gender.name
            p[Keys.PLAYER_OUTFIT] = outfit.name
            p[Keys.PLAYER_PERSONALITY] = personality.name
        }
    }

    suspend fun selectEnvironment(envId: String) {
        context.hokmDataStore.edit { it[Keys.ENV_ID] = envId }
    }

    suspend fun selectCardBack(cardBackId: String) {
        context.hokmDataStore.edit { it[Keys.CARD_BACK_ID] = cardBackId }
    }

    suspend fun toggleFavoriteCardBack(cardBackId: String) {
        context.hokmDataStore.edit { p ->
            val current = p[Keys.FAV_CARD_BACKS] ?: emptySet()
            p[Keys.FAV_CARD_BACKS] = if (cardBackId in current) current - cardBackId else current + cardBackId
        }
    }

    suspend fun recordTrumpSelection(suit: Suit) {
        context.hokmDataStore.edit { p ->
            val key = when (suit) {
                Suit.HEARTS -> Keys.TRUMP_HEARTS
                Suit.DIAMONDS -> Keys.TRUMP_DIAMONDS
                Suit.CLUBS -> Keys.TRUMP_CLUBS
                Suit.SPADES -> Keys.TRUMP_SPADES
            }
            p[key] = (p[key] ?: 0) + 1
        }
    }

    suspend fun recordTrickWon() {
        context.hokmDataStore.edit { p ->
            p[Keys.DAILY_TRICKS] = (p[Keys.DAILY_TRICKS] ?: 0) + 1
        }
    }

    suspend fun recordRoundWon(wasHakem: Boolean, isKot: Boolean) {
        context.hokmDataStore.edit { p ->
            p[Keys.ROUNDS_WON] = (p[Keys.ROUNDS_WON] ?: 0) + 1
            if (wasHakem) p[Keys.HAKEM_WINS] = (p[Keys.HAKEM_WINS] ?: 0) + 1
            if (isKot) p[Keys.KOT_WINS] = (p[Keys.KOT_WINS] ?: 0) + 1
            p[Keys.XP] = (p[Keys.XP] ?: 0) + if (isKot) 70 else 30
        }
    }

    suspend fun recordMatchCompleted(
        entry: MatchHistoryEntity,
        wonTournament: Boolean = false
    ) {
        matchHistoryDao.insert(entry)
        context.hokmDataStore.edit { p ->
            val played = (p[Keys.GAMES_PLAYED] ?: 0) + 1
            val won = (p[Keys.GAMES_WON] ?: 0) + (if (entry.playerWon) 1 else 0)
            val currStreak = if (entry.playerWon) (p[Keys.STREAK_CURR] ?: 0) + 1 else 0
            val bestStreak = maxOf(p[Keys.STREAK_BEST] ?: 0, currStreak)
            val kotTotal = (p[Keys.KOT_WINS] ?: 0)
            val tourneys = (p[Keys.TOURNAMENTS_WON] ?: 0) + (if (wonTournament) 1 else 0)

            var xpGain = if (entry.playerWon) 120 else 45
            if (entry.kotCount > 0) xpGain += entry.kotCount * 40
            if (wonTournament) xpGain += 250

            val ach = (p[Keys.ACHIEVEMENTS] ?: emptySet()).toMutableSet()
            if (played >= 1) ach.add("first_game")
            if (won >= 1) ach.add("first_win")
            if (kotTotal >= 1 || entry.kotCount > 0) ach.add("kot_master")
            if (bestStreak >= 3) ach.add("streak_3")
            if (won >= 5) ach.add("veteran_5")
            if (wonTournament) ach.add("champion")

            p[Keys.GAMES_PLAYED] = played
            p[Keys.GAMES_WON] = won
            p[Keys.STREAK_CURR] = currStreak
            p[Keys.STREAK_BEST] = bestStreak
            p[Keys.TOURNAMENTS_WON] = tourneys
            p[Keys.XP] = (p[Keys.XP] ?: 0) + xpGain
            p[Keys.ACHIEVEMENTS] = ach
            if (entry.playerWon) {
                p[Keys.DAILY_WINS] = (p[Keys.DAILY_WINS] ?: 0) + 1
            }
        }
    }

    companion object {
        fun buildAchievements(unlocked: Set<String>): List<AchievementItem> = listOf(
            AchievementItem("first_game", "اولین دورهمی", "یک مسابقه حکم را به پایان برسانید", 50, "first_game" in unlocked),
            AchievementItem("first_win", "نخستین پیروزی", "اولین بازی خود را ببرید", 80, "first_win" in unlocked),
            AchievementItem("kot_master", "استاد کُت", "حریف را ۷ بر ۰ شکست دهید", 120, "kot_master" in unlocked),
            AchievementItem("streak_3", "دور طلایی", "۳ بازی پیاپی برنده شوید", 150, "streak_3" in unlocked),
            AchievementItem("veteran_5", "پیشکسوت حکم‌خونه", "۵ مسابقه را با پیروزی به پایان برسانید", 200, "veteran_5" in unlocked),
            AchievementItem("champion", "قهرمان جام", "جام حذفی حکم‌خونه را فتح کنید", 300, "champion" in unlocked)
        )

        fun buildDailyChallenges(progress: PlayerProgress): List<DailyChallenge> = listOf(
            DailyChallenge("daily_win", "پیروزی روزانه", 2, progress.dailyWinsProgress.coerceAtMost(2), 100),
            DailyChallenge("daily_tricks", "کسب دست‌های بازی", 14, progress.dailyTricksProgress.coerceAtMost(14), 80),
            DailyChallenge("daily_kot", "ثبت یک کُت شیرین", 1, progress.kotWins.coerceAtMost(1), 120)
        )
    }
}
