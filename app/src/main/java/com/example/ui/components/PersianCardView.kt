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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CardBackDesign
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.model.Suit
import com.example.ui.theme.CardSuitBlack
import com.example.ui.theme.CardSuitRed
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.TurquoiseAccent
import com.example.ui.theme.VazirmatnFontFamily
import kotlin.math.cos
import kotlin.math.sin

/**
 * Standard classic English playing card pip positions in normalized coordinates (x in [0..1], y in [0..1]).
 * Boolean `inverted` rotates bottom-half pips 180 degrees just like real playing cards.
 */
private data class PipSpec(val x: Float, val y: Float, val inverted: Boolean = false)

private fun pipLayoutFor(rank: Rank): List<PipSpec> = when (rank) {
    Rank.TWO -> listOf(
        PipSpec(0.50f, 0.16f),
        PipSpec(0.50f, 0.84f, true)
    )
    Rank.THREE -> listOf(
        PipSpec(0.50f, 0.15f),
        PipSpec(0.50f, 0.50f),
        PipSpec(0.50f, 0.85f, true)
    )
    Rank.FOUR -> listOf(
        PipSpec(0.24f, 0.16f), PipSpec(0.76f, 0.16f),
        PipSpec(0.24f, 0.84f, true), PipSpec(0.76f, 0.84f, true)
    )
    Rank.FIVE -> listOf(
        PipSpec(0.24f, 0.16f), PipSpec(0.76f, 0.16f),
        PipSpec(0.50f, 0.50f),
        PipSpec(0.24f, 0.84f, true), PipSpec(0.76f, 0.84f, true)
    )
    Rank.SIX -> listOf(
        PipSpec(0.24f, 0.16f), PipSpec(0.76f, 0.16f),
        PipSpec(0.24f, 0.50f), PipSpec(0.76f, 0.50f),
        PipSpec(0.24f, 0.84f, true), PipSpec(0.76f, 0.84f, true)
    )
    Rank.SEVEN -> listOf(
        PipSpec(0.24f, 0.15f), PipSpec(0.76f, 0.15f),
        PipSpec(0.50f, 0.32f),
        PipSpec(0.24f, 0.50f), PipSpec(0.76f, 0.50f),
        PipSpec(0.24f, 0.85f, true), PipSpec(0.76f, 0.85f, true)
    )
    Rank.EIGHT -> listOf(
        PipSpec(0.24f, 0.14f), PipSpec(0.76f, 0.14f),
        PipSpec(0.50f, 0.31f),
        PipSpec(0.24f, 0.50f), PipSpec(0.76f, 0.50f),
        PipSpec(0.50f, 0.69f, true),
        PipSpec(0.24f, 0.86f, true), PipSpec(0.76f, 0.86f, true)
    )
    Rank.NINE -> listOf(
        PipSpec(0.24f, 0.13f), PipSpec(0.76f, 0.13f),
        PipSpec(0.24f, 0.38f), PipSpec(0.76f, 0.38f),
        PipSpec(0.50f, 0.50f),
        PipSpec(0.24f, 0.62f, true), PipSpec(0.76f, 0.62f, true),
        PipSpec(0.24f, 0.87f, true), PipSpec(0.76f, 0.87f, true)
    )
    Rank.TEN -> listOf(
        PipSpec(0.24f, 0.12f), PipSpec(0.76f, 0.12f),
        PipSpec(0.50f, 0.25f),
        PipSpec(0.24f, 0.38f), PipSpec(0.76f, 0.38f),
        PipSpec(0.24f, 0.62f, true), PipSpec(0.76f, 0.62f, true),
        PipSpec(0.50f, 0.75f, true),
        PipSpec(0.24f, 0.88f, true), PipSpec(0.76f, 0.88f, true)
    )
    else -> emptyList()
}

