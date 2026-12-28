package com.example.model

enum class GameMode(val title: String, val subtitle: String) {
    CLASSIC("بازی کلاسیک", "چهارنفره سنتی با قوانین اصیل حکم"),
    SINGLE_PLAYER("تک‌نفره سریع", "رقابت نفس‌گیر با سه حریف هوشمند"),
    LOCAL_MULTIPLAYER("دورهمی روی یک گوشی", "بازی نوبتی با دوستان روی یک دستگاه"),
    TOURNAMENT("جام حکم‌خونه", "مسابقه حذفی سه‌مرحله‌ای با جایزه ویژه"),
    PRACTICE("تمرین و آموزش", "همراه با راهنمای هوشمند و دلیل هر حرکت")
}

enum class Difficulty(val title: String, val description: String) {
    EASY("آسان", "مناسب شروع و یادگیری"),
    NORMAL("معمولی", "متعادل و هیجان‌انگیز"),
    EXPERT("حرفه‌ای", "استراتژیک، حافظه‌دار و چالشی")
}

enum class GamePhase {
    OPENING,
    HAKEM_SELECTION,
    DEALING_INITIAL_FIVE,
    TRUMP_SELECTION,
    DEALING_REMAINING_EIGHT,
    PLAYING,
    TRICK_RESOLVING,
    ROUND_RESULT,
    MATCH_RESULT,
    PASS_AND_PLAY_CURTAIN
}

enum class CameraFocus {
    STANDARD,
    PLAYER_HAND,
    TRUMP_REVEAL,
    WINNING_TRICK,
    FINAL_TRICK,
    VICTORY_ORBIT
}

data class HintSuggestion(
    val card: PlayingCard,
    val reason: String
)

data class RoundSummary(
    val winningTeam: Int,
    val team0Tricks: Int,
    val team1Tricks: Int,
    val pointsAwarded: Int,
    val isKot: Boolean,
    val isHakemKot: Boolean,
    val trumpSuit: Suit,
    val lastTrick: TrickRecord?
)

data class TournamentMatch(
    val roundTitle: String,
    val opponentNames: String,
    val playerWon: Boolean? = null,
    val scoreText: String = "در انتظار"
)

data class TournamentState(
    val active: Boolean = false,
    val currentStage: Int = 0, // 0: Quarter, 1: Semi, 2: Final
    val matches: List<TournamentMatch> = defaultMatches(),
    val champion: Boolean = false,
    val eliminated: Boolean = false
) {
    companion object {
        fun defaultMatches() = listOf(
            TournamentMatch("یک‌چهارم نهایی", "مهدی و الهام"),
            TournamentMatch("نیمه‌نهایی", "آرش و پریسا"),
            TournamentMatch("فینال جام حکم‌خونه", "سارا و نیما")
        )
    }
}

data class SeatState(
    val seat: PlayerSeat,
    val profile: CharacterProfile,
    val outfit: OutfitStyle,
    val hand: List<PlayingCard> = emptyList(),
    val reaction: AvatarReaction = AvatarReaction.IDLE,
    val isHuman: Boolean = false
)

data class GameTableState(
    val mode: GameMode = GameMode.CLASSIC,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val targetScore: Int = 7,
    val phase: GamePhase = GamePhase.OPENING,
    val cameraFocus: CameraFocus = CameraFocus.STANDARD,
    val hakem: PlayerSeat = PlayerSeat.SOUTH,
    val currentTurn: PlayerSeat = PlayerSeat.SOUTH,
    val trumpSuit: Suit? = null,
    val seats: Map<PlayerSeat, SeatState> = emptyMap(),
    val currentTrick: List<PlayedCard> = emptyList(),
    val completedTricks: List<TrickRecord> = emptyList(),
    val team0Tricks: Int = 0,
    val team1Tricks: Int = 0,
    val team0Score: Int = 0,
    val team1Score: Int = 0,
    val roundNumber: Int = 1,
    val lastWinner: PlayerSeat? = null,
    val winningTrickCard: PlayedCard? = null,
    val selectedCardId: String? = null,
    val illegalWarning: String? = null,
    val activeBubble: SpeechBubble? = null,
    val hint: HintSuggestion? = null,
    val roundSummary: RoundSummary? = null,
    val showReplayOverlay: Boolean = false,
    val replayingTrick: TrickRecord? = null,
    val nextHumanSeatForCurtain: PlayerSeat? = null,
    val kotCountThisMatch: Int = 0,
    val trumpSelectionHighlight: Suit? = null
) {
    val totalRemainingCards: Int
        get() = seats.values.sumOf { it.hand.size }

    val trickNumber: Int
        get() = completedTricks.size + 1

    val isHumanTurn: Boolean
        get() = seats[currentTurn]?.isHuman == true
}
