package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CardBackDesign
import com.example.model.GameEnvironment
import com.example.model.PlayerProgress
import com.example.model.PlayingCard
import com.example.model.Rank
import com.example.model.Suit
import com.example.ui.components.EnvironmentBackdrop
import com.example.ui.components.GlassPanel
import com.example.ui.components.OrnateGoldButton
import com.example.ui.components.PersianScreenHeader
import com.example.ui.components.PlayingCardBack
import com.example.ui.components.PlayingCardFront
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryPaper
import com.example.ui.theme.LapisSurface
import com.example.ui.theme.RubyCrimson
import com.example.ui.theme.TurquoiseAccent

@Composable
fun CardCollectionScreen(
    progress: PlayerProgress,
    onSelectDesign: (CardBackDesign) -> Unit,
    onToggleFavorite: (CardBackDesign) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val env = GameEnvironment.byId(progress.selectedEnvironmentId)
    var previewDesign by remember { mutableStateOf(CardBackDesign.byId(progress.selectedCardBackId)) }
    var showFront by remember { mutableStateOf(false) }
    val flipRot by animateFloatAsState(
        targetValue = if (showFront) 180f else 0f,
        animationSpec = tween(420),
        label = "cardFlip"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        EnvironmentBackdrop(environment = env, darkenAlpha = 0.68f, animateAmbience = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            PersianScreenHeader(
                title = "کلکسیون ورق‌ها",
                subtitle = "سطح شما: ${progress.level.toPersianDigits()} • برای چرخاندن ورق پیش‌نمایش لمس کنید",
                onBack = onBack
            )

            // Interactive 3D flip preview header
            GlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                borderColor = GoldPrimary.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                rotationY = flipRot
                                cameraDistance = 12f * density
                            }
                            .clickable { showFront = !showFront }
                    ) {
                        if (flipRot <= 90f) {
                            PlayingCardBack(design = previewDesign, width = 76.dp, height = 112.dp)
                        } else {
                            Box(modifier = Modifier.graphicsLayer { rotationY = 180f }) {
                                PlayingCardFront(
                                    card = PlayingCard(Suit.SPADES, Rank.ACE),
                                    width = 76.dp,
                                    height = 112.dp,
                                    isTrump = true
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = previewDesign.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = GoldBright
                        )
                        Text(
                            text = previewDesign.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryPaper.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(8.dp))
                        val unlocked = progress.level >= previewDesign.unlockLevel
                        val selected = progress.selectedCardBackId == previewDesign.id
                        OrnateGoldButton(
                            text = when {
                                selected -> "فعال شده"
                                unlocked -> "انتخاب این طرح"
                                else -> "نیاز به سطح ${previewDesign.unlockLevel.toPersianDigits()}"
                            },
                            enabled = unlocked && !selected,
                            onClick = { onSelectDesign(previewDesign) },
                            modifier = Modifier.height(48.dp),
                            testTag = "equip_card_back_button"
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(CardBackDesign.entries) { design ->
                    val unlocked = progress.level >= design.unlockLevel
                    val isSelected = progress.selectedCardBackId == design.id
                    val isFav = design.id in progress.favoriteCardBacks
                    val isPreview = previewDesign.id == design.id

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { previewDesign = design },
                        shape = RoundedCornerShape(18.dp),
                        color = LapisSurface.copy(alpha = 0.88f),
                        border = BorderStroke(
                            width = if (isPreview || isSelected) 2.dp else 1.dp,
                            color = when {
                                isSelected -> TurquoiseAccent
                                isPreview -> GoldBright
                                else -> GoldPrimary.copy(alpha = 0.25f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IconButton(
                                    onClick = { onToggleFavorite(design) },
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "علاقه‌مندی",
                                        tint = if (isFav) RubyCrimson else IvoryPaper.copy(alpha = 0.55f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "فعال",
                                        tint = TurquoiseAccent,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .size(20.dp)
                                    )
                                } else if (!unlocked) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "قفل",
                                        tint = GoldPrimary,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .size(20.dp)
                                    )
                                }
                            }
                            PlayingCardBack(design = design, width = 66.dp, height = 96.dp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = design.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryPaper,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (unlocked) "در دسترس" else "سطح ${design.unlockLevel.toPersianDigits()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) TurquoiseAccent else GoldBright
                            )
                        }
                    }
                }
            }
        }
    }
}
