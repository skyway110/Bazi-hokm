package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.engine.HekmRules
import com.example.model.AppSettings
import com.example.model.CameraFocus
import com.example.model.CardBackDesign
import com.example.model.GameEnvironment
import com.example.model.GamePhase
import com.example.model.GameTableState
import com.example.model.PlayerProgress
import com.example.model.PlayerSeat
import com.example.model.PlayingCard
import com.example.ui.components.CharacterSpeechBubble
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.LivingCardTableSurface
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.PlayerSeatBadge
import com.example.ui.components.PlayingCardBack
import com.example.ui.components.PlayingCardFront
import com.example.ui.components.TrumpSelectionOverlay
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisSurface
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TurquoiseAccent
import kotlin.math.roundToInt

@Composable
fun GameTableScreen(
    state: GameTableState,
    progress: PlayerProgress,
    settings: AppSettings,
    onCardPlay: (PlayingCard) -> Unit,
    onTrumpSelected: (com.example.model.Suit) -> Unit,
    onRequestHint: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleCinematicCamera: () -> Unit,
    onPassAndPlayReady: () -> Unit,
    onNextRound: () -> Unit,
    onRematch: () -> Unit,
    onToggleReplay: () -> Unit,
    onExitTable: () -> Unit
) {
    BackHandler { onExitTable() }

    val env = GameEnvironment.byId(progress.selectedEnvironmentId)
    val cardBack = CardBackDesign.byId(progress.selectedCardBackId)

    // Cinematic camera scale driven by gameplay events!
    val camScaleTarget = if (settings.cinematicCamera && !settings.simplifiedAnimations) {
        val intensity = settings.cameraIntensity.coerceIn(0f, 1f)
        when (state.cameraFocus) {
            CameraFocus.TRUMP_REVEAL -> 1f + 0.055f * intensity
            CameraFocus.WINNING_TRICK -> 1f + 0.04f * intensity
            CameraFocus.FINAL_TRICK -> 1f + 0.075f * intensity
            CameraFocus.VICTORY_ORBIT -> 1f + 0.05f * intensity
            else -> 1f
        }
    } else 1f
    val cameraScale by animateFloatAsState(
        targetValue = camScaleTarget,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 200f),
        label = "cameraScale"
    )

    val activeHumanSeat = if (state.mode == com.example.model.GameMode.LOCAL_MULTIPLAYER && state.isHumanTurn) {
        state.currentTurn
    } else PlayerSeat.SOUTH

    val northSeat = state.seats[PlayerSeat.NORTH]
    val eastSeat = state.seats[PlayerSeat.EAST]
    val westSeat = state.seats[PlayerSeat.WEST]
    val southSeat = state.seats[activeHumanSeat]

    val legalCards = remember(southSeat?.hand, state.currentTrick, state.currentTurn, state.phase) {
        if (state.phase == GamePhase.PLAYING && state.isHumanTurn && southSeat != null) {
            HekmRules.legalCards(southSeat.hand, state.currentTrick).toSet()
        } else emptySet()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(
            environment = env,
            darkenAlpha = 0.42f,
            animateAmbience = !settings.simplifiedAnimations
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top HUD bar: exit, scoreboard, trump medallion, tricks, audio/camera/hint controls
            GameTopHud(
                state = state,
                settings = settings,
                onExit = onExitTable,
                onToggleMute = onToggleMute,
                onToggleCinematicCamera = onToggleCinematicCamera,
                onHint = onRequestHint
            )

            // Center Living Card Table Arena (with cinematic scale)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = cameraScale
                        scaleY = cameraScale
                    }
                    .padding(horizontal = 6.dp)
            ) {
                val arenaW = maxWidth
                val arenaH = maxHeight

                // Wooden Persian card table with tea glass & pistachio bowl
                LivingCardTableSurface(
                    environment = env,
                    animateAmbience = !settings.simplifiedAnimations,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp)
                )

                // NORTH (Partner) Seat
                if (northSeat != null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerSeatBadge(
                            profile = northSeat.profile,
                            outfit = northSeat.outfit,
                            cardsCount = northSeat.hand.size,
                            reaction = northSeat.reaction,
                            isActiveTurn = state.currentTurn == PlayerSeat.NORTH && state.phase == GamePhase.PLAYING,
                            isHakem = state.hakem == PlayerSeat.NORTH,
                            isPartner = true,
                            compact = true,
                            animate = !settings.simplifiedAnimations
                        )
                        if (state.phase != GamePhase.OPENING && northSeat.hand.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))
                            MiniBackFan(
                                design = cardBack,
                                count = northSeat.hand.size.coerceAtMost(7),
                                horizontal = true
                            )
                        }
                    }
                }

                // EAST (Right) Seat — pinned physically on Right side (absolute LTR box for authentic seating)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (westSeat != null) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                PlayerSeatBadge(
                                    profile = westSeat.profile,
                                    outfit = westSeat.outfit,
                                    cardsCount = westSeat.hand.size,
                                    reaction = westSeat.reaction,
                                    isActiveTurn = state.currentTurn == PlayerSeat.WEST && state.phase == GamePhase.PLAYING,
                                    isHakem = state.hakem == PlayerSeat.WEST,
                                    isPartner = false,
                                    compact = true,
                                    animate = !settings.simplifiedAnimations
                                )
                            }
                        }

                        if (eastSeat != null) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                PlayerSeatBadge(
                                    profile = eastSeat.profile,
                                    outfit = eastSeat.outfit,
                                    cardsCount = eastSeat.hand.size,
                                    reaction = eastSeat.reaction,
                                    isActiveTurn = state.currentTurn == PlayerSeat.EAST && state.phase == GamePhase.PLAYING,
                                    isHakem = state.hakem == PlayerSeat.EAST,
                                    isPartner = false,
                                    compact = true,
                                    animate = !settings.simplifiedAnimations
                                )
                            }
                        }

                        // CENTER TRICK PILE (4 played cards around center)
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = (arenaW * 0.64f).coerceIn(215.dp, 286.dp), height = (arenaH * 0.58f).coerceIn(185.dp, 270.dp))
                        ) {
                            val activePlays = if (state.showReplayOverlay && state.replayingTrick != null) {
                                state.replayingTrick.plays
                            } else state.currentTrick

                            activePlays.forEach { played ->
                                val isWinnerHighlight = state.winningTrickCard == played ||
                                    (state.showReplayOverlay && state.replayingTrick?.winner == played.seat)
                                val offsetX = when (played.seat) {
                                    PlayerSeat.WEST -> (-60).dp
                                    PlayerSeat.EAST -> 60.dp
                                    else -> 0.dp
                                }
                                val offsetY = when (played.seat) {
                                    PlayerSeat.NORTH -> (-54).dp
                                    PlayerSeat.SOUTH -> 54.dp
                                    else -> 0.dp
                                }
                                val rot = when (played.seat) {
                                    PlayerSeat.WEST -> -9f
                                    PlayerSeat.EAST -> 9f
                                    PlayerSeat.NORTH -> 3f
                                    PlayerSeat.SOUTH -> -2f
                                }
                                val cardScale by animateFloatAsState(
                                    targetValue = if (isWinnerHighlight) 1.14f else 1f,
                                    animationSpec = spring(dampingRatio = 0.58f),
                                    label = "trickWinner"
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .offset(x = offsetX, y = offsetY)
                                        .scale(cardScale)
                                        .zIndex(if (isWinnerHighlight) 4f else 1f)
                                        .graphicsLayer { rotationZ = rot }
                                ) {
                                    PlayingCardFront(
                                        card = played.card,
                                        width = 68.dp,
                                        height = 100.dp,
                                        isTrump = played.card.suit == state.trumpSuit,
                                        isSelected = isWinnerHighlight,
                                        colorBlindMode = settings.colorBlindMode
                                    )
                                }
                            }

                            // Center phase banner when table has no trick cards yet
                            if (activePlays.isEmpty() && state.phase == GamePhase.OPENING) {
                                Surface(
                                    modifier = Modifier.align(Alignment.Center),
                                    shape = RoundedCornerShape(14.dp),
                                    color = LapisDeep.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, GoldPrimary)
                                ) {
                                    Text(
                                        text = "بُر زدن ورق‌ها...",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            } else if (activePlays.isEmpty() && state.phase == GamePhase.HAKEM_SELECTION) {
                                Surface(
                                    modifier = Modifier.align(Alignment.Center),
                                    shape = RoundedCornerShape(14.dp),
                                    color = LapisDeep.copy(alpha = 0.90f),
                                    border = BorderStroke(1.2.dp, GoldBright)
                                ) {
                                    Text(
                                        text = "حاکم اول: ${state.seats[state.hakem]?.profile?.name ?: ""}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GoldBright,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Contextual Speech Bubble
                val bubble = state.activeBubble
                if (bubble != null && settings.subtitlesEnabled) {
                    val bubbleAlign = when (bubble.seat) {
                        PlayerSeat.NORTH -> Alignment.TopCenter
                        PlayerSeat.EAST -> Alignment.CenterEnd
                        PlayerSeat.WEST -> Alignment.CenterStart
                        PlayerSeat.SOUTH -> Alignment.BottomCenter
                    }
                    val bubblePad = when (bubble.seat) {
                        PlayerSeat.NORTH -> Modifier.padding(top = 84.dp)
                        PlayerSeat.EAST -> Modifier.padding(end = 68.dp, bottom = 52.dp)
                        PlayerSeat.WEST -> Modifier.padding(start = 68.dp, bottom = 52.dp)
                        PlayerSeat.SOUTH -> Modifier.padding(bottom = 12.dp)
                    }
                    CharacterSpeechBubble(
                        visible = true,
                        text = bubble.text,
                        modifier = Modifier
                            .align(bubbleAlign)
                            .then(bubblePad)
                            .zIndex(8f)
                    )
                }

                // Trump Selection Overlay
                if (state.phase == GamePhase.TRUMP_SELECTION) {
                    TrumpSelectionOverlay(
                        hakemName = state.seats[state.hakem]?.profile?.name ?: "",
                        isHumanChoosing = state.seats[state.hakem]?.isHuman == true,
                        highlightedSuit = state.trumpSelectionHighlight,
                        onSelectSuit = onTrumpSelected,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .zIndex(10f)
                    )
                }

                // Pass & Play Privacy Curtain (Local Multiplayer)
                if (state.phase == GamePhase.PASS_AND_PLAY_CURTAIN) {
                    val nextName = state.seats[state.nextHumanSeatForCurtain ?: state.currentTurn]?.profile?.name ?: ""
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(LapisDeep.copy(alpha = 0.94f))
                            .zIndex(12f),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassPanel(borderColor = GoldBright) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "نوبت $nextName",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = GoldBright
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "گوشی را به $nextName بدهید و آماده شوید",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = IvoryPaper
                                )
                                Spacer(Modifier.height(14.dp))
                                OrnateGoldButton(
                                    text = "آماده‌ام، نمایش ورق‌ها",
                                    onClick = onPassAndPlayReady,
                                    testTag = "pass_and_play_ready_button"
                                )
                            }
                        }
                    }
                }
            }

            // Hint or Illegal Warning banner
            AnimatedVisibility(
                visible = state.illegalWarning != null || state.hint != null,
                enter = fadeIn(tween(180)) + scaleIn(tween(180)),
                exit = fadeOut(tween(180))
            ) {
                val isError = state.illegalWarning != null
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isError) RubyCrimson.copy(alpha = 0.92f) else LapisSurface.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, if (isError) IvoryPaper.copy(alpha = 0.5f) else TurquoiseAccent)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!isError) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = state.illegalWarning ?: state.hint?.reason.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryPaper,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Bottom Player Turn Pill + Hand Fan (supports tap AND upward drag-and-drop!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(LapisDeep.copy(alpha = 0.72f))
                    .padding(top = 6.dp, bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            state.phase == GamePhase.TRUMP_SELECTION && state.isHumanTurn -> "نوبت شما: حکم را انتخاب کنید"
                            state.phase == GamePhase.PLAYING && state.isHumanTurn -> "نوبت شماست — یک ورق بکشید یا لمس کنید"
                            state.phase == GamePhase.PLAYING -> "نوبت ${state.seats[state.currentTurn]?.profile?.name ?: ""}..."
                            state.phase == GamePhase.DEALING_INITIAL_FIVE || state.phase == GamePhase.DEALING_REMAINING_EIGHT -> "در حال پخش ورق..."
                            else -> "دور ${state.roundNumber.toPersianDigits()} • دست ${state.trickNumber.toPersianDigits()}"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (state.isHumanTurn && state.phase == GamePhase.PLAYING) GoldBright else IvoryPaper.copy(alpha = 0.85f)
                    )
                    Text(
                        text = "باقی‌مانده: ${state.totalRemainingCards.toPersianDigits()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryPaper.copy(alpha = 0.65f)
                    )
                }

                Spacer(Modifier.height(6.dp))

                PlayerHandFan(
                    hand = southSeat?.hand.orEmpty(),
                    trumpSuit = state.trumpSuit,
                    legalCards = legalCards,
                    hintCard = state.hint?.card,
                    isPlayablePhase = state.phase == GamePhase.PLAYING && state.isHumanTurn,
                    colorBlindMode = settings.colorBlindMode,
                    onPlayCard = onCardPlay
                )
            }
        }

        // Round / Match Result Overlays
        if (state.phase == GamePhase.ROUND_RESULT || state.phase == GamePhase.MATCH_RESULT) {
            MatchResultOverlay(
                state = state,
                onNextRound = onNextRound,
                onRematch = onRematch,
                onToggleReplay = onToggleReplay,
                onExitToMenu = onExitTable
            )
        }
    }
}

