package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.IslimiDivider
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldMuted
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisDeep
import com.example.ui.theme.TurquoiseAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashIntroScreen(
    onFinished: () -> Unit
) {
    val crestScale = remember { Animatable(0.72f) }
    val crestAlpha = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val creditAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "splashGlow")
    val ringRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "ringRot"
    )
    val haloPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "haloPulse"
    )

    LaunchedEffect(Unit) {
        launch {
            crestAlpha.animateTo(1f, tween(520))
        }
        launch {
            crestScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        delay(280)
        launch {
            titleAlpha.animateTo(1f, tween(480))
        }
        delay(240)
        launch {
            creditAlpha.animateTo(1f, tween(520))
        }
        delay(1750)
        onFinished()
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.ic_hokm_foreground_1798487991331)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF124059), Color(0xFF0B2738), LapisDeep)
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onFinished
            )
            .testTag("splash_intro_screen")
    ) {
        // Subtle rotating Shamseh halo rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height * 0.42f)
            val baseR = minOf(size.width, size.height) * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GoldBright.copy(alpha = 0.16f), Color.Transparent),
                    center = c,
                    radius = baseR * 1.45f * haloPulse
                ),
                radius = baseR * 1.45f * haloPulse,
                center = c
            )
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.16f),
                radius = baseR,
                center = c,
                style = Stroke(width = 1.4f)
            )
            drawCircle(
                color = TurquoiseAccent.copy(alpha = 0.18f),
                radius = baseR * 0.84f,
                center = c,
                style = Stroke(width = 1.1f)
            )
            for (i in 0 until 12) {
                val rad = Math.toRadians((ringRotation + i * 30f).toDouble())
                val px = c.x + (cos(rad) * baseR).toFloat()
                val py = c.y + (sin(rad) * baseR).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) GoldBright.copy(alpha = 0.55f) else TurquoiseAccent.copy(alpha = 0.45f),
                    radius = if (i % 2 == 0) 4.2f else 2.8f,
                    center = Offset(px, py)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))

            // Centerpiece royal emblem + title
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .scale(crestScale.value)
                        .alpha(crestAlpha.value)
                        .clip(CircleShape)
                        .background(Color(0xFF0D3043))
                        .border(
                            width = 2.6.dp,
                            brush = Brush.linearGradient(listOf(GoldMuted, GoldBright, GoldPrimary)),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = R.drawable.ic_hokm_foreground_1798487991331,
                        contentDescription = "نشان حکم‌خونه",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.height(22.dp))

                Column(
                    modifier = Modifier.alpha(titleAlpha.value),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "حکم‌خونه",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = GoldBright,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "دورهمی، رفاقت، یک دست حکم!",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryPaper.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    IslimiDivider(modifier = Modifier.fillMaxWidth(0.58f))
                }
            }

            // Dignified creator credit signature
            Surface(
                modifier = Modifier
                    .alpha(creditAlpha.value)
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                color = LapisDeep.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.42f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "طراحی و ساخت",
                        style = MaterialTheme.typography.labelMedium,
                        color = TurquoiseAccent
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "علی مهرآرا",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = GoldBright
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "نسخه ۱.۰",
                        style = MaterialTheme.typography.labelSmall,
                        color = IvoryPaper.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
