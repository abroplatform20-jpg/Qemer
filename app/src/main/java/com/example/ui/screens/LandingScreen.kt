package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.engine.Chapter
import com.example.data.local.PlayerProgressEntity
import com.example.ui.components.AmbientDustLayer
import com.example.ui.components.TibebBorderStrip
import com.example.ui.theme.BasaltDeep
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.ParchmentPrimary
import com.example.ui.theme.ParchmentSecondary
import com.example.ui.theme.TerracottaWarm

@Composable
fun LandingScreen(
    progress: PlayerProgressEntity,
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentChapter = Chapter.forLevel(progress.currentLevel)
    val accent = Color(currentChapter.accentHex)

    val pulse = rememberInfiniteTransition(label = "emblem_glow")
    val glowScale by pulse.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_scale",
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed Ethiopian highland hero backdrop
        Image(
            painter = painterResource(id = currentChapter.backdropRes),
            contentDescription = stringResource(R.string.cd_chapter_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Cinematic dark gradient veil preserving warm horizon glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BasaltVoid.copy(alpha = 0.56f),
                            BasaltVoid.copy(alpha = 0.34f),
                            BasaltVoid.copy(alpha = 0.78f),
                            BasaltVoid.copy(alpha = 0.96f),
                        )
                    )
                )
        )

        AmbientDustLayer(accentColor = accent)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Heritage Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(BasaltDeep.copy(alpha = 0.72f))
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = "${currentChapter.title} · ${currentChapter.regionTag}".uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = ParchmentSecondary,
                )
            }

            // Centerpiece Emblem & Monumental Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .graphicsLayer {
                            scaleX = glowScale
                            scaleY = glowScale
                        }
                        .shadow(28.dp, CircleShape, ambientColor = accent, spotColor = accent)
                        .clip(CircleShape)
                        .border(2.dp, accent.copy(alpha = 0.85f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_launcher_icon_1798036358696),
                        contentDescription = stringResource(R.string.game_full_title),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "QEMER",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        letterSpacing = 6.sp,
                    ),
                    color = BrassBright,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "ECHOES OF AXUM",
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 4.sp),
                    color = ParchmentSecondary,
                    textAlign = TextAlign.Center,
                )

                Spacer(modifier = Modifier.height(14.dp))

                TibebBorderStrip(
                    modifier = Modifier.widthIn(max = 220.dp),
                    height = 9.dp,
                    primaryColor = BrassGold,
                    accentColor = TerracottaWarm,
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Restore luminous relic boards through melody, memory, and sacred geometry.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = ParchmentSecondary.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 310.dp),
                )
            }

            // Bottom Stats Ribbon + Tactile CTA
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(BasaltDeep.copy(alpha = 0.78f))
                        .border(1.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    LandingStat("LEVEL", progress.currentLevel.toString(), BrassBright)
                    LandingStat("BEST", progress.bestStreak.toString(), TerracottaWarm, showFlame = true)
                    LandingStat("SHARDS", progress.resonanceShards.toString(), accent)
                }

                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = BasaltVoid,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(18.dp, RoundedCornerShape(20.dp), ambientColor = BrassGold, spotColor = BrassGold)
                        .testTag("start_journey_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (progress.boardsCleared > 0) {
                            stringResource(R.string.action_continue)
                        } else {
                            stringResource(R.string.action_play)
                        }.uppercase(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            letterSpacing = 1.6.sp,
                        ),
                    )
                }

                Text(
                    text = "Offline-First · Zero Timers Blocking Play · Pentatonic Audio",
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LandingStat(
    label: String,
    value: String,
    tint: Color,
    showFlame: Boolean = false,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (showFlame) {
                Icon(
                    imageVector = Icons.Filled.Whatshot,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 20.sp,
                color = ParchmentPrimary,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentMuted,
        )
    }
}
