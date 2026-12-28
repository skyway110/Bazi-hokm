package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AvatarReaction
import com.example.model.CharacterProfile
import com.example.model.Gender
import com.example.model.OutfitStyle
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.LapisElevated
import com.example.ui.theme.TurquoiseAccent

@Composable
fun CharacterPortrait(
    profile: CharacterProfile,
    outfit: OutfitStyle,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    reaction: AvatarReaction = AvatarReaction.IDLE,
    isActiveTurn: Boolean = false,
    isHakem: Boolean = false,
    isPartner: Boolean = false,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "avatarLife")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "breath"
    )
    val blink by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3800), RepeatMode.Restart),
        label = "blink"
    )

    val ringColor = when {
        isActiveTurn -> GoldBright
        reaction == AvatarReaction.CELEBRATING || reaction == AvatarReaction.HAPPY -> TurquoiseAccent
        isPartner -> TurquoiseAccent.copy(alpha = 0.7f)
        else -> GoldPrimary.copy(alpha = 0.45f)
    }

    val yBounce = if (animate) {
        when (reaction) {
            AvatarReaction.HAPPY, AvatarReaction.CELEBRATING -> (-3f * breath).dp
            else -> (-1.2f * breath).dp
        }
    } else 0.dp

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .offset(y = yBounce)
                .size(size)
                .background(Color(outfit.primaryHex).copy(alpha = 0.35f), CircleShape)
                .border(
                    width = if (isActiveTurn) 3.dp else 1.8.dp,
                    color = ringColor,
                    shape = CircleShape
                )
        ) {
            Canvas(modifier = Modifier.size(size).padding(3.dp)) {
                val w = this.size.width
                val h = this.size.height
                val cx = w / 2f
                val skin = Color(profile.skinToneHex)
                val hair = Color(profile.hairColorHex)
                val coat = Color(outfit.primaryHex)
                val trim = Color(outfit.accentHex)

                // Soft circular backdrop
                drawCircle(color = coat.copy(alpha = 0.55f), radius = w / 2f)

                // Shoulders / Traditional outfit
                val shoulderPath = Path().apply {
                    moveTo(w * 0.10f, h * 0.98f)
                    quadraticTo(cx, h * 0.58f, w * 0.90f, h * 0.98f)
                    close()
                }
                drawPath(shoulderPath, color = coat)
                drawPath(shoulderPath, color = trim.copy(alpha = 0.75f), style = Stroke(width = 2f))

                // Neck
                drawRect(
                    color = skin,
                    topLeft = Offset(cx - w * 0.08f, h * 0.56f),
                    size = Size(w * 0.16f, h * 0.16f)
                )

                // Hijab / Scarf drape behind for female characters
                if (profile.gender == Gender.FEMALE) {
                    drawOval(
                        color = trim.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.20f, h * 0.13f),
                        size = Size(w * 0.60f, h * 0.58f)
                    )
                }

                // Face
                drawOval(
                    color = skin,
                    topLeft = Offset(w * 0.28f, h * 0.22f),
                    size = Size(w * 0.44f, h * 0.42f)
                )

                // Hair
                if (profile.gender == Gender.MALE) {
                    val hairPath = Path().apply {
                        moveTo(w * 0.26f, h * 0.36f)
                        quadraticTo(cx, h * 0.10f, w * 0.74f, h * 0.36f)
                        quadraticTo(cx, h * 0.24f, w * 0.26f, h * 0.36f)
                        close()
                    }
                    drawPath(hairPath, color = hair)
                    // Subtle Iranian beard/mustache trim for a warm look
                    drawArc(
                        color = hair.copy(alpha = 0.65f),
                        startAngle = 15f,
                        sweepAngle = 150f,
                        useCenter = false,
                        topLeft = Offset(w * 0.31f, h * 0.42f),
                        size = Size(w * 0.38f, h * 0.22f),
                        style = Stroke(width = w * 0.055f, cap = StrokeCap.Round)
                    )
                } else {
                    drawArc(
                        color = hair,
                        startAngle = 200f,
                        sweepAngle = 140f,
                        useCenter = true,
                        topLeft = Offset(w * 0.29f, h * 0.22f),
                        size = Size(w * 0.42f, h * 0.18f)
                    )
                }

                // Expressive eyes (with subtle blinking!)
                val isBlinking = animate && blink > 0.94f
                val eyeShiftX = if (reaction == AvatarReaction.LOOKING_PARTNER) w * 0.03f else 0f
                val eyeY = h * 0.40f
                if (isBlinking || reaction == AvatarReaction.CELEBRATING) {
                    drawLine(hair, Offset(w * 0.38f, eyeY), Offset(w * 0.45f, eyeY), strokeWidth = 2.2f, cap = StrokeCap.Round)
                    drawLine(hair, Offset(w * 0.55f, eyeY), Offset(w * 0.62f, eyeY), strokeWidth = 2.2f, cap = StrokeCap.Round)
                } else {
                    drawCircle(hair, w * 0.032f, Offset(w * 0.41f + eyeShiftX, eyeY))
                    drawCircle(hair, w * 0.032f, Offset(w * 0.59f + eyeShiftX, eyeY))
                }

                // Mouth reaction
                val mouthColor = Color(0xFF7D3C36)
                when (reaction) {
                    AvatarReaction.HAPPY, AvatarReaction.CELEBRATING, AvatarReaction.PROUD_HAKEM -> {
                        drawArc(
                            color = mouthColor,
                            startAngle = 10f,
                            sweepAngle = 160f,
                            useCenter = false,
                            topLeft = Offset(cx - w * 0.10f, h * 0.45f),
                            size = Size(w * 0.20f, h * 0.11f),
                            style = Stroke(width = 2.3f, cap = StrokeCap.Round)
                        )
                    }
                    AvatarReaction.DISAPPOINTED -> {
                        drawArc(
                            color = mouthColor,
                            startAngle = 200f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - w * 0.09f, h * 0.50f),
                            size = Size(w * 0.18f, h * 0.09f),
                            style = Stroke(width = 2.2f, cap = StrokeCap.Round)
                        )
                    }
                    else -> {
                        drawLine(
                            mouthColor,
                            Offset(cx - w * 0.07f, h * 0.51f),
                            Offset(cx + w * 0.07f, h * 0.51f),
                            strokeWidth = 2f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            // Living tea glass or pistachio animation overlay
            if (reaction == AvatarReaction.DRINKING_TEA) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = (-4 - (breath * 5f)).dp),
                    shape = CircleShape,
                    color = Color(0xEE17384D),
                    border = BorderStroke(1.dp, GoldPrimary)
                ) {
                    Text(
                        text = "چای",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = GoldBright,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            } else if (reaction == AvatarReaction.EATING_PISTACHIO) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 6.dp, y = (-3 - (breath * 3f)).dp),
                    shape = CircleShape,
                    color = Color(0xEE14532D),
                    border = BorderStroke(1.dp, GoldPrimary)
                ) {
                    Text(
                        text = "پسته",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = IvoryPaper,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Hakem royal crown badge
        if (isHakem) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-8).dp),
                shape = RoundedCornerShape(8.dp),
                color = GoldPrimary,
                border = BorderStroke(1.dp, IvoryPaper)
            ) {
                Text(
                    text = "حاکم",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = LapisDeep,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun CharacterSpeechBubble(
    visible: Boolean,
    text: String,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.85f),
        exit = fadeOut(tween(260)) + scaleOut(tween(200), targetScale = 0.85f),
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 175.dp),
            shape = RoundedCornerShape(14.dp),
            color = IvoryPaper.copy(alpha = 0.96f),
            border = BorderStroke(1.2.dp, GoldPrimary),
            shadowElevation = 8.dp
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = LapisDeep,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun PlayerSeatBadge(
    profile: CharacterProfile,
    outfit: OutfitStyle,
    cardsCount: Int,
    reaction: AvatarReaction,
    isActiveTurn: Boolean,
    isHakem: Boolean,
    isPartner: Boolean,
    compact: Boolean = false,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CharacterPortrait(
            profile = profile,
            outfit = outfit,
            size = if (compact) 46.dp else 54.dp,
            reaction = reaction,
            isActiveTurn = isActiveTurn,
            isHakem = isHakem,
            isPartner = isPartner,
            animate = animate
        )
        Spacer(Modifier.height(3.dp))
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (isActiveTurn) GoldPrimary else LapisElevated.copy(alpha = 0.92f),
            border = BorderStroke(
                width = 0.9.dp,
                color = if (isPartner) TurquoiseAccent else GoldPrimary.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isActiveTurn) LapisDeep else IvoryPaper,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "(${cardsCount.toPersianDigits()})",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isActiveTurn) LapisDeep.copy(alpha = 0.85f) else GoldBright
                )
            }
        }
    }
}
