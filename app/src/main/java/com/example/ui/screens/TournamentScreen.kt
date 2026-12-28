package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.GameEnvironment
import com.example.model.PlayerProgress
import com.example.model.TournamentState
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.IslimiDivider
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.PersianScreenHeader
import com.example.ui.components.SecondaryTurquoiseButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TurquoiseAccent

@Composable
fun TournamentScreen(
    tournament: TournamentState,
    progress: PlayerProgress,
    onPlayStage: () -> Unit,
    onRestartTournament: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val env = GameEnvironment.byId(progress.selectedEnvironmentId)

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.72f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(
                title = "جام حکم‌خونه",
                subtitle = "مسابقات حذفی سه‌مرحله‌ای (هر مسابقه ۳ دست)",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassPanel(borderColor = GoldBright) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(54.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when {
                                tournament.champion -> "شما قهرمان جام حکم‌خونه شدید!"
                                tournament.eliminated -> "حذف از مسابقات — دوباره تلاش کنید"
                                else -> "مرحله فعلی: ${tournament.matches[tournament.currentStage].roundTitle}"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "جایزه قهرمانی: +۲۵۰ XP و نشان طلایی جام",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryPaper.copy(alpha = 0.85f)
                        )
                    }
                }

                IslimiDivider()

                tournament.matches.forEachIndexed { idx, match ->
                    val isCurrent = !tournament.champion && !tournament.eliminated && idx == tournament.currentStage
                    val border = when {
                        match.playerWon == true -> TurquoiseAccent
                        match.playerWon == false -> RubyCrimson
                        isCurrent -> GoldBright
                        else -> GoldPrimary.copy(alpha = 0.25f)
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = LapisElevated.copy(alpha = if (isCurrent) 0.95f else 0.72f),
                        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, border)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = border.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = (idx + 1).toPersianDigits(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = border,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(match.roundTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryPaper)
                                Text("حریفان: ${match.opponentNames}", style = MaterialTheme.typography.bodyMedium, color = GoldBright.copy(alpha = 0.85f))
                            }
                            Text(
                                text = when (match.playerWon) {
                                    true -> "برد (${match.scoreText})"
                                    false -> "باخت (${match.scoreText})"
                                    null -> if (isCurrent) "آماده" else "در انتظار"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = border
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (tournament.champion || tournament.eliminated) {
                    OrnateGoldButton(
                        text = "شروع جام جدید",
                        onClick = onRestartTournament,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tournament_restart_button"
                    )
                } else {
                    OrnateGoldButton(
                        text = "شروع مسابقه این مرحله",
                        icon = Icons.Default.PlayArrow,
                        onClick = onPlayStage,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tournament_play_button"
                    )
                    SecondaryTurquoiseButton(
                        text = "شروع مجدد جدول",
                        onClick = onRestartTournament,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
