package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.model.Difficulty
import com.example.model.GameMode
import com.example.ui.components.GlassPanel
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.SecondaryTurquoiseButton
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.LapisSurface
import com.example.ui.theme.TurquoiseAccent

@Composable
fun MatchSetupDialog(
    mode: GameMode,
    initialDifficulty: Difficulty,
    initialTargetScore: Int,
    onDismiss: () -> Unit,
    onStart: (Difficulty, Int) -> Unit
) {
    var selectedDiff by remember { mutableStateOf(initialDifficulty) }
    var targetScore by remember { mutableIntStateOf(initialTargetScore) }

    Dialog(onDismissRequest = onDismiss) {
        GlassPanel(
            borderColor = GoldBright,
            backgroundColor = LapisSurface.copy(alpha = 0.96f)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldBright
                )
                Text(
                    text = mode.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryPaper.copy(alpha = 0.8f)
                )

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "سطح هوش مصنوعی",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryPaper
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Difficulty.entries.forEach { diff ->
                        val active = diff == selectedDiff
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("setup_diff_${diff.name.lowercase()}")
                                .clickable { selectedDiff = diff },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) GoldPrimary else LapisElevated,
                            border = BorderStroke(1.dp, if (active) GoldBright else GoldPrimary.copy(alpha = 0.35f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = diff.title,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) LapisDeep else IvoryPaper
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "تعداد دست برای برد مسابقه",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryPaper
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(3, 5, 7).forEach { target ->
                        val active = target == targetScore
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("setup_target_$target")
                                .clickable { targetScore = target },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) TurquoiseAccent else LapisElevated,
                            border = BorderStroke(1.dp, if (active) IvoryPaper.copy(alpha = 0.6f) else TurquoiseAccent.copy(alpha = 0.35f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${target.toPersianDigits()} دست",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) LapisDeep else IvoryPaper
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                OrnateGoldButton(
                    text = "شروع مسابقه",
                    onClick = { onStart(selectedDiff, targetScore) },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "setup_start_button"
                )
                Spacer(Modifier.height(8.dp))
                SecondaryTurquoiseButton(
                    text = "انصراف",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "setup_cancel_button"
                )
            }
        }
    }
}
