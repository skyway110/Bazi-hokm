package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardBackDesign
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlayingCardFront(
    card: PlayingCard,
    modifier: Modifier = Modifier,
    width: Dp = 62.dp,
    height: Dp = 90.dp,
    isTrump: Boolean = false,
    isLegal: Boolean = true,
    isSelected: Boolean = false,
    isHinted: Boolean = false,
    colorBlindMode: Boolean = false
) {
    val suitColor = if (card.suit.isRed) {
        if (colorBlindMode) Color(0xFFD32F2F) else CardSuitRed
    } else {
        if (colorBlindMode) Color(0xFF0D2B45) else CardSuitBlack
    }

    val pulse = if (isHinted) {
        val t = rememberInfiniteTransition(label = "hintPulse")
        val v by t.animateFloat(
            initialValue = 0.55f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "hintAlpha"
        )
        v
    } else 1f

    val borderColor = when {
        isHinted -> TurquoiseAccent.copy(alpha = pulse)
        isSelected -> GoldBright
        isTrump -> GoldPrimary.copy(alpha = 0.9f)
        else -> Color(0xFFD8CCB4)
    }
    val borderWidth = if (isSelected || isHinted) 2.5.dp else if (isTrump) 1.6.dp else 1.dp

    val scaleFactor = (width.value / 62f).coerceIn(0.62f, 1.85f)
    val cornerRankSp = (12.5f * scaleFactor).sp
    val cornerSuitSp = (11f * scaleFactor).sp
    val centerSuitSp = (27f * scaleFactor).sp
    val cornerRadius = (9f * scaleFactor).dp

    Surface(
        modifier = modifier
            .width(width)
            .height(height)
            .alpha(if (isLegal) 1f else 0.45f)
            .shadow(
                elevation = if (isSelected || isHinted) 12.dp else 5.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = if (isHinted) TurquoiseAccent else Color.Black
            )
            .semantics { contentDescription = card.displayTitle },
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFFFFCF4),
                            IvoryPaper,
                            Color(0xFFF3E8D0)
                        )
                    )
                )
        ) {
            // Subtle inner gilt hairline for Trump cards
            if (isTrump) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .border(
                            width = 0.8.dp,
                            color = GoldPrimary.copy(alpha = 0.55f),
                            shape = RoundedCornerShape((cornerRadius.value - 2f).coerceAtLeast(3f).dp)
                        )
                )
            }

            // Top-left corner pip (using absolute visual layout)
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = (4.5f * scaleFactor).dp, top = (3f * scaleFactor).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.rank.label,
                    fontFamily = VazirmatnFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = cornerRankSp,
                    color = suitColor,
                    lineHeight = cornerRankSp
                )
                Text(
                    text = card.suit.symbol,
                    fontSize = cornerSuitSp,
                    color = suitColor,
                    lineHeight = cornerSuitSp
                )
            }

            // Bottom-right corner pip
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = (4.5f * scaleFactor).dp, bottom = (3f * scaleFactor).dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = card.suit.symbol,
                    fontSize = cornerSuitSp,
                    color = suitColor,
                    lineHeight = cornerSuitSp
                )
                Text(
                    text = card.rank.label,
                    fontFamily = VazirmatnFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = cornerRankSp,
                    color = suitColor,
                    lineHeight = cornerRankSp
                )
            }

            // Center artwork
            Box(
                modifier = Modifier.align(Alignment.Center),
                contentAlignment = Alignment.Center
            ) {
                when (card.rank) {
                    Rank.ACE -> {
                        // Royal Persian Medallion Ace
                        Box(
                            modifier = Modifier
                                .size((36f * scaleFactor).dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(GoldBright.copy(alpha = 0.35f), Color.Transparent)
                                    ),
                                    CircleShape
                                )
                                .border(1.2.dp, GoldPrimary.copy(alpha = 0.7f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = card.suit.symbol,
                                fontSize = (28f * scaleFactor).sp,
                                color = suitColor
                            )
                        }
                    }
                    Rank.JACK, Rank.QUEEN, Rank.KING -> {
                        val badgeColor = if (card.suit.isRed) Color(0xFFFCE8EA) else Color(0xFFE6EEF3)
                        Box(
                            modifier = Modifier
                                .size(width = (32f * scaleFactor).dp, height = (44f * scaleFactor).dp)
                                .clip(RoundedCornerShape((6f * scaleFactor).dp))
                                .background(badgeColor)
                                .border(1.dp, GoldPrimary.copy(alpha = 0.8f), RoundedCornerShape((6f * scaleFactor).dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = card.suit.symbol,
                                    fontSize = (18f * scaleFactor).sp,
                                    color = suitColor,
                                    lineHeight = (19f * scaleFactor).sp
                                )
                                Text(
                                    text = card.rank.persianName,
                                    fontFamily = VazirmatnFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (8.5f * scaleFactor).sp,
                                    color = suitColor,
                                    textAlign = TextAlign.Center,
                                    lineHeight = (9.5f * scaleFactor).sp
                                )
                            }
                        }
                    }
                    else -> {
                        Text(
                            text = card.suit.symbol,
                            fontSize = centerSuitSp,
                            color = suitColor.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Tiny trump crown dot at top end
            if (isTrump) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = (4f * scaleFactor).dp, end = (4f * scaleFactor).dp)
                        .size((7f * scaleFactor).dp)
                        .background(GoldPrimary, CircleShape)
                        .border(0.6.dp, Color(0xFF7A5A1E), CircleShape)
                )
            }

            // Optional color-blind suit letter pill
            if (colorBlindMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = (4f * scaleFactor).dp, bottom = (3f * scaleFactor).dp)
                        .background(suitColor.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 3.dp)
                ) {
                    Text(
                        text = card.suit.colorBlindTag,
                        fontFamily = VazirmatnFontFamily,
                        fontSize = (8.5f * scaleFactor).sp,
                        fontWeight = FontWeight.Bold,
                        color = suitColor
                    )
                }
            }
        }
    }
}

