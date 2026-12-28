package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.PersianAudioEngine
import com.example.data.AppDatabase
import com.example.data.GameRepository
import com.example.data.MatchHistoryEntity
import com.example.engine.DialogueContext
import com.example.engine.DialogueEngine
import com.example.engine.HekmAi
import com.example.engine.HekmRules
import com.example.model.AppSettings
import com.example.model.AvatarReaction
import com.example.model.CameraFocus
import com.example.model.CardBackDesign
import com.example.model.CharacterProfile
import com.example.model.CharacterRoster
import com.example.model.DeckFactory
import com.example.model.Difficulty
import com.example.model.GameEnvironment
import com.example.model.GameMode
import com.example.model.GamePhase
import com.example.model.GameTableState
import com.example.model.Gender
import com.example.model.OutfitStyle
import com.example.model.Personality
import com.example.model.PlayedCard
import com.example.model.PlayerProgress
import com.example.model.PlayerSeat
import com.example.model.PlayingCard
import com.example.model.SeatState
import com.example.model.SpeechBubble
import com.example.model.Suit
import com.example.model.TournamentState
import com.example.model.TrickRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class AppScreen {
    MAIN_MENU,
    GAME_TABLE,
    CARD_COLLECTION,
    CHARACTER_SELECT,
    ENVIRONMENT_SELECT,
    TOURNAMENT,
    STATS,
    SETTINGS,
    ABOUT
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    val repository = GameRepository(application, database.matchHistoryDao())
    val audioEngine = PersianAudioEngine(application)

    val settings: StateFlow<AppSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val progress: StateFlow<PlayerProgress> = repository.progressFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlayerProgress())

    val matchHistory: StateFlow<List<MatchHistoryEntity>> = repository.matchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _screen = MutableStateFlow(AppScreen.MAIN_MENU)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _showMatchSetup = MutableStateFlow(false)
    val showMatchSetup: StateFlow<Boolean> = _showMatchSetup.asStateFlow()

    private val _setupMode = MutableStateFlow(GameMode.CLASSIC)
    val setupMode: StateFlow<GameMode> = _setupMode.asStateFlow()

    private val _tableState = MutableStateFlow(GameTableState())
    val tableState: StateFlow<GameTableState> = _tableState.asStateFlow()

    private val _tournament = MutableStateFlow(TournamentState())
    val tournament: StateFlow<TournamentState> = _tournament.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private var roundJob: Job? = null
    private var aiTurnJob: Job? = null
    private var bubbleJob: Job? = null
    private var ambientLifeJob: Job? = null
    private var remainingDeck: List<PlayingCard> = emptyList()

    init {
        viewModelScope.launch {
            settings.collect { s ->
                audioEngine.updateSettings(s.audio)
            }
        }
        startAmbientCharacterLife()
    }

    override fun onCleared() {
        super.onCleared()
        roundJob?.cancel()
        aiTurnJob?.cancel()
        ambientLifeJob?.cancel()
        audioEngine.release()
    }

    fun onAppResume() {
        audioEngine.startIfEnabled()
    }

    fun onAppPause() {
        audioEngine.pauseLoops()
    }

    fun navigateTo(target: AppScreen) {
        audioEngine.playUiClick()
        _screen.value = target
    }

    fun goBack() {
        audioEngine.playUiClick()
        when (_screen.value) {
            AppScreen.GAME_TABLE -> {
                stopGameLoops()
                _screen.value = if (_tournament.value.active) AppScreen.TOURNAMENT else AppScreen.MAIN_MENU
            }
            AppScreen.MAIN_MENU -> Unit
            else -> _screen.value = AppScreen.MAIN_MENU
        }
    }

    fun openMatchSetup(mode: GameMode) {
        audioEngine.playUiClick()
        _setupMode.value = mode
        _showMatchSetup.value = true
    }

    fun dismissMatchSetup() {
        _showMatchSetup.value = false
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(2500)
            if (_toastMessage.value == msg) _toastMessage.value = null
        }
    }

    // --- Settings & Customization ---

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val updated = transform(settings.value)
        viewModelScope.launch {
            repository.saveSettings(updated)
        }
    }

    fun saveCharacterProfile(name: String, gender: Gender, outfit: OutfitStyle, personality: Personality) {
        audioEngine.playUiClick()
        viewModelScope.launch {
            repository.saveProfile(name, gender, outfit, personality)
            showToast("شخصیت شما ذخیره شد")
        }
    }

    fun selectEnvironment(env: GameEnvironment) {
        audioEngine.playUiClick()
        if (env.unlockLevel > progress.value.level) {
            showToast("برای باز شدن به سطح ${env.unlockLevel} نیاز دارید")
            return
        }
        viewModelScope.launch {
            repository.selectEnvironment(env.id)
            updateSettings { it.copy(audio = it.audio.copy(playlist = env.defaultPlaylist)) }
            showToast("محیط «${env.title}» انتخاب شد")
        }
    }

    fun selectCardBack(design: CardBackDesign) {
        audioEngine.playCardSelect()
        if (design.unlockLevel > progress.value.level) {
            showToast("برای باز شدن به سطح ${design.unlockLevel} نیاز دارید")
            return
        }
        viewModelScope.launch {
            repository.selectCardBack(design.id)
            showToast("طرح ورق «${design.title}» فعال شد")
        }
    }

    fun toggleFavoriteCardBack(design: CardBackDesign) {
        audioEngine.playUiClick()
        viewModelScope.launch {
            repository.toggleFavoriteCardBack(design.id)
        }
    }

    // --- Tournament ---

    fun startNewTournament() {
        audioEngine.playUiClick()
        _tournament.value = TournamentState(active = true, currentStage = 0)
        _screen.value = AppScreen.TOURNAMENT
    }

    fun playTournamentStage() {
        val t = _tournament.value
        if (!t.active || t.champion || t.eliminated) return
        val stageDiff = when (t.currentStage) {
            0 -> Difficulty.EASY
            1 -> Difficulty.NORMAL
            else -> Difficulty.EXPERT
        }
        startMatch(mode = GameMode.TOURNAMENT, difficulty = stageDiff, targetScore = 3)
    }

    // --- Match Lifecycle ---

    fun startMatch(
        mode: GameMode,
        difficulty: Difficulty = settings.value.difficulty,
        targetScore: Int = settings.value.defaultTargetScore
    ) {
        _showMatchSetup.value = false
        stopGameLoops()

        val p = progress.value
        val humanProfile = CharacterProfile(
            id = "player",
            name = p.playerName,
            gender = p.playerGender,
            personality = p.playerPersonality,
            skinToneHex = 0xFFE0B48C,
            hairColorHex = 0xFF231811,
            defaultOutfit = p.playerOutfit
        )

        val opponentsPool = CharacterRoster.allCharacters.filter { it.name != p.playerName }.shuffled()
        val eastChar: CharacterProfile
        val northChar: CharacterProfile
        val westChar: CharacterProfile

        if (mode == GameMode.TOURNAMENT) {
            when (_tournament.value.currentStage) {
                0 -> {
                    eastChar = CharacterRoster.byId("mehdi")
                    northChar = CharacterRoster.byId("reza")
                    westChar = CharacterRoster.byId("elham")
                }
                1 -> {
                    eastChar = CharacterRoster.byId("arash")
                    northChar = CharacterRoster.byId("ali")
                    westChar = CharacterRoster.byId("parisa")
                }
                else -> {
                    eastChar = CharacterRoster.byId("sara")
                    northChar = CharacterRoster.byId("nazanin")
                    westChar = CharacterRoster.byId("nima")
                }
            }
        } else {
            eastChar = opponentsPool.getOrElse(0) { CharacterRoster.byId("ali") }
            northChar = opponentsPool.getOrElse(1) { CharacterRoster.byId("reza") }
            westChar = opponentsPool.getOrElse(2) { CharacterRoster.byId("sara") }
        }

        val seats = mapOf(
            PlayerSeat.SOUTH to SeatState(PlayerSeat.SOUTH, humanProfile, p.playerOutfit, isHuman = true),
            PlayerSeat.EAST to SeatState(PlayerSeat.EAST, eastChar, eastChar.defaultOutfit, isHuman = mode == GameMode.LOCAL_MULTIPLAYER),
            PlayerSeat.NORTH to SeatState(PlayerSeat.NORTH, northChar, northChar.defaultOutfit, isHuman = mode == GameMode.LOCAL_MULTIPLAYER),
            PlayerSeat.WEST to SeatState(PlayerSeat.WEST, westChar, westChar.defaultOutfit, isHuman = mode == GameMode.LOCAL_MULTIPLAYER)
        )

        val firstHakem = if (mode == GameMode.PRACTICE) PlayerSeat.SOUTH else PlayerSeat.entries.random()

        _tableState.value = GameTableState(
            mode = mode,
            difficulty = difficulty,
            targetScore = targetScore,
            phase = GamePhase.OPENING,
            cameraFocus = CameraFocus.STANDARD,
            hakem = firstHakem,
            currentTurn = firstHakem,
            seats = seats,
            roundNumber = 1
        )
        _screen.value = AppScreen.GAME_TABLE

        roundJob = viewModelScope.launch {
            val spd = animFactor()
            audioEngine.playCardShuffle()
            delay((550 * spd).toLong())
            showDialogue(PlayerSeat.NORTH, DialogueContext.GREETING, force = true)
            _tableState.update { it.copy(phase = GamePhase.HAKEM_SELECTION) }
            delay((850 * spd).toLong())
            beginRound(firstHakem)
        }
    }

    private suspend fun beginRound(hakem: PlayerSeat) {
        val spd = animFactor()
        remainingDeck = DeckFactory.createShuffledDeck()
        val emptySeats = _tableState.value.seats.mapValues { (_, seat) ->
            seat.copy(
                hand = emptyList(),
                reaction = if (seat.seat == hakem) AvatarReaction.PROUD_HAKEM else AvatarReaction.IDLE
            )
        }

        _tableState.update {
            it.copy(
                phase = GamePhase.DEALING_INITIAL_FIVE,
                cameraFocus = CameraFocus.STANDARD,
                hakem = hakem,
                currentTurn = hakem,
                trumpSuit = null,
                seats = emptySeats,
                currentTrick = emptyList(),
                completedTricks = emptyList(),
                team0Tricks = 0,
                team1Tricks = 0,
                lastWinner = null,
                winningTrickCard = null,
                selectedCardId = null,
                illegalWarning = null,
                hint = null,
                roundSummary = null,
                showReplayOverlay = false,
                trumpSelectionHighlight = null
            )
        }

        audioEngine.playCardShuffle()
        // Deal initial 5 cards starting from Hakem
        var seatOrder = listOf(hakem, hakem.next, hakem.next.next, hakem.next.next.next)
        var cursor = 0
        repeat(5) {
            for (seat in seatOrder) {
                val dealt = remainingDeck[cursor++]
                _tableState.update { state ->
                    val currentSeat = state.seats[seat] ?: return@update state
                    val sorted = HekmRules.sortHand(currentSeat.hand + dealt, null)
                    state.copy(seats = state.seats + (seat to currentSeat.copy(hand = sorted)))
                }
                audioEngine.playCardDeal()
                delay((55 * spd).toLong())
            }
        }
        remainingDeck = remainingDeck.drop(cursor)

        val hakemState = _tableState.value.seats[hakem] ?: return
        if (_tableState.value.mode == GameMode.LOCAL_MULTIPLAYER && hakem != PlayerSeat.SOUTH) {
            _tableState.update {
                it.copy(
                    phase = GamePhase.PASS_AND_PLAY_CURTAIN,
                    nextHumanSeatForCurtain = hakem
                )
            }
            return
        }

        _tableState.update {
            it.copy(
                phase = GamePhase.TRUMP_SELECTION,
                cameraFocus = if (settings.value.cinematicCamera) CameraFocus.TRUMP_REVEAL else CameraFocus.STANDARD
            )
        }

        if (!hakemState.isHuman) {
            delay((850 * spd).toLong())
            val chosen = HekmAi.chooseTrump(
                initialFive = hakemState.hand,
                personality = hakemState.profile.personality,
                difficulty = _tableState.value.difficulty
            )
            onTrumpSelected(chosen)
        }
    }

    fun onTrumpSelected(suit: Suit) {
        val state = _tableState.value
        if (state.phase != GamePhase.TRUMP_SELECTION && state.phase != GamePhase.PASS_AND_PLAY_CURTAIN) return

        viewModelScope.launch {
            val spd = animFactor()
            audioEngine.playTrumpDeclared()
            _tableState.update { it.copy(trumpSelectionHighlight = suit, trumpSuit = suit) }
            if (state.seats[state.hakem]?.isHuman == true) {
                repository.recordTrumpSelection(suit)
            }
            showDialogue(state.hakem, DialogueContext.DECLARED_TRUMP, force = true)
            delay((680 * spd).toLong())
            dealRemainingEight(suit)
        }
    }

    private suspend fun dealRemainingEight(trump: Suit) {
        val spd = animFactor()
        val hakem = _tableState.value.hakem
        val seatOrder = listOf(hakem, hakem.next, hakem.next.next, hakem.next.next.next)
        _tableState.update {
            it.copy(
                phase = GamePhase.DEALING_REMAINING_EIGHT,
                cameraFocus = CameraFocus.STANDARD,
                trumpSelectionHighlight = null
            )
        }

        var cursor = 0
        // Deal in 2 authentic waves of 4
        repeat(2) {
            for (seat in seatOrder) {
                val batch = remainingDeck.subList(cursor, (cursor + 4).coerceAtMost(remainingDeck.size))
                cursor += batch.size
                _tableState.update { s ->
                    val seatObj = s.seats[seat] ?: return@update s
                    val newHand = HekmRules.sortHand(seatObj.hand + batch, trump)
                    s.copy(seats = s.seats + (seat to seatObj.copy(hand = newHand)))
                }
                audioEngine.playCardDeal()
                delay((115 * spd).toLong())
            }
        }
        remainingDeck = emptyList()

        _tableState.update {
            it.copy(
                phase = GamePhase.PLAYING,
                currentTurn = hakem,
                cameraFocus = if (settings.value.cinematicCamera) CameraFocus.PLAYER_HAND else CameraFocus.STANDARD
            )
        }
        advanceTurnIfNeeded()
    }

    fun confirmPassAndPlayReady() {
        audioEngine.playUiClick()
        val targetSeat = _tableState.value.nextHumanSeatForCurtain ?: _tableState.value.currentTurn
        val nextPhase = if (_tableState.value.trumpSuit == null) GamePhase.TRUMP_SELECTION else GamePhase.PLAYING
        _tableState.update {
            it.copy(
                phase = nextPhase,
                currentTurn = targetSeat,
                nextHumanSeatForCurtain = null
            )
        }
        if (nextPhase == GamePhase.PLAYING) {
            updatePracticeHint()
        }
    }

    fun onHumanCardClicked(card: PlayingCard) {
        val state = _tableState.value
        if (state.phase != GamePhase.PLAYING) return
        val seat = state.seats[state.currentTurn] ?: return
        if (!seat.isHuman) return

        val isLegal = HekmRules.isMoveLegal(card, seat.hand, state.currentTrick)
        if (!isLegal) {
            val leadSuit = state.currentTrick.firstOrNull()?.card?.suit
            audioEngine.playIllegalBuzz()
            _tableState.update {
                it.copy(illegalWarning = "باید خال زمینه (${leadSuit?.persianName ?: ""}) را بازی کنید!")
            }
            viewModelScope.launch {
                delay(1800)
                _tableState.update { it.copy(illegalWarning = null) }
            }
            return
        }

        audioEngine.playCardSelect()
        playCard(state.currentTurn, card)
    }

    fun toggleHint() {
        audioEngine.playUiClick()
        val state = _tableState.value
        if (state.hint != null) {
            _tableState.update { it.copy(hint = null) }
        } else {
            computeAndSetHint()
        }
    }

    private fun updatePracticeHint() {
        val state = _tableState.value
        if (state.phase == GamePhase.PLAYING && state.isHumanTurn &&
            (state.mode == GameMode.PRACTICE || settings.value.showHints && state.mode == GameMode.PRACTICE)
        ) {
            computeAndSetHint()
        }
    }

    private fun computeAndSetHint() {
        val state = _tableState.value
        val trump = state.trumpSuit ?: return
        val seat = state.seats[state.currentTurn] ?: return
        if (!seat.isHuman || state.phase != GamePhase.PLAYING) return
        val suggestion = HekmAi.suggestHint(
            seat = seat.seat,
            hand = seat.hand,
            currentTrick = state.currentTrick,
            completedTricks = state.completedTricks,
            trumpSuit = trump
        )
        _tableState.update { it.copy(hint = suggestion) }
    }

    private fun playCard(seat: PlayerSeat, card: PlayingCard) {
        val state = _tableState.value
        val seatState = state.seats[seat] ?: return
        val trump = state.trumpSuit ?: return
        val leadSuit = state.currentTrick.firstOrNull()?.card?.suit

        val updatedHand = seatState.hand - card
        val updatedTrick = state.currentTrick + PlayedCard(seat, card)
        val isRuff = leadSuit != null && leadSuit != trump && card.suit == trump

        audioEngine.playCardPlace()
        _tableState.update { s ->
            s.copy(
                seats = s.seats + (seat to seatState.copy(hand = updatedHand, reaction = AvatarReaction.IDLE)),
                currentTrick = updatedTrick,
                selectedCardId = null,
                illegalWarning = null,
                hint = null
            )
        }

        if (isRuff && updatedTrick.size > 1) {
            showDialogue(seat, DialogueContext.RUFF_PLAYED, force = false)
        }

        if (updatedTrick.size == 4) {
            resolveTrick(updatedTrick, trump)
        } else {
            val nextSeat = seat.next
            _tableState.update { it.copy(currentTurn = nextSeat) }
            advanceTurnIfNeeded()
        }
    }

    private fun advanceTurnIfNeeded() {
        val state = _tableState.value
        if (state.phase != GamePhase.PLAYING) return
        val seat = state.seats[state.currentTurn] ?: return

        if (seat.isHuman) {
            if (state.mode == GameMode.LOCAL_MULTIPLAYER && state.currentTrick.isNotEmpty()) {
                _tableState.update {
                    it.copy(
                        phase = GamePhase.PASS_AND_PLAY_CURTAIN,
                        nextHumanSeatForCurtain = seat.seat
                    )
                }
                return
            }
            val legal = HekmRules.legalCards(seat.hand, state.currentTrick)
            if (settings.value.autoPlaySingleLegalCard && legal.size == 1 && state.mode != GameMode.PRACTICE) {
                aiTurnJob?.cancel()
                aiTurnJob = viewModelScope.launch {
                    delay((380 * animFactor()).toLong())
                    playCard(seat.seat, legal.first())
                }
                return
            }
            updatePracticeHint()
            return
        }

        // AI Turn
        aiTurnJob?.cancel()
        aiTurnJob = viewModelScope.launch {
            val spd = animFactor()
            _tableState.update { s ->
                val obj = s.seats[seat.seat] ?: return@update s
                s.copy(seats = s.seats + (seat.seat to obj.copy(reaction = AvatarReaction.THINKING)))
            }
            delay((Random.nextLong(520L, 920L) * spd).toLong())
            val curr = _tableState.value
            val trump = curr.trumpSuit ?: return@launch
            val chosen = HekmAi.chooseCard(
                seat = seat.seat,
                hand = curr.seats[seat.seat]?.hand ?: return@launch,
                currentTrick = curr.currentTrick,
                completedTricks = curr.completedTricks,
                trumpSuit = trump,
                difficulty = curr.difficulty,
                personality = seat.profile.personality
            )
            playCard(seat.seat, chosen)
        }
    }

    private fun resolveTrick(plays: List<PlayedCard>, trump: Suit) {
        val (winnerPlay, wasTrumpWin) = HekmRules.determineTrickWinner(plays, trump)
        val winnerSeat = winnerPlay.seat
        val record = TrickRecord(
            number = _tableState.value.completedTricks.size + 1,
            leadSeat = plays.first().seat,
            plays = plays,
            winner = winnerSeat,
            wasTrumpWin = wasTrumpWin
        )
        val isFinalImportant = (_tableState.value.team0Tricks == 6 || _tableState.value.team1Tricks == 6)

        aiTurnJob = viewModelScope.launch {
            val spd = animFactor()
            _tableState.update { s ->
                val updatedSeats = s.seats.mapValues { (seat, obj) ->
                    val react = when {
                        seat == winnerSeat -> AvatarReaction.CELEBRATING
                        seat.teamIndex == winnerSeat.teamIndex -> AvatarReaction.HAPPY
                        else -> AvatarReaction.DISAPPOINTED
                    }
                    obj.copy(reaction = react)
                }
                s.copy(
                    phase = GamePhase.TRICK_RESOLVING,
                    winningTrickCard = winnerPlay,
                    lastWinner = winnerSeat,
                    seats = updatedSeats,
                    cameraFocus = when {
                        !settings.value.cinematicCamera -> CameraFocus.STANDARD
                        isFinalImportant -> CameraFocus.FINAL_TRICK
                        else -> CameraFocus.WINNING_TRICK
                    }
                )
            }

            if (winnerSeat.teamIndex == 0) {
                repository.recordTrickWon()
                showDialogue(
                    winnerSeat,
                    if (isFinalImportant || wasTrumpWin) DialogueContext.WON_IMPORTANT_TRICK else DialogueContext.WON_TRICK
                )
            } else {
                showDialogue(winnerSeat, DialogueContext.LOST_TRICK)
            }

            delay(((if (isFinalImportant) 1400L else 1020L) * spd).toLong())
            audioEngine.playTrickCollect()

            val nextTeam0Tricks = _tableState.value.team0Tricks + if (winnerSeat.teamIndex == 0) 1 else 0
            val nextTeam1Tricks = _tableState.value.team1Tricks + if (winnerSeat.teamIndex == 1) 1 else 0
            val allCompleted = _tableState.value.completedTricks + record

            _tableState.update {
                it.copy(
                    completedTricks = allCompleted,
                    team0Tricks = nextTeam0Tricks,
                    team1Tricks = nextTeam1Tricks,
                    currentTrick = emptyList(),
                    winningTrickCard = null,
                    cameraFocus = CameraFocus.STANDARD
                )
            }

            val roundSummary = HekmRules.evaluateRoundEnd(
                team0Tricks = nextTeam0Tricks,
                team1Tricks = nextTeam1Tricks,
                hakem = _tableState.value.hakem,
                trumpSuit = trump,
                lastTrick = record
            )

            if (roundSummary != null) {
                handleRoundEnded(roundSummary)
            } else {
                _tableState.update {
                    it.copy(
                        phase = GamePhase.PLAYING,
                        currentTurn = winnerSeat
                    )
                }
                advanceTurnIfNeeded()
            }
        }
    }

    private suspend fun handleRoundEnded(summary: com.example.model.RoundSummary) {
        val state = _tableState.value
        val newScore0 = state.team0Score + if (summary.winningTeam == 0) summary.pointsAwarded else 0
        val newScore1 = state.team1Score + if (summary.winningTeam == 1) summary.pointsAwarded else 0
        val newKotCount = state.kotCountThisMatch + if (summary.winningTeam == 0 && summary.isKot) 1 else 0

        if (summary.winningTeam == 0) {
            audioEngine.playWinFanfare(isKot = summary.isKot)
            repository.recordRoundWon(
                wasHakem = state.hakem.teamIndex == 0,
                isKot = summary.isKot
            )
            showDialogue(
                PlayerSeat.NORTH,
                if (summary.isKot) DialogueContext.KOT_WON else DialogueContext.ROUND_WON,
                force = true
            )
        } else {
            audioEngine.playLoseCue()
            showDialogue(PlayerSeat.NORTH, DialogueContext.ROUND_LOST, force = true)
        }

        val matchFinished = newScore0 >= state.targetScore || newScore1 >= state.targetScore
        _tableState.update {
            it.copy(
                team0Score = newScore0,
                team1Score = newScore1,
                kotCountThisMatch = newKotCount,
                roundSummary = summary,
                phase = if (matchFinished) GamePhase.MATCH_RESULT else GamePhase.ROUND_RESULT,
                cameraFocus = if (matchFinished && settings.value.cinematicCamera) CameraFocus.VICTORY_ORBIT else CameraFocus.STANDARD
            )
        }

        if (matchFinished) {
            val playerWon = newScore0 >= state.targetScore
            val env = GameEnvironment.byId(progress.value.selectedEnvironmentId)
            val partnerName = state.seats[PlayerSeat.NORTH]?.profile?.name ?: "یار"

            var wonTourney = false
            if (state.mode == GameMode.TOURNAMENT && _tournament.value.active) {
                val t = _tournament.value
                val updatedMatches = t.matches.toMutableList()
                val matchScoreText = "${newScore0} - ${newScore1}"
                updatedMatches[t.currentStage] = updatedMatches[t.currentStage].copy(
                    playerWon = playerWon,
                    scoreText = matchScoreText
                )
                if (playerWon) {
                    if (t.currentStage >= 2) {
                        wonTourney = true
                        _tournament.value = t.copy(matches = updatedMatches, champion = true)
                    } else {
                        _tournament.value = t.copy(matches = updatedMatches, currentStage = t.currentStage + 1)
                    }
                } else {
                    _tournament.value = t.copy(matches = updatedMatches, eliminated = true)
                }
            }

            repository.recordMatchCompleted(
                entry = MatchHistoryEntity(
                    modeTitle = state.mode.title,
                    difficultyTitle = state.difficulty.title,
                    playerScore = newScore0,
                    opponentScore = newScore1,
                    playerWon = playerWon,
                    kotCount = newKotCount,
                    environmentTitle = env.title,
                    partnerName = partnerName
                ),
                wonTournament = wonTourney
            )
        }
    }

    fun startNextRound() {
        val state = _tableState.value
        val summary = state.roundSummary ?: return
        audioEngine.playUiClick()
        val nextHakem = HekmRules.nextHakem(state.hakem, summary.winningTeam)
        _tableState.update { it.copy(roundNumber = it.roundNumber + 1) }
        roundJob?.cancel()
        roundJob = viewModelScope.launch {
            beginRound(nextHakem)
        }
    }

    fun toggleFinalTrickReplay() {
        audioEngine.playUiClick()
        _tableState.update { s ->
            val show = !s.showReplayOverlay
            s.copy(
                showReplayOverlay = show,
                replayingTrick = if (show) s.roundSummary?.lastTrick else null
            )
        }
    }

    fun rematch() {
        val state = _tableState.value
        if (state.mode == GameMode.TOURNAMENT && _tournament.value.active) {
            _screen.value = AppScreen.TOURNAMENT
        } else {
            startMatch(state.mode, state.difficulty, state.targetScore)
        }
    }

    private fun showDialogue(seat: PlayerSeat, context: DialogueContext, force: Boolean = false) {
        val seatObj = _tableState.value.seats[seat] ?: return
        val line = DialogueEngine.pickLine(context, seatObj.profile.personality, force) ?: return
        bubbleJob?.cancel()
        _tableState.update { it.copy(activeBubble = SpeechBubble(seat, line)) }
        audioEngine.speakPersian(line)
        bubbleJob = viewModelScope.launch {
            delay(2900)
            _tableState.update { s ->
                if (s.activeBubble?.text == line) s.copy(activeBubble = null) else s
            }
        }
    }

    private fun startAmbientCharacterLife() {
        ambientLifeJob?.cancel()
        ambientLifeJob = viewModelScope.launch {
            while (true) {
                delay(Random.nextLong(5200L, 9500L))
                if (_screen.value != AppScreen.GAME_TABLE) continue
                val s = _tableState.value
                if (s.phase != GamePhase.PLAYING) continue
                val aiSeats = s.seats.values.filter { !it.isHuman && it.seat != s.currentTurn }
                if (aiSeats.isEmpty()) continue
                val chosen = aiSeats.random()
                val lifeAction = listOf(
                    AvatarReaction.DRINKING_TEA,
                    AvatarReaction.EATING_PISTACHIO,
                    AvatarReaction.LOOKING_PARTNER
                ).random()
                if (lifeAction == AvatarReaction.DRINKING_TEA) {
                    audioEngine.playTeaSipCue()
                }
                _tableState.update { curr ->
                    val seatObj = curr.seats[chosen.seat] ?: return@update curr
                    curr.copy(seats = curr.seats + (chosen.seat to seatObj.copy(reaction = lifeAction)))
                }
                delay(2400)
                _tableState.update { curr ->
                    val seatObj = curr.seats[chosen.seat] ?: return@update curr
                    if (seatObj.reaction == lifeAction) {
                        curr.copy(seats = curr.seats + (chosen.seat to seatObj.copy(reaction = AvatarReaction.IDLE)))
                    } else curr
                }
            }
        }
    }

    private fun animFactor(): Float {
        return if (settings.value.simplifiedAnimations) 0.55f else settings.value.animationSpeed.factor
    }

    private fun stopGameLoops() {
        roundJob?.cancel()
        aiTurnJob?.cancel()
        bubbleJob?.cancel()
    }
}
