package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.model.GameEnvironment
import kotlin.math.cos
import kotlin.math.sin

fun environmentDrawableRes(env: GameEnvironment): Int? = when (env) {
    GameEnvironment.TRADITIONAL_HOUSE -> R.drawable.img_env_traditional_house_1798487991383
    GameEnvironment.PERSIAN_GARDEN -> R.drawable.img_env_persian_garden_1798487992563
    GameEnvironment.YALDA_NIGHT -> R.drawable.img_env_yalda_night_1798487991155
    GameEnvironment.TRADITIONAL_CAFE -> R.drawable.img_env_cafe_modern_1798487991770
    GameEnvironment.MODERN_LIVING, GameEnvironment.COURTYARD_NOWRUZ -> null
}

@Composable
fun EnvironmentBackdrop(
    environment: GameEnvironment,
    modifier: Modifier = Modifier,
    darkenAlpha: Float = 0.45f,
    animateAmbience: Boolean = true
) {
    val resId = environmentDrawableRes(environment)
    val transition = rememberInfiniteTransition(label = "envAmbience")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (resId != null) {
            val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
            AsyncImage(
                model = resId,
                contentDescription = environment.title,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Crafted atmospheric artwork for Modern Luxury Living Room & Nowruz Haft-Seen Courtyard
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (environment) {
                    GameEnvironment.MODERN_LIVING -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0E1B2A), Color(0xFF1A2F42), Color(0xFF0B141D))
                            )
                        )
                        // Warm architectural cove lighting strips
                        drawRect(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color(0x44F2C97D), Color.Transparent)
                            ),
                            topLeft = Offset(0f, size.height * 0.14f),
                            size = Size(size.width, 16f)
                        )
                        // Subtle geometric Persian-modern arches
                        val cx = size.width / 2f
                        val archW = size.width * 0.72f
                        val arch = Path().apply {
                            moveTo(cx - archW / 2f, size.height)
                            lineTo(cx - archW / 2f, size.height * 0.25f)
                            quadraticTo(cx, size.height * 0.04f, cx + archW / 2f, size.height * 0.25f)
                            lineTo(cx + archW / 2f, size.height)
                        }
                        drawPath(arch, color = Color(0x28F2C97D), style = Stroke(width = 3f))
                        drawCircle(
                            Brush.radialGradient(
                                listOf(Color(0x33F2C97D), Color.Transparent),
                                center = Offset(cx, size.height * 0.26f),
                                radius = size.width * 0.65f
                            ),
                            radius = size.width * 0.65f,
                            center = Offset(cx, size.height * 0.26f)
                        )
                    }

                    GameEnvironment.COURTYARD_NOWRUZ -> {
                        drawRect(
                            Brush.verticalGradient(
                                listOf(Color(0xFF134E5E), Color(0xFF1D6E68), Color(0xFF0D2E2A))
                            )
                        )
                        // Spring blossom glow
                        drawCircle(
                            Brush.radialGradient(
                                listOf(Color(0x44FFD166), Color.Transparent),
                                center = Offset(size.width * 0.5f, size.height * 0.20f),
                                radius = size.width * 0.75f
                            ),
                            radius = size.width * 0.75f,
                            center = Offset(size.width * 0.5f, size.height * 0.20f)
                        )
                        // Stylized Esfahan arch silhouette
                        val archW = size.width * 0.85f
                        val cx = size.width / 2f
                        val arch = Path().apply {
                            moveTo(cx - archW / 2f, size.height * 0.85f)
                            lineTo(cx - archW / 2f, size.height * 0.26f)
                            quadraticTo(cx, size.height * 0.05f, cx + archW / 2f, size.height * 0.26f)
                            lineTo(cx + archW / 2f, size.height * 0.85f)
                        }
                        drawPath(arch, color = Color(0x35FFD166), style = Stroke(width = 4f))
                        // Subtle floating Nowruz blossom petals
                        if (animateAmbience) {
                            for (i in 0 until 12) {
                                val x = ((i * 89 + phase * size.width * 0.3f) % size.width)
                                val y = ((i * 127 + phase * size.height) % size.height)
                                drawCircle(
                                    color = if (i % 2 == 0) Color(0x66F8BBD0) else Color(0x55FFD166),
                                    radius = 4f + (i % 3) * 2f,
                                    center = Offset(x, y)
                                )
                            }
                        }
                    }

                    else -> {}
                }
            }
        }

        // Warm vignette for high card readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = darkenAlpha * 0.65f),
                            Color.Black.copy(alpha = darkenAlpha.coerceAtMost(0.88f))
                        )
                    )
                )
        )

        // Subtle living ambient motes / candlelight / steam shimmer
        if (animateAmbience) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val glowColor = when (environment) {
                    GameEnvironment.YALDA_NIGHT -> Color(0x55FFB74D)
                    GameEnvironment.PERSIAN_GARDEN -> Color(0x447DE2D1)
                    GameEnvironment.COURTYARD_NOWRUZ -> Color(0x55F9A8D4)
                    else -> Color(0x44FFE082)
                }
                for (i in 0 until 8) {
                    val driftX = size.width * (0.1f + (i * 0.11f)) + sin(phase * 2 * Math.PI + i).toFloat() * 18f
                    val driftY = size.height * (0.12f + ((i * 0.13f + phase) % 0.78f))
                    val alpha = (0.3f + 0.4f * sin(phase * 2 * Math.PI + i * 1.4).toFloat()).coerceIn(0.08f, 0.7f)
                    drawCircle(
                        color = glowColor.copy(alpha = alpha * 0.5f),
                        radius = 3f + (i % 3) * 2f,
                        center = Offset(driftX, driftY)
                    )
                }
            }
        }
    }
}