@Composable
fun PlayingCardBack(
    design: CardBackDesign,
    modifier: Modifier = Modifier,
    width: Dp = 62.dp,
    height: Dp = 90.dp
) {
    val primary = Color(design.primaryHex)
    val secondary = Color(design.secondaryHex)
    val accent = Color(design.accentHex)
    val cornerRadius = (width.value * 0.14f).coerceIn(5f, 16f).dp

    Surface(
        modifier = modifier
            .width(width)
            .height(height)
            .shadow(4.dp, RoundedCornerShape(cornerRadius)),
        shape = RoundedCornerShape(cornerRadius),
        color = IvoryPaper,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.85f))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.5.dp)
                .clip(RoundedCornerShape((cornerRadius.value - 2f).coerceAtLeast(3f).dp))
        ) {
            // Base rich Persian enamel gradient
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primary, secondary, primary),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(8f, 8f)
            )
            // Outer ornate gold border
            drawRoundRect(
                color = accent,
                topLeft = Offset(3f, 3f),
                size = Size(size.width - 6f, size.height - 6f),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(width = 1.6f)
            )
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = minOf(size.width, size.height)

            when (design) {
                CardBackDesign.ISLIMI -> {
                    // Arabesque diamond + 8-point rosette
                    val r = minDim * 0.34f
                    drawCircle(accent.copy(alpha = 0.25f), r, Offset(cx, cy))
                    drawCircle(accent, r, Offset(cx, cy), style = Stroke(1.4f))
                    for (i in 0 until 8) {
                        rotate(i * 45f, Offset(cx, cy)) {
                            val petal = Path().apply {
                                moveTo(cx, cy - r * 0.2f)
                                quadraticTo(cx + r * 0.35f, cy - r * 0.75f, cx, cy - r * 1.15f)
                                quadraticTo(cx - r * 0.35f, cy - r * 0.75f, cx, cy - r * 0.2f)
                                close()
                            }
                            drawPath(petal, color = accent.copy(alpha = 0.78f), style = Stroke(1.1f))
                        }
                    }
                    drawCircle(accent, r * 0.22f, Offset(cx, cy))
                }

                CardBackDesign.ESFAHAN_TILE -> {
                    // Diagonal tilework lattice + turquoise star
                    val step = minDim * 0.28f
                    var y = 0f
                    while (y < size.height + step) {
                        var x = 0f
                        while (x < size.width + step) {
                            val p = Path().apply {
                                moveTo(x, y - step / 2f)
                                lineTo(x + step / 2f, y)
                                lineTo(x, y + step / 2f)
                                lineTo(x - step / 2f, y)
                                close()
                            }
                            drawPath(p, color = accent.copy(alpha = 0.38f), style = Stroke(1f))
                            x += step
                        }
                        y += step
                    }
                    // Central Shamseh
                    drawCircle(primary, minDim * 0.25f, Offset(cx, cy))
                    drawCircle(accent, minDim * 0.25f, Offset(cx, cy), style = Stroke(1.6f))
                    drawCircle(accent.copy(alpha = 0.85f), minDim * 0.1f, Offset(cx, cy))
                }

                CardBackDesign.PERSIAN_MINIATURE -> {
                    // Arched mihrab frame with golden sun dome
                    val arch = Path().apply {
                        moveTo(size.width * 0.16f, size.height * 0.84f)
                        lineTo(size.width * 0.16f, size.height * 0.34f)
                        quadraticTo(cx, size.height * 0.08f, size.width * 0.84f, size.height * 0.34f)
                        lineTo(size.width * 0.84f, size.height * 0.84f)
                        close()
                    }
                    drawPath(arch, color = accent.copy(alpha = 0.22f))
                    drawPath(arch, color = accent, style = Stroke(1.6f))
                    drawCircle(accent.copy(alpha = 0.75f), minDim * 0.16f, Offset(cx, size.height * 0.42f))
                    drawCircle(primary, minDim * 0.10f, Offset(cx, size.height * 0.42f))
                }

                CardBackDesign.ANCIENT_GEO -> {
                    // Persepolis 12-ray sun lotus
                    for (i in 0 until 12) {
                        val angle = i * (Math.PI * 2 / 12)
                        val ex = cx + (cos(angle) * minDim * 0.38f).toFloat()
                        val ey = cy + (sin(angle) * minDim * 0.38f).toFloat()
                        drawLine(accent.copy(alpha = 0.7f), Offset(cx, cy), Offset(ex, ey), strokeWidth = 1.4f)
                    }
                    drawCircle(primary, minDim * 0.17f, Offset(cx, cy))
                    drawCircle(accent, minDim * 0.17f, Offset(cx, cy), style = Stroke(1.6f))
                    drawCircle(accent, minDim * 0.38f, Offset(cx, cy), style = Stroke(1.2f))
                }

                CardBackDesign.FLORAL_GOLOMORGH -> {
                    // Delicate blossoms and golden leaves
                    val ringR = minDim * 0.30f
                    for (i in 0 until 6) {
                        val a = i * (Math.PI * 2 / 6)
                        val px = cx + (cos(a) * ringR).toFloat()
                        val py = cy + (sin(a) * ringR).toFloat()
                        drawCircle(accent.copy(alpha = 0.78f), minDim * 0.08f, Offset(px, py))
                        drawCircle(secondary, minDim * 0.03f, Offset(px, py))
                    }
                    drawCircle(Color(0xFFFFD166), minDim * 0.11f, Offset(cx, cy))
                    drawCircle(accent, minDim * 0.19f, Offset(cx, cy), style = Stroke(1.1f))
                }

                CardBackDesign.ROYAL_GOLD -> {
                    // Double gold crown medallions
                    val boxW = size.width * 0.62f
                    val boxH = size.height * 0.68f
                    drawRoundRect(
                        color = accent.copy(alpha = 0.9f),
                        topLeft = Offset(cx - boxW / 2f, cy - boxH / 2f),
                        size = Size(boxW, boxH),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(2.2f)
                    )
                    val crown = Path().apply {
                        moveTo(cx - minDim * 0.24f, cy + minDim * 0.10f)
                        lineTo(cx - minDim * 0.20f, cy - minDim * 0.10f)
                        lineTo(cx - minDim * 0.09f, cy + minDim * 0.02f)
                        lineTo(cx, cy - minDim * 0.18f)
                        lineTo(cx + minDim * 0.09f, cy + minDim * 0.02f)
                        lineTo(cx + minDim * 0.20f, cy - minDim * 0.10f)
                        lineTo(cx + minDim * 0.24f, cy + minDim * 0.10f)
                        close()
                    }
                    drawPath(crown, color = accent)
                }

                CardBackDesign.PERSIAN_CARPET -> {
                    // Classic Tabriz Toranj medallion
                    val toranj = Path().apply {
                        moveTo(cx, size.height * 0.16f)
                        quadraticTo(size.width * 0.78f, cy, cx, size.height * 0.84f)
                        quadraticTo(size.width * 0.22f, cy, cx, size.height * 0.16f)
                        close()
                    }
                    drawPath(toranj, color = Color(0xFF0E3446))
                    drawPath(toranj, color = accent, style = Stroke(1.8f))
                    val inner = Path().apply {
                        moveTo(cx, size.height * 0.30f)
                        lineTo(size.width * 0.66f, cy)
                        lineTo(cx, size.height * 0.70f)
                        lineTo(size.width * 0.34f, cy)
                        close()
                    }
                    drawPath(inner, color = accent.copy(alpha = 0.85f))
                    drawCircle(primary, minDim * 0.08f, Offset(cx, cy))
                }

                CardBackDesign.MODERN_ART -> {
                    // Sleek diagonal Persian-modernist gold ribbons
                    drawLine(accent.copy(alpha = 0.8f), Offset(0f, size.height * 0.22f), Offset(size.width, size.height * 0.50f), 3.5f)
                    drawLine(accent.copy(alpha = 0.5f), Offset(0f, size.height * 0.42f), Offset(size.width, size.height * 0.70f), 2.2f)
                    drawLine(accent.copy(alpha = 0.9f), Offset(size.width, size.height * 0.22f), Offset(0f, size.height * 0.78f), 2.0f)
                    drawCircle(accent, minDim * 0.16f, Offset(cx, cy), style = Stroke(2.4f))
                    drawCircle(Color(0xFF17B9A8), minDim * 0.07f, Offset(cx, cy))
                }
            }
        }
    }
}
