package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CharacterProfile
import com.example.model.CharacterRoster
import com.example.model.GameEnvironment
import com.example.model.Gender
import com.example.model.OutfitStyle
import com.example.model.Personality
import com.example.model.PlayerProgress
import com.example.ui.components.CharacterPortrait
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.PersianScreenHeader
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.TurquoiseAccent

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharacterSelectScreen(
    progress: PlayerProgress,
    onSave: (String, Gender, OutfitStyle, Personality) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val env = GameEnvironment.byId(progress.selectedEnvironmentId)
    var gender by remember { mutableStateOf(progress.playerGender) }
    var name by remember { mutableStateOf(progress.playerName) }
    var outfit by remember { mutableStateOf(progress.playerOutfit) }
    var personality by remember { mutableStateOf(progress.playerPersonality) }

    val previewProfile = CharacterProfile(
        id = "preview",
        name = name,
        gender = gender,
        personality = personality,
        skinToneHex = 0xFFE0B48C,
        hairColorHex = 0xFF231811,
        defaultOutfit = outfit
    )

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.68f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(title = "انتخاب شخصیت", subtitle = "نام، پوشش و سبک بازی خود را بسازید", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassPanel(borderColor = GoldPrimary.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CharacterPortrait(profile = previewProfile, outfit = outfit, size = 84.dp, isHakem = true)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(name, style = MaterialTheme.typography.headlineMedium, color = GoldBright)
                            Text(outfit.title, style = MaterialTheme.typography.bodyMedium, color = TurquoiseAccent)
                            Text(personality.description, style = MaterialTheme.typography.bodyMedium, color = IvoryPaper.copy(alpha = 0.8f))
                        }
                    }
                }

                // Gender toggle
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Gender.MALE to "آقا", Gender.FEMALE to "خانم").forEach { (g, label) ->
                        val active = gender == g
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable {
                                    gender = g
                                    name = (if (g == Gender.MALE) CharacterRoster.maleNames else CharacterRoster.femaleNames).first()
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) GoldPrimary else LapisElevated,
                            border = BorderStroke(1.dp, if (active) GoldBright else GoldPrimary.copy(alpha = 0.3f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(label, style = MaterialTheme.typography.titleMedium, color = if (active) LapisDeep else IvoryPaper)
                            }
                        }
                    }
                }

                // Authentic Persian Names
                GlassPanel {
                    Column {
                        Text("نام اصیل ایرانی", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Spacer(Modifier.height(8.dp))
                        val names = if (gender == Gender.MALE) CharacterRoster.maleNames else CharacterRoster.femaleNames
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            names.forEach { n ->
                                val active = name == n
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable { name = n },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) TurquoiseAccent else LapisElevated,
                                    border = BorderStroke(1.dp, if (active) IvoryPaper else GoldPrimary.copy(alpha = 0.25f))
                                ) {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                                        Text(n, style = MaterialTheme.typography.labelLarge, color = if (active) LapisDeep else IvoryPaper)
                                    }
                                }
                            }
                        }
                    }
                }

                // Traditional Outfits
                GlassPanel {
                    Column {
                        Text("پوشش و رنگ‌بندی", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutfitStyle.entries.forEach { o ->
                                val unlocked = progress.level >= o.unlockLevel
                                val active = outfit == o
                                Surface(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clickable(enabled = unlocked) { outfit = o },
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(o.primaryHex).copy(alpha = if (unlocked) 0.9f else 0.35f),
                                    border = BorderStroke(if (active) 2.2.dp else 1.dp, if (active) GoldBright else Color(o.accentHex).copy(alpha = 0.55f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (unlocked) o.title else "${o.title} (سطح ${o.unlockLevel.toPersianDigits()})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IvoryPaper
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Personality Style
                GlassPanel {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("تیپ شخصیتی", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                        Personality.entries.forEach { per ->
                            val active = personality == per
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { personality = per },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) TurquoiseAccent.copy(alpha = 0.25f) else LapisElevated.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, if (active) TurquoiseAccent else GoldPrimary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(per.title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = IvoryPaper)
                                        Text(per.description, style = MaterialTheme.typography.labelSmall, color = IvoryPaper.copy(alpha = 0.75f))
                                    }
                                    if (active) Icon(Icons.Default.Check, contentDescription = null, tint = GoldBright)
                                }
                            }
                        }
                    }
                }

                OrnateGoldButton(
                    text = "ذخیره شخصیت",
                    onClick = { onSave(name, gender, outfit, personality) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_character_button"
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
