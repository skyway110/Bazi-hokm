package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.model.CharacterProfile
import com.example.model.GameEnvironment
import com.example.model.GameMode
import com.example.model.PlayerProgress
import com.example.ui.AppScreen
import com.example.ui.components.CharacterPortrait
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.IslimiDivider
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.LapisSurface
import com.example.ui.theme.TurquoiseAccent

@Composable
fun MainMenuScreen(
    progress: PlayerProgress,
    settings: AppSettings,
    onStartQuick: () -> Unit,
    onOpenModeSetup: (GameMode) -> Unit,
    onStartTournament: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onToggleMute: () -> Unit
) {
    val env = GameEnvironment.byId(progress.selectedEnvironmentId)
    val playerProfile = CharacterProfile(
        id = "me",
        name = progress.playerName,
        gender = progress.playerGender,
        personality = progress.playerPersonality,
        skinToneHex = 0xFFE0B48C,
        hairColorHex = 0xFF231811,
        defaultOutfit = progress.playerOutfit
    )

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(
            environment = env,
            darkenAlpha = 0.50f,
            animateAmbience = !settings.simplifiedAnimations
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: player mini-profile + audio quick mute
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .testTag("profile_chip")
                        .clickable { onNavigate(AppScreen.CHARACTER_SELECT) },
                    shape = RoundedCornerShape(22.dp),
                    color = LapisSurface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CharacterPortrait(
                            profile = playerProfile,
                            outfit = progress.playerOutfit,
                            size = 38.dp,
                            animate = false
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = progress.playerName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryPaper,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "سطح ${progress.level.toPersianDigits()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright
                                )
                                Spacer(Modifier.width(6.dp))
                                LinearProgressIndicator(
                                    progress = { progress.xpIntoLevel.toFloat() / progress.xpPerLevel },
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(5.dp)
                                        .clip(CircleShape),
                                    color = TurquoiseAccent,
                                    trackColor = LapisDeep
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("menu_mute_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(LapisSurface.copy(alpha = 0.82f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (settings.audio.masterMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                contentDescription = if (settings.audio.masterMuted) "فعال‌سازی صدا" else "بی‌صدا",
                                tint = if (settings.audio.masterMuted) IvoryPaper.copy(alpha = 0.55f) else GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = { onNavigate(AppScreen.SETTINGS) },
                        modifier = Modifier.testTag("menu_settings_icon")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(LapisSurface.copy(alpha = 0.82f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "تنظیمات",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Hero Iranian Title Crest
            GlassPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GoldPrimary.copy(alpha = 0.55f),
                backgroundColor = LapisDeep.copy(alpha = 0.70f),
                contentPadding = PaddingValues(vertical = 18.dp, horizontal = 20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "♠  ♥  ♣  ♦",
                        fontSize = 18.sp,
                        color = GoldBright,
                        letterSpacing = 6.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "حکم‌خونه",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp),
                        color = GoldBright
                    )
                    Text(
                        text = "دورهمی، رفاقت، یک دست حکم!",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryPaper.copy(alpha = 0.90f)
                    )
                    Spacer(Modifier.height(10.dp))
                    IslimiDivider(modifier = Modifier.fillMaxWidth(0.75f))
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TurquoiseAccent.copy(alpha = 0.18f),
                        border = BorderStroke(0.8.dp, TurquoiseAccent.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "محیط فعال: ${env.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryPaper,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Primary CTA: شروع بازی
            OrnateGoldButton(
                text = "شروع بازی سریع",
                icon = Icons.Default.PlayArrow,
                onClick = onStartQuick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_quick_game_button"
            )

            Spacer(Modifier.height(14.dp))

            // Game Modes Grid (all genuinely playable!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuModeCard(
                    title = "بازی کلاسیک",
                    subtitle = "چهارنفره تیمی",
                    icon = Icons.Default.PlayArrow,
                    accent = GoldPrimary,
                    onClick = { onOpenModeSetup(GameMode.CLASSIC) },
                    modifier = Modifier.weight(1f),
                    testTag = "mode_classic_card"
                )
                MenuModeCard(
                    title = "با دوستان",
                    subtitle = "روی یک گوشی",
                    icon = Icons.Default.Groups,
                    accent = TurquoiseAccent,
                    onClick = { onOpenModeSetup(GameMode.LOCAL_MULTIPLAYER) },
                    modifier = Modifier.weight(1f),
                    testTag = "mode_local_card"
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuModeCard(
                    title = "مسابقات",
                    subtitle = "جام حذفی ۳ مرحله",
                    icon = Icons.Default.EmojiEvents,
                    accent = Color(0xFFFFB74D),
                    onClick = onStartTournament,
                    modifier = Modifier.weight(1f),
                    testTag = "mode_tournament_card"
                )
                MenuModeCard(
                    title = "تمرین",
                    subtitle = "با راهنمای هوشمند",
                    icon = Icons.Default.School,
                    accent = Color(0xFF7DE2D1),
                    onClick = { onOpenModeSetup(GameMode.PRACTICE) },
                    modifier = Modifier.weight(1f),
                    testTag = "mode_practice_card"
                )
            }

            Spacer(Modifier.height(14.dp))

            // Cultural Customization & Progression Strip
            Text(
                text = "تالار فرهنگ و شخصی‌سازی",
                style = MaterialTheme.typography.titleMedium,
                color = GoldBright,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
            )
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuTileButton(
                    title = "انتخاب محیط",
                    icon = Icons.Default.Landscape,
                    onClick = { onNavigate(AppScreen.ENVIRONMENT_SELECT) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_environments_button"
                )
                MenuTileButton(
                    title = "انتخاب شخصیت",
                    icon = Icons.Default.Person,
                    onClick = { onNavigate(AppScreen.CHARACTER_SELECT) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_characters_button"
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuTileButton(
                    title = "کلکسیون ورق‌ها",
                    icon = Icons.Default.Style,
                    onClick = { onNavigate(AppScreen.CARD_COLLECTION) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_cards_button"
                )
                MenuTileButton(
                    title = "آمار و افتخارات",
                    icon = Icons.Default.WorkspacePremium,
                    onClick = { onNavigate(AppScreen.STATS) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_stats_button"
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MenuTileButton(
                    title = "تنظیمات کامل",
                    icon = Icons.Default.Settings,
                    onClick = { onNavigate(AppScreen.SETTINGS) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_settings_button"
                )
                MenuTileButton(
                    title = "درباره بازی",
                    icon = Icons.Default.Info,
                    onClick = { onNavigate(AppScreen.ABOUT) },
                    modifier = Modifier.weight(1f),
                    testTag = "menu_about_button"
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuModeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(LapisElevated.copy(alpha = 0.90f), LapisDeep.copy(alpha = 0.92f))
                    )
                )
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(accent.copy(alpha = 0.20f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = IvoryPaper,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTileButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = LapisSurface.copy(alpha = 0.86f),
        border = BorderStroke(0.9.dp, GoldPrimary.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = IvoryPaper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
