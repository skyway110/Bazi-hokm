package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CardCollectionScreen
import com.example.ui.screens.CharacterSelectScreen
import com.example.ui.screens.EnvironmentSelectScreen
import com.example.ui.screens.GameTableScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MatchSetupDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashIntroScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.HokmHonehTheme
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisSurface

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            HokmHonehTheme {
                val screen by viewModel.screen.collectAsStateWithLifecycle()
                val settings by viewModel.settings.collectAsStateWithLifecycle()
                val progress by viewModel.progress.collectAsStateWithLifecycle()
                val tableState by viewModel.tableState.collectAsStateWithLifecycle()
                val tournament by viewModel.tournament.collectAsStateWithLifecycle()
                val matchHistory by viewModel.matchHistory.collectAsStateWithLifecycle()
                val showSetup by viewModel.showMatchSetup.collectAsStateWithLifecycle()
                val setupMode by viewModel.setupMode.collectAsStateWithLifecycle()
                val toast by viewModel.toastMessage.collectAsStateWithLifecycle()
                var showSplash by rememberSaveable { mutableStateOf(true) }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (showSplash) {
                        SplashIntroScreen(onFinished = { showSplash = false })
                    } else {
                    Crossfade(targetState = screen, label = "screenCrossfade") { current ->
                        when (current) {
                            AppScreen.MAIN_MENU -> MainMenuScreen(
                                progress = progress,
                                settings = settings,
                                onStartQuick = { viewModel.startMatch(com.example.model.GameMode.SINGLE_PLAYER) },
                                onOpenModeSetup = { viewModel.openMatchSetup(it) },
                                onStartTournament = { viewModel.startNewTournament() },
                                onNavigate = { viewModel.navigateTo(it) },
                                onToggleMute = {
                                    viewModel.updateSettings { it.copy(audio = it.audio.copy(masterMuted = !it.audio.masterMuted)) }
                                }
                            )

                            AppScreen.GAME_TABLE -> GameTableScreen(
                                state = tableState,
                                progress = progress,
                                settings = settings,
                                onCardPlay = { viewModel.onHumanCardClicked(it) },
                                onTrumpSelected = { viewModel.onTrumpSelected(it) },
                                onRequestHint = { viewModel.toggleHint() },
                                onToggleMute = {
                                    viewModel.updateSettings { it.copy(audio = it.audio.copy(masterMuted = !it.audio.masterMuted)) }
                                },
                                onToggleCinematicCamera = {
                                    viewModel.updateSettings { it.copy(cinematicCamera = !it.cinematicCamera) }
                                },
                                onPassAndPlayReady = { viewModel.confirmPassAndPlayReady() },
                                onNextRound = { viewModel.startNextRound() },
                                onRematch = { viewModel.rematch() },
                                onToggleReplay = { viewModel.toggleFinalTrickReplay() },
                                onExitTable = { viewModel.goBack() }
                            )

                            AppScreen.CARD_COLLECTION -> CardCollectionScreen(
                                progress = progress,
                                onSelectDesign = { viewModel.selectCardBack(it) },
                                onToggleFavorite = { viewModel.toggleFavoriteCardBack(it) },
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.CHARACTER_SELECT -> CharacterSelectScreen(
                                progress = progress,
                                onSave = { name, gender, outfit, personality ->
                                    viewModel.saveCharacterProfile(name, gender, outfit, personality)
                                    viewModel.goBack()
                                },
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.ENVIRONMENT_SELECT -> EnvironmentSelectScreen(
                                progress = progress,
                                onSelect = { viewModel.selectEnvironment(it) },
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.TOURNAMENT -> TournamentScreen(
                                tournament = tournament,
                                progress = progress,
                                onPlayStage = { viewModel.playTournamentStage() },
                                onRestartTournament = { viewModel.startNewTournament() },
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.STATS -> StatsScreen(
                                progress = progress,
                                history = matchHistory,
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.SETTINGS -> SettingsScreen(
                                settings = settings,
                                progress = progress,
                                onUpdateSettings = { viewModel.updateSettings(it) },
                                onBack = { viewModel.goBack() }
                            )

                            AppScreen.ABOUT -> AboutScreen(
                                progress = progress,
                                onBack = { viewModel.goBack() }
                            )
                        }
                    }

                    if (showSetup) {
                        MatchSetupDialog(
                            mode = setupMode,
                            initialDifficulty = settings.difficulty,
                            initialTargetScore = settings.defaultTargetScore,
                            onDismiss = { viewModel.dismissMatchSetup() },
                            onStart = { diff, target ->
                                viewModel.startMatch(mode = setupMode, difficulty = diff, targetScore = target)
                            }
                        )
                    }

                    AnimatedVisibility(
                        visible = toast != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 24.dp, start = 20.dp, end = 20.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = LapisSurface.copy(alpha = 0.96f),
                            border = BorderStroke(1.2.dp, GoldBright),
                            shadowElevation = 8.dp
                        ) {
                            Text(
                                text = toast.orEmpty(),
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryPaper,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }
}
