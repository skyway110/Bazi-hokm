package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.GamePhase
import com.example.model.GameTableState
import com.example.ui.components.GlassPanel
import com.example.ui.components.IslimiDivider
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.SecondaryTurquoiseButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisSurface
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TurquoiseAccent

@Composable
fun MatchResultOverlay(
    state: GameTableState,
    onNextRound: () -> Unit,
    onRematch: () -> Unit,
    onToggleReplay: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val summary = state.roundSummary ?: return
    val isMatchEnd = state.phase == GamePhase.MATCH_RESULT
    val weWon = if (isMatchEnd) state.team0Score >= state.targetScore else summary.winningTeam == 0
    val accent = if (weWon) GoldBright else RubyCrimson

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LapisDeep.copy(alpha = if (state.showReplayOverlay) 0.25f else 0.78f))
            .zIndex(20f),
        contentAlignment = if (state.showReplayOverlay) Alignment.BottomCenter else Alignment.Center
    ) {
        if (state.showReplayOverlay) {
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(20.dp),
                color = LapisSurface.copy(alpha = 0.95f),
                border = BorderStroke(1.2.dp, GoldBright)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val winnerName = state.replayingTrick?.winner?.let { state.seats[it]?.profile?.name }.orEmpty()
                    Text(
                        text = "بازپخش آخرین دست — برنده: $winnerName",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldBright,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    SecondaryTurquoiseButton(
                        text = "بستن",
                        onClick = onToggleReplay,
                        testTag = "close_replay_button"
                    )
                }
            }
            return@Box
        }

        GlassPanel(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .widthIn(max = 420.dp),
            borderColor = accent,
            backgroundColor = LapisSurface.copy(alpha = 0.95f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(accent.copy(alpha = 0.18f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = when {
                        isMatchEnd && weWon -> "پیروزی شیرین!"
                        isMatchEnd -> "پایان مسابقه"
                        summary.isHakemKot && weWon -> "حاکم‌کُت! (+۳ امتیاز)"
                        summary.isKot && weWon -> "کُت کردید! (+۲ امتیاز)"
                        summary.isKot && !weWon -> "کُت شدیم!"
                        weWon -> "این دست مال ما شد!"
                        else -> "این دست به نفع حریف شد"
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = accent,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = "دست‌های این دور: ما ${summary.team0Tricks.toPersianDigits()} — حریف ${summary.team1Tricks.toPersianDigits()}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IvoryPaper
                )
                Spacer(Modifier.height(10.dp))
                IslimiDivider()
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ScoreBadge("تیم ما", state.team0Score, TurquoiseAccent)
                    ScoreBadge("تیم حریف", state.team1Score, Color(0xFFFF8A80))
                }

                if (isMatchEnd) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (weWon) "امتیاز تجربه کسب‌شده: +${(120 + state.kotCountThisMatch * 40).toPersianDigits()} XP"
                        else "امتیاز تجربه کسب‌شده: +۴۵ XP",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright
                    )
                }

                Spacer(Modifier.height(16.dp))

                if (isMatchEnd) {
                    OrnateGoldButton(
                        text = if (state.mode == com.example.model.GameMode.TOURNAMENT) "بازگشت به جدول جام" else "بازی دوباره",
                        icon = Icons.Default.Replay,
                        onClick = onRematch,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "rematch_button"
                    )
                } else {
                    OrnateGoldButton(
                        text = "شروع دست بعدی",
                        onClick = onNextRound,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "next_round_button"
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (summary.lastTrick != null) {
                        SecondaryTurquoiseButton(
                            text = "بازپخش دست آخر",
                            onClick = onToggleReplay,
                            modifier = Modifier.weight(1f),
                            testTag = "replay_last_trick_button"
                        )
                    }
                    SecondaryTurquoiseButton(
                        text = "منوی اصلی",
                        icon = Icons.Default.Home,
                        onClick = onExitToMenu,
                        modifier = Modifier.weight(1f),
                        testTag = "result_menu_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreBadge(title: String, score: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = IvoryPaper.copy(alpha = 0.8f))
        Text(
            text = score.toPersianDigits(),
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}