@Composable
private fun GameTopHud(
    state: GameTableState,
    settings: AppSettings,
    onExit: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleCinematicCamera: () -> Unit,
    onHint: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = LapisDeep.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onExit, modifier = Modifier.testTag("game_exit_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "خروج از بازی",
                    tint = GoldBright,
                    modifier = Modifier.size(21.dp)
                )
            }

            // Scoreboard pill (ما vs حریف)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ما: ${state.team0Score.toPersianDigits()} (${state.team0Tricks.toPersianDigits()})",
                        style = MaterialTheme.typography.labelLarge,
                        color = TurquoiseAccent
                    )
                    Text(text = "•", color = GoldPrimary)
                    Text(
                        text = "حریف: ${state.team1Score.toPersianDigits()} (${state.team1Tricks.toPersianDigits()})",
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryPaper
                    )
                }
                Text(
                    text = "امتیاز هدف: ${state.targetScore.toPersianDigits()} | ${state.difficulty.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = IvoryPaper.copy(alpha = 0.68f)
                )
            }

            // Active Trump Suit emblem
            if (state.trumpSuit != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = IvoryPaper,
                    border = BorderStroke(1.4.dp, GoldBright),
                    modifier = Modifier.padding(end = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.trumpSuit.symbol,
                            fontSize = 18.sp,
                            color = if (state.trumpSuit.isRed) CardSuitRed else CardSuitBlack
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = state.trumpSuit.persianName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = LapisDeep
                        )
                    }
                }
            }

            // Hint button
            IconButton(
                onClick = onHint,
                modifier = Modifier.testTag("game_hint_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "راهنما",
                    tint = if (state.hint != null) GoldBright else IvoryPaper.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Camera toggle
            IconButton(
                onClick = onToggleCinematicCamera,
                modifier = Modifier.testTag("game_camera_button")
            ) {
                Icon(
                    imageVector = if (settings.cinematicCamera) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    contentDescription = "دوربین سینمایی",
                    tint = if (settings.cinematicCamera) GoldBright else IvoryPaper.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }

            // Quick mute
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("game_mute_button")
            ) {
                Icon(
                    imageVector = if (settings.audio.masterMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                    contentDescription = "صدا",
                    tint = if (settings.audio.masterMuted) IvoryPaper.copy(alpha = 0.5f) else GoldBright,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniBackFan(
    design: CardBackDesign,
    count: Int,
    horizontal: Boolean
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .width(if (horizontal) (24 + count * 12).dp else 28.dp)
                .height(34.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            repeat(count) { i ->
                PlayingCardBack(
                    design = design,
                    width = 22.dp,
                    height = 32.dp,
                    modifier = Modifier.offset(x = (i * 12).dp)
                )
            }
        }
    }
}

@Composable
private fun PlayerHandFan(
    hand: List<PlayingCard>,
    trumpSuit: com.example.model.Suit?,
    legalCards: Set<PlayingCard>,
    hintCard: PlayingCard?,
    isPlayablePhase: Boolean,
    colorBlindMode: Boolean,
    onPlayCard: (PlayingCard) -> Unit
) {
    if (hand.isEmpty()) {
        Box(modifier = Modifier.height(106.dp))
        return
    }

    // Use LTR layout for crisp left-to-right overlapping playing card fan
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            val cardW = 70.dp
            val cardH = 104.dp
            val count = hand.size
            val availW = (maxWidth - cardW).coerceAtLeast(10.dp)
            val step = if (count <= 1) 0.dp else (availW / (count - 1)).coerceAtMost(46.dp)
            val totalSpan = step * (count - 1) + cardW

            Box(
                modifier = Modifier
                    .width(totalSpan)
                    .height(126.dp)
            ) {
                hand.forEachIndexed { idx, card ->
                    val isLegal = !isPlayablePhase || card in legalCards
                    val isHinted = card == hintCard
                    var dragY by remember(card.id) { mutableFloatStateOf(0f) }
                    var isDragging by remember(card.id) { mutableStateOf(false) }

                    val centerOffset = (idx - (count - 1) / 2f)
                    val archDrop = (centerOffset * centerOffset * 0.65f).dp
                    val tiltDeg = centerOffset * 1.15f
                    val baseY = if (isHinted) (-14).dp else if (isLegal && isPlayablePhase) (-4).dp else 6.dp

                    Box(
                        modifier = Modifier
                            .offset(x = step * idx, y = baseY + archDrop)
                            .offset { IntOffset(0, dragY.roundToInt()) }
                            .zIndex(if (isDragging) 30f else if (isHinted) 20f else idx.toFloat())
                            .graphicsLayer { rotationZ = if (isDragging) 0f else tiltDeg }
                            .testTag("hand_card_${card.id}")
                            .clickable(enabled = isPlayablePhase) { onPlayCard(card) }
                            .pointerInput(isPlayablePhase, isLegal, card.id) {
                                if (!isPlayablePhase) return@pointerInput
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragCancel = {
                                        isDragging = false
                                        dragY = 0f
                                    },
                                    onDragEnd = {
                                        isDragging = false
                                        if (dragY < -75f) {
                                            onPlayCard(card)
                                        }
                                        dragY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragY = (dragY + dragAmount.y).coerceIn(-180f, 30f)
                                    }
                                )
                            }
                    ) {
                        PlayingCardFront(
                            card = card,
                            width = cardW,
                            height = cardH,
                            isTrump = card.suit == trumpSuit,
                            isLegal = isLegal,
                            isHinted = isHinted,
                            isSelected = isDragging,
                            colorBlindMode = colorBlindMode
                        )
                    }
                }
            }
        }
    }
}
