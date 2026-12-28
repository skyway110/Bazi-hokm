package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GameEnvironment
import com.example.model.PlayerProgress
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.PersianScreenHeader
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.TurquoiseAccent

@Composable
fun EnvironmentSelectScreen(
    progress: PlayerProgress,
    onSelect: (GameEnvironment) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val activeEnv = GameEnvironment.byId(progress.selectedEnvironmentId)

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = activeEnv, darkenAlpha = 0.72f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(
                title = "انتخاب محیط بازی",
                subtitle = "۶ فضای اصیل ایرانی و مناسبتی",
                onBack = onBack
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(GameEnvironment.entries) { env ->
                    val unlocked = progress.level >= env.unlockLevel
                    val selected = progress.selectedEnvironmentId == env.id

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(142.dp)
                            .clickable { onSelect(env) },
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(
                            width = if (selected) 2.5.dp else 1.dp,
                            color = if (selected) GoldBright else GoldPrimary.copy(alpha = 0.4f)
                        ),
                        shadowElevation = 6.dp
                    ) {
                        Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) {
                            EnvironmentBackdrop(environment = env, darkenAlpha = 0.30f, animateAmbience = false)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (env.seasonBadge != null) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = GoldPrimary
                                        ) {
                                            Text(
                                                text = env.seasonBadge,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = LapisDeep,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                    Text(
                                        text = env.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IvoryPaper
                                    )
                                    Text(
                                        text = env.subtitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GoldBright.copy(alpha = 0.9f)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) TurquoiseAccent else LapisDeep.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, if (selected) IvoryPaper else GoldPrimary.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                selected -> Icons.Default.CheckCircle
                                                unlocked -> Icons.Default.CheckCircle
                                                else -> Icons.Default.Lock
                                            },
                                            contentDescription = null,
                                            tint = if (selected) LapisDeep else GoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = when {
                                                selected -> "فعال"
                                                unlocked -> "انتخاب"
                                                else -> "سطح ${env.unlockLevel.toPersianDigits()}"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) LapisDeep else IvoryPaper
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
