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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameRepository
import com.example.data.MatchHistoryEntity
import com.example.model.GameEnvironment
import com.example.model.PlayerProgress
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.PersianScreenHeader
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TurquoiseAccent

@Composable
fun StatsScreen(
    progress: PlayerProgress,
    history: List<MatchHistoryEntity>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val env = GameEnvironment.byId(progress.selectedEnvironmentId)
    val achievements = GameRepository.buildAchievements(progress.unlockedAchievementIds)
    val challenges = GameRepository.buildDailyChallenges(progress)

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.72f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(title = "آمار و افتخارات", subtitle = "پیشرفت، چالش‌ها و تاریخچه بازی‌ها", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Level & XP card
                GlassPanel(borderColor = GoldBright) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("سطح ${progress.level.toPersianDigits()} — ${progress.playerName}", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                                Text("${progress.xpIntoLevel.toPersianDigits()} از ${progress.xpPerLevel.toPersianDigits()} امتیاز تا سطح بعد", style = MaterialTheme.typography.labelMedium, color = IvoryPaper.copy(alpha = 0.8f))
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress.xpIntoLevel.toFloat() / progress.xpPerLevel },
                            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                            color = TurquoiseAccent,
                            trackColor = LapisDeep
                        )
                    }
                }

                // KPI Grid
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatKpi("بازی‌ها", progress.gamesPlayed.toPersianDigits(), Modifier.weight(1f))
                    StatKpi("برد", progress.gamesWon.toPersianDigits(), Modifier.weight(1f))
                    StatKpi("درصد برد", "${progress.winRatePercent.toPersianDigits()}٪", Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatKpi("کُت‌ها", progress.kotWins.toPersianDigits(), Modifier.weight(1f))
                    StatKpi("بهترین زنجیره", progress.bestWinStreak.toPersianDigits(), Modifier.weight(1f))
                    StatKpi("حکم محبوب", progress.favoriteTrumpSuit?.persianName ?: "—", Modifier.weight(1f))
                }

                // Daily Challenges
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("چالش‌های روزانه", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        challenges.forEach { ch ->
                            Column {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ch.title, style = MaterialTheme.typography.titleMedium, color = IvoryPaper)
                                    Text(
                                        text = if (ch.completed) "تکمیل شد!" else "${ch.progress.toPersianDigits()} / ${ch.target.toPersianDigits()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (ch.completed) TurquoiseAccent else GoldBright
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                LinearProgressIndicator(
                                    progress = { ch.progress.toFloat() / ch.target.coerceAtLeast(1) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    color = if (ch.completed) TurquoiseAccent else GoldPrimary,
                                    trackColor = LapisDeep
                                )
                            }
                        }
                    }
                }

                // Achievements
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("دستاوردها و نشان‌ها", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        achievements.forEach { ach ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = LapisElevated.copy(alpha = if (ach.unlocked) 0.9f else 0.45f),
                                border = BorderStroke(1.dp, if (ach.unlocked) TurquoiseAccent else GoldPrimary.copy(alpha = 0.2f))
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (ach.unlocked) Icons.Default.CheckCircle else Icons.Default.MilitaryTech,
                                        contentDescription = null,
                                        tint = if (ach.unlocked) TurquoiseAccent else IvoryPaper.copy(alpha = 0.4f)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ach.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryPaper)
                                        Text(ach.description, style = MaterialTheme.typography.labelSmall, color = IvoryPaper.copy(alpha = 0.72f))
                                    }
                                    Text("+${ach.xpReward.toPersianDigits()} XP", style = MaterialTheme.typography.labelSmall, color = GoldBright)
                                }
                            }
                        }
                    }
                }

                // Match History (from Room)
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تاریخچه مسابقات", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        if (history.isEmpty()) {
                            Text(
                                text = "هنوز مسابقه‌ای ثبت نشده است. اولین دست حکم خود را شروع کنید!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryPaper.copy(alpha = 0.7f)
                            )
                        } else {
                            history.take(12).forEach { entry ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = LapisElevated.copy(alpha = 0.75f),
                                    border = BorderStroke(0.8.dp, if (entry.playerWon) TurquoiseAccent.copy(alpha = 0.5f) else RubyCrimson.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${entry.modeTitle} • ${entry.difficultyTitle}", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                                            Text("یار: ${entry.partnerName} | ${entry.environmentTitle}", style = MaterialTheme.typography.labelSmall, color = IvoryPaper.copy(alpha = 0.68f))
                                        }
                                        Text(
                                            text = "${entry.playerScore.toPersianDigits()} - ${entry.opponentScore.toPersianDigits()}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = if (entry.playerWon) TurquoiseAccent else RubyCrimson
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatKpi(label: String, value: String, modifier: Modifier = Modifier) {
    GlassPanel(modifier = modifier, borderColor = GoldPrimary.copy(alpha = 0.35f)) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
            Text(label, style = MaterialTheme.typography.labelSmall, color = IvoryPaper.copy(alpha = 0.8f))
        }
    }
}
