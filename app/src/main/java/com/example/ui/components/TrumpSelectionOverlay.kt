package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Suit
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisSurface

@Composable
fun TrumpSelectionOverlay(
    hakemName: String,
    isHumanChoosing: Boolean,
    highlightedSuit: Suit?,
    onSelectSuit: (Suit) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassPanel(
            modifier = Modifier.widthIn(max = 360.dp),
            borderColor = GoldBright,
            backgroundColor = LapisSurface.copy(alpha = 0.94f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isHumanChoosing) "حکم را انتخاب کنید" else "$hakemName در حال انتخاب حکم...",
                    style = MaterialTheme.typography.headlineMedium,
                    color = GoldBright,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (isHumanChoosing) "با توجه به ۵ ورق اول، خال حکم این دست را برگزینید" else "لطفاً چند لحظه صبر کنید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryPaper.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(Suit.HEARTS, Suit.DIAMONDS).forEach { suit ->
                        SuitChoiceTile(
                            suit = suit,
                            enabled = isHumanChoosing,
                            highlighted = highlightedSuit == suit,
                            onClick = { onSelectSuit(suit) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(Suit.CLUBS, Suit.SPADES).forEach { suit ->
                        SuitChoiceTile(
                            suit = suit,
                            enabled = isHumanChoosing,
                            highlighted = highlightedSuit == suit,
                            onClick = { onSelectSuit(suit) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuitChoiceTile(
    suit: Suit,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (highlighted) 1.09f else 1f,
        animationSpec = spring(dampingRatio = 0.55f),
        label = "suitScale"
    )
    val tint = if (suit.isRed) CardSuitRed else CardSuitBlack
    Surface(
        modifier = modifier
            .scale(scale)
            .height(92.dp)
            .testTag("trump_choice_${suit.name.lowercase()}")
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (highlighted) 3.dp else 1.5.dp,
            color = if (highlighted) GoldBright else GoldPrimary.copy(alpha = 0.65f)
        ),
        shadowElevation = if (highlighted) 12.dp else 4.dp
    ) {
        Box(
            modifier = Modifier.background(
                Brush.verticalGradient(
                    if (highlighted) listOf(GoldBright, IvoryPaper)
                    else listOf(Color(0xFFFFFCF3), IvoryPaper)
                )
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = suit.symbol,
                    fontSize = 36.sp,
                    color = tint,
                    lineHeight = 38.sp
                )
                Text(
                    text = suit.persianName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = LapisDeep
                )
            }
        }
    }
}
