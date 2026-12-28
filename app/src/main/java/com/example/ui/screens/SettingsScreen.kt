package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AnimationSpeed
import com.example.model.AppSettings
import com.example.model.Difficulty
import com.example.model.GameEnvironment
import com.example.model.GraphicsQuality
import com.example.model.MusicPlaylist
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
import com.example.ui.theme.TurquoiseAccent

@Composable
fun SettingsScreen(
    settings: AppSettings,
    progress: PlayerProgress,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val env = GameEnvironment.byId(progress.selectedEnvironmentId)

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.74f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(title = "تنظیمات کامل", subtitle = "تمام تنظیمات به‌صورت خودکار ذخیره می‌شوند", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Advanced Independent Audio Settings
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("تنظیمات پیشرفته صدا", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        AudioChannelSlider(
                            label = "صدای اصلی",
                            value = settings.audio.masterVolume,
                            muted = settings.audio.masterMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(masterVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(masterMuted = !it.audio.masterMuted)) } }
                        )
                        AudioChannelSlider(
                            label = "موسیقی متن ایرانی",
                            value = settings.audio.musicVolume,
                            muted = settings.audio.musicMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(musicVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(musicMuted = !it.audio.musicMuted)) } }
                        )
                        AudioChannelSlider(
                            label = "صدای واقعی ورق‌ها",
                            value = settings.audio.cardSfxVolume,
                            muted = settings.audio.cardSfxMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(cardSfxVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(cardSfxMuted = !it.audio.cardSfxMuted)) } }
                        )
                        AudioChannelSlider(
                            label = "صدای شخصیت‌ها",
                            value = settings.audio.voiceVolume,
                            muted = settings.audio.voiceMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(voiceVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(voiceMuted = !it.audio.voiceMuted)) } }
                        )
                        AudioChannelSlider(
                            label = "فضای محیطی (چای و فواره)",
                            value = settings.audio.ambienceVolume,
                            muted = settings.audio.ambienceMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(ambienceVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(ambienceMuted = !it.audio.ambienceMuted)) } }
                        )
                        AudioChannelSlider(
                            label = "افکت‌های منو",
                            value = settings.audio.uiVolume,
                            muted = settings.audio.uiMuted,
                            onValueChange = { v -> onUpdateSettings { it.copy(audio = it.audio.copy(uiVolume = v)) } },
                            onToggleMute = { onUpdateSettings { it.copy(audio = it.audio.copy(uiMuted = !it.audio.uiMuted)) } }
                        )

                        Spacer(Modifier.height(6.dp))
                        Text("لیست پخش موسیقی", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        MusicPlaylist.entries.forEach { pl ->
                            val active = settings.audio.playlist == pl
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onUpdateSettings { it.copy(audio = it.audio.copy(playlist = pl)) } },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) TurquoiseAccent.copy(alpha = 0.25f) else LapisElevated.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, if (active) TurquoiseAccent else GoldPrimary.copy(alpha = 0.2f))
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(pl.title, style = MaterialTheme.typography.labelLarge, color = if (active) GoldBright else IvoryPaper)
                                    Text(pl.mood, style = MaterialTheme.typography.labelSmall, color = IvoryPaper.copy(alpha = 0.72f))
                                }
                            }
                        }
                    }
                }

                // Gameplay & Camera Settings
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("گیم‌پلی و دوربین", style = MaterialTheme.typography.titleLarge, color = GoldBright)

                        Text("سختی پیش‌فرض هوش مصنوعی", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Difficulty.entries.forEach { d ->
                                val active = settings.difficulty == d
                                SelectPill(d.title, active, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(difficulty = d) }
                                }
                            }
                        }

                        Text("سرعت انیمیشن‌ها", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AnimationSpeed.entries.forEach { sp ->
                                SelectPill(sp.title, settings.animationSpeed == sp, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(animationSpeed = sp) }
                                }
                            }
                        }

                        ToggleRow("دوربین سینمایی هوشمند", settings.cinematicCamera) {
                            onUpdateSettings { it.copy(cinematicCamera = !it.cinematicCamera) }
                        }
                        if (settings.cinematicCamera) {
                            Column {
                                Text("شدت حرکت دوربین: ${(settings.cameraIntensity * 100).toInt().toPersianDigits()}٪", style = MaterialTheme.typography.labelMedium, color = IvoryPaper.copy(alpha = 0.85f))
                                Slider(
                                    value = settings.cameraIntensity,
                                    onValueChange = { v -> onUpdateSettings { it.copy(cameraIntensity = v) } },
                                    colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = TurquoiseAccent)
                                )
                            }
                        }
                        ToggleRow("نمایش راهنما در تمرین", settings.showHints) {
                            onUpdateSettings { it.copy(showHints = !it.showHints) }
                        }
                        ToggleRow("بازی خودکار تنها کارت مجاز", settings.autoPlaySingleLegalCard) {
                            onUpdateSettings { it.copy(autoPlaySingleLegalCard = !it.autoPlaySingleLegalCard) }
                        }
                    }
                }

                // Graphics & Accessibility
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("گرافیک و دسترس‌پذیری", style = MaterialTheme.typography.titleLarge, color = GoldBright)
                        Text("کیفیت جلوه‌ها", style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GraphicsQuality.entries.forEach { q ->
                                SelectPill(q.title, settings.graphicsQuality == q, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(graphicsQuality = q) }
                                }
                            }
                        }
                        ToggleRow("نشانگر مخصوص کوررنگی", settings.colorBlindMode) {
                            onUpdateSettings { it.copy(colorBlindMode = !it.colorBlindMode) }
                        }
                        ToggleRow("انیمیشن ساده‌شده", settings.simplifiedAnimations) {
                            onUpdateSettings { it.copy(simplifiedAnimations = !it.simplifiedAnimations) }
                        }
                        ToggleRow("زیرنویس دیالوگ شخصیت‌ها", settings.subtitlesEnabled) {
                            onUpdateSettings { it.copy(subtitlesEnabled = !it.subtitlesEnabled) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioChannelSlider(
    label: String,
    value: Float,
    muted: Boolean,
    onValueChange: (Float) -> Unit,
    onToggleMute: () -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onToggleMute) {
            Icon(
                imageVector = if (muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                contentDescription = label,
                tint = if (muted) IvoryPaper.copy(alpha = 0.4f) else GoldBright,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = IvoryPaper)
                Text(
                    text = if (muted) "بی‌صدا" else "${(value * 100).toInt().toPersianDigits()}٪",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldBright
                )
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                enabled = !muted,
                colors = SliderDefaults.colors(thumbColor = GoldBright, activeTrackColor = TurquoiseAccent)
            )
        }
    }
}

@Composable
private fun SelectPill(text: String, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(48.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (active) GoldPrimary else LapisElevated,
        border = BorderStroke(1.dp, if (active) GoldBright else GoldPrimary.copy(alpha = 0.3f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = if (active) LapisDeep else IvoryPaper)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = IvoryPaper, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedThumbColor = LapisDeep, checkedTrackColor = GoldBright)
        )
    }
}