private fun DrawScope.drawSuitPip(suit: Suit, center: Offset, radius: Float, color: Color) {
    when (suit) {
        Suit.DIAMONDS -> {
            val p = Path().apply {
                moveTo(center.x, center.y - radius * 1.15f)
                lineTo(center.x + radius * 0.88f, center.y)
                lineTo(center.x, center.y + radius * 1.15f)
                lineTo(center.x - radius * 0.88f, center.y)
                close()
            }
            drawPath(p, color = color)
        }
        Suit.HEARTS -> {
            val r = radius * 1.05f
            val p = Path().apply {
                moveTo(center.x, center.y + r * 0.96f)
                cubicTo(
                    center.x - r * 1.32f, center.y + r * 0.12f,
                    center.x - r * 1.05f, center.y - r * 1.05f,
                    center.x, center.y - r * 0.34f
                )
                cubicTo(
                    center.x + r * 1.05f, center.y - r * 1.05f,
                    center.x + r * 1.32f, center.y + r * 0.12f,
                    center.x, center.y + r * 0.96f
                )
                close()
            }
            drawPath(p, color = color)
        }
        Suit.SPADES -> {
            val r = radius * 1.02f
            val p = Path().apply {
                moveTo(center.x, center.y - r * 1.08f)
                cubicTo(
                    center.x + r * 1.25f, center.y - r * 0.05f,
                    center.x + r * 1.08f, center.y + r * 0.86f,
                    center.x + r * 0.14f, center.y + r * 0.44f
                )
                lineTo(center.x + r * 0.34f, center.y + r * 1.02f)
                lineTo(center.x - r * 0.34f, center.y + r * 1.02f)
                lineTo(center.x - r * 0.14f, center.y + r * 0.44f)
                cubicTo(
                    center.x - r * 1.08f, center.y + r * 0.86f,
                    center.x - r * 1.25f, center.y - r * 0.05f,
                    center.x, center.y - r * 1.08f
                )
                close()
            }
            drawPath(p, color = color)
        }
        Suit.CLUBS -> {
            val r = radius * 0.48f
            drawCircle(color = color, radius = r * 1.02f, center = Offset(center.x, center.y - r * 0.96f))
            drawCircle(color = color, radius = r * 0.98f, center = Offset(center.x - r * 0.92f, center.y + r * 0.18f))
            drawCircle(color = color, radius = r * 0.98f, center = Offset(center.x + r * 0.92f, center.y + r * 0.18f))
            // Smooth center fill & stem
            drawCircle(color = color, radius = r * 0.56f, center = Offset(center.x, center.y + r * 0.05f))
            val stem = Path().apply {
                moveTo(center.x - r * 0.24f, center.y + r * 0.45f)
                lineTo(center.x + r * 0.24f, center.y + r * 0.45f)
                lineTo(center.x + r * 0.52f, center.y + radius * 1.04f)
                lineTo(center.x - r * 0.52f, center.y + radius * 1.04f)
                close()
            }
            drawPath(stem, color = color)
        }
    }
}