/**
 * 3D-perspective wooden Hekm table with felt surface, Persian brass marquetry corners,
 * decorative tea glass saucer & pistachio bowl on the outer corners.
 */
@Composable
fun LivingCardTableSurface(
    environment: GameEnvironment,
    modifier: Modifier = Modifier,
    animateAmbience: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "tableProps")
    val steamPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "steam"
    )
    val wood = Color(environment.tableWoodHex)
    val feltCenter = Color(environment.feltPrimaryHex)
    val feltEdge = Color(environment.feltEdgeHex)
    val accent = Color(environment.accentHex)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padX = w * 0.04f
        val padY = h * 0.03f
        val tableW = w - padX * 2f
        val tableH = h - padY * 2f

        // Table drop shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.48f),
            topLeft = Offset(padX + 6f, padY + 18f),
            size = Size(tableW, tableH)
        )
        // Outer carved walnut frame
        drawOval(
            brush = Brush.verticalGradient(
                listOf(wood.copy(alpha = 0.98f), Color(0xFF1D1008))
            ),
            topLeft = Offset(padX, padY),
            size = Size(tableW, tableH)
        )
        // Felt playing surface
        val inset = minOf(w, h) * 0.042f
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(feltCenter, feltEdge),
                center = Offset(w / 2f, h / 2f),
                radius = maxOf(tableW, tableH) * 0.54f
            ),
            topLeft = Offset(padX + inset, padY + inset),
            size = Size(tableW - inset * 2f, tableH - inset * 2f)
        )
        // Brass inlaid ellipse
        drawOval(
            color = accent.copy(alpha = 0.58f),
            topLeft = Offset(padX + inset * 1.15f, padY + inset * 1.15f),
            size = Size(tableW - inset * 2.3f, tableH - inset * 2.3f),
            style = Stroke(width = 2.4f)
        )
        // Center subtle Shamseh sun ornament
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(tableW, tableH) * 0.22f
        drawCircle(
            color = accent.copy(alpha = 0.14f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.6f)
        )
        for (i in 0 until 12) {
            val a = i * (Math.PI * 2 / 12)
            drawLine(
                color = accent.copy(alpha = 0.09f),
                start = Offset(cx + (cos(a) * r * 0.55f).toFloat(), cy + (sin(a) * r * 0.55f).toFloat()),
                end = Offset(cx + (cos(a) * r).toFloat(), cy + (sin(a) * r).toFloat()),
                strokeWidth = 1.2f
            )
        }

        // Authentic tea glass (Estekan) saucer on top-left corner of wooden rim
        val teaPos = Offset(padX + inset * 2.1f, padY + inset * 2.9f)
        drawCircle(Color(0x99F7E7CE), 18f, teaPos)
        drawCircle(accent.copy(alpha = 0.65f), 18f, teaPos, style = Stroke(1.4f))
        drawCircle(Color(0xFF9C2E1F), 10f, teaPos)
        drawCircle(Color(0x55FFD87D), 5f, Offset(teaPos.x - 3f, teaPos.y - 3f))
        // Subtle rising steam wisp
        if (animateAmbience) {
            for (i in 0..1) {
                val p = (steamPhase + i * 0.5f) % 1f
                drawCircle(
                    color = Color.White.copy(alpha = (1f - p) * 0.22f),
                    radius = 5f + p * 10f,
                    center = Offset(teaPos.x + sin(p * 5f).toFloat() * 4f, teaPos.y - p * 26f)
                )
            }
        }

        // Pistachio bowl / Yalda pomegranate bowl on top-right corner of rim
        val snackPos = Offset(w - padX - inset * 2.1f, padY + inset * 2.9f)
        drawCircle(Color(0xFF3E2723), 17f, snackPos)
        drawCircle(accent.copy(alpha = 0.72f), 17f, snackPos, style = Stroke(1.6f))
        val nutColor = if (environment == GameEnvironment.YALDA_NIGHT) Color(0xFFD32F2F) else Color(0xFFC5E1A5)
        for (i in 0 until 6) {
            val a = i * (Math.PI * 2 / 6)
            drawCircle(
                color = nutColor,
                radius = 3.8f,
                center = Offset(snackPos.x + (cos(a) * 6.5f).toFloat(), snackPos.y + (sin(a) * 6.5f).toFloat())
            )
        }
        drawCircle(
            color = if (environment == GameEnvironment.COURTYARD_NOWRUZ) Color(0xFFFF7043) else nutColor,
            radius = 3.8f,
            center = snackPos
        )
    }
}