@Composable
fun PlayingCardFront(
    card: PlayingCard,
    modifier: Modifier = Modifier,
    width: Dp = 70.dp,
    height: Dp = 104.dp,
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
        isTrump -> GoldPrimary.copy(alpha = 0.95f)
        else -> Color(0xFFCBBFA6)
    }
    val borderWidth = if (isSelected || isHinted) 2.5.dp else if (isTrump) 1.7.dp else 1.dp

    val scaleFactor = (width.value / 70f).coerceIn(0.62f, 1.85f)
    val isTen = card.rank == Rank.TEN
    val cornerRankSp = ((if (isTen) 13.5f else 15.5f) * scaleFactor).sp
    val cornerRadius = (9.5f * scaleFactor).dp

    // Force LTR layout inside card face so classic English corners always stay crisp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                                Color(0xFFFFFFFF),
                                Color(0xFFFFFDF8),
                                IvoryPaper
                            )
                        )
                    )
            ) {
                // Subtle golden inner border for Trump cards
                if (isTrump) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.5.dp)
                            .border(
                                width = 0.9.dp,
                                color = GoldPrimary.copy(alpha = 0.65f),
                                shape = RoundedCornerShape((cornerRadius.value - 2f).coerceAtLeast(3f).dp)
                            )
                    )
                }

                // Top-left classic English corner index (Rank + crisp vector Suit)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = (3.5f * scaleFactor).dp, top = (3f * scaleFactor).dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = card.rank.latinShort,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = cornerRankSp,
                        letterSpacing = if (isTen) (-1.1f).sp else 0.sp,
                        color = suitColor,
                        lineHeight = cornerRankSp
                    )
                    Canvas(modifier = Modifier.size((9.5f * scaleFactor).dp)) {
                        drawSuitPip(card.suit, Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.48f, suitColor)
                    }
                }

                // Bottom-right classic English corner index (rotated 180° just like a real card!)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = (3.5f * scaleFactor).dp, bottom = (3f * scaleFactor).dp)
                        .graphicsLayer { rotationZ = 180f },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = card.rank.latinShort,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Black,
                        fontSize = cornerRankSp,
                        letterSpacing = if (isTen) (-1.1f).sp else 0.sp,
                        color = suitColor,
                        lineHeight = cornerRankSp
                    )
                    Canvas(modifier = Modifier.size((9.5f * scaleFactor).dp)) {
                        drawSuitPip(card.suit, Offset(size.width / 2f, size.height / 2f), size.minDimension * 0.48f, suitColor)
                    }
                }

                // Center Face Artwork — Authentic English Pip Counts & Court Frames
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = (14.5f * scaleFactor).dp,
                            end = (14.5f * scaleFactor).dp,
                            top = (11f * scaleFactor).dp,
                            bottom = (11f * scaleFactor).dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when (card.rank) {
                        Rank.ACE -> {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val c = Offset(size.width / 2f, size.height / 2f)
                                val aceR = minOf(size.width, size.height) * 0.48f
                                if (card.suit == Suit.SPADES) {
                                    // Iconic ornate Ace of Spades ring
                                    drawCircle(GoldPrimary.copy(alpha = 0.25f), aceR * 1.18f, c)
                                    drawCircle(GoldPrimary.copy(alpha = 0.85f), aceR * 1.18f, c, style = Stroke(2f))
                                    drawCircle(suitColor.copy(alpha = 0.16f), aceR * 1.00f, c, style = Stroke(1.2f))
                                } else {
                                    drawCircle(suitColor.copy(alpha = 0.08f), aceR * 1.12f, c)
                                }
                                drawSuitPip(card.suit, c, aceR * 0.92f, suitColor)
                            }
                        }

                        Rank.JACK, Rank.QUEEN, Rank.KING -> {
                            val accentBg = if (card.suit.isRed) Color(0xFFFDF0F1) else Color(0xFFEDF2F7)
                            val frameBorder = if (card.suit.isRed) Color(0xFFC42034) else Color(0xFF1E3A5F)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape((5f * scaleFactor).dp))
                                    .background(accentBg)
                                    .border(
                                        width = 1.2.dp,
                                        color = GoldPrimary.copy(alpha = 0.9f),
                                        shape = RoundedCornerShape((5f * scaleFactor).dp)
                                    )
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Crisp inner court rectangle
                                    drawRoundRect(
                                        color = frameBorder.copy(alpha = 0.4f),
                                        topLeft = Offset(3f, 3f),
                                        size = Size(size.width - 6f, size.height - 6f),
                                        cornerRadius = CornerRadius(4f, 4f),
                                        style = Stroke(1f)
                                    )
                                    // Decorative royal diamond crest behind letter
                                    val cx = size.width / 2f
                                    val cy = size.height / 2f
                                    val crest = Path().apply {
                                        moveTo(cx, cy - size.height * 0.28f)
                                        lineTo(cx + size.width * 0.34f, cy)
                                        lineTo(cx, cy + size.height * 0.28f)
                                        lineTo(cx - size.width * 0.34f, cy)
                                        close()
                                    }
                                    drawPath(crest, color = GoldPrimary.copy(alpha = 0.24f))
                                    drawPath(crest, color = GoldPrimary.copy(alpha = 0.75f), style = Stroke(1.1f))

                                    // Small crown at top for K/Q, shield bar for J
                                    if (card.rank == Rank.KING || card.rank == Rank.QUEEN) {
                                        val cw = size.width * 0.40f
                                        val ch = size.height * 0.09f
                                        val topY = size.height * 0.14f
                                        val crown = Path().apply {
                                            moveTo(cx - cw / 2f, topY + ch)
                                            lineTo(cx - cw / 2f, topY)
                                            lineTo(cx - cw / 6f, topY + ch * 0.55f)
                                            lineTo(cx, topY - ch * 0.25f)
                                            lineTo(cx + cw / 6f, topY + ch * 0.55f)
                                            lineTo(cx + cw / 2f, topY)
                                            lineTo(cx + cw / 2f, topY + ch)
                                            close()
                                        }
                                        drawPath(crown, color = GoldPrimary)
                                    }

                                    // Top-left & bottom-right mini suit pips inside court frame
                                    drawSuitPip(card.suit, Offset(size.width * 0.22f, size.height * 0.17f), size.width * 0.14f, suitColor)
                                    rotate(180f, Offset(size.width * 0.78f, size.height * 0.83f)) {
                                        drawSuitPip(card.suit, Offset(size.width * 0.78f, size.height * 0.83f), size.width * 0.14f, suitColor)
                                    }
                                }

                                // Bold classic English court monogram (J / Q / K)
                                Text(
                                    text = card.rank.latinShort,
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Black,
                                    fontSize = (28f * scaleFactor).sp,
                                    color = suitColor,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }

                        else -> {
                            // Standard exact-count playing card pips (2..10)!
                            val pips = pipLayoutFor(card.rank)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val pipR = when {
                                    card.rank.value <= 3 -> size.width * 0.23f
                                    card.rank.value <= 6 -> size.width * 0.19f
                                    card.rank.value <= 8 -> size.width * 0.175f
                                    else -> size.width * 0.16f
                                }
                                pips.forEach { spec ->
                                    val pt = Offset(size.width * spec.x, size.height * spec.y)
                                    if (spec.inverted) {
                                        rotate(180f, pt) {
                                            drawSuitPip(card.suit, pt, pipR, suitColor)
                                        }
                                    } else {
                                        drawSuitPip(card.suit, pt, pipR, suitColor)
                                    }
                                }
                            }
                        }
                    }
                }

                // Tiny trump crown indicator dot at top-right corner
                if (isTrump) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = (4f * scaleFactor).dp, end = (4f * scaleFactor).dp)
                            .size((7.5f * scaleFactor).dp)
                            .background(GoldPrimary, CircleShape)
                            .border(0.7.dp, Color(0xFF7A5A1E), CircleShape)
                    )
                }

                // Optional color-blind suit indicator
                if (colorBlindMode) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = (3.5f * scaleFactor).dp, bottom = (3f * scaleFactor).dp)
                            .background(suitColor.copy(alpha = 0.14f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 3.dp)
                    ) {
                        Text(
                            text = card.suit.colorBlindTag,
                            fontFamily = VazirmatnFontFamily,
                            fontSize = (8f * scaleFactor).sp,
                            fontWeight = FontWeight.Bold,
                            color = suitColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayingCardBack(
    design: CardBackDesign,
    modifier: Modifier = Modifier,
    width: Dp = 70.dp,
    height: Dp = 104.dp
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
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(primary, secondary, primary),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height)
                ),
                cornerRadius = CornerRadius(8f, 8f)
            )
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
                    drawCircle(primary, minDim * 0.25f, Offset(cx, cy))
                    drawCircle(accent, minDim * 0.25f, Offset(cx, cy), style = Stroke(1.6f))
                    drawCircle(accent.copy(alpha = 0.85f), minDim * 0.1f, Offset(cx, cy))
                }

                CardBackDesign.PERSIAN_MINIATURE -> {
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
