package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TempleBuddhist
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.engine.Chapter
import com.example.data.local.PlayerProgressEntity
import com.example.ui.components.TibebBorderStrip
import com.example.ui.theme.AcaciaSage
import com.example.ui.theme.AmberLantern
import com.example.ui.theme.BasaltDeep
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.ParchmentPrimary
import com.example.ui.theme.ParchmentSecondary
import kotlin.math.sin

/**
 * Living Shrine Diorama: Solving puzzles visibly ignites lanterns (1..12),
 * animates rising bunna steam wisps, and unlocks Ethiopian regional chapters.
 */
@Composable
fun ShrineScreen(
    progress: PlayerProgressEntity,
    onLaunchChapter: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeChapter = Chapter.forLevel(progress.currentLevel)
    val litCount = progress.shrineLanternsLit.coerceIn(1, 12)
    val transition = rememberInfiniteTransition(label = "shrine_anim")
    val flicker by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "lantern_flicker",
    )
    val steamPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "steam_phase",
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasaltVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Living Shrine",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrassBright,
                )
                Text(
                    text = "Every restored relic lights a lantern across the highland terrace.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentSecondary,
                )
            }
        }

        // Interactive Layered Shrine Diorama Canvas Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, BrassGold.copy(alpha = 0.45f), RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(id = activeChapter.backdropRes),
                    contentDescription = activeChapter.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    BasaltVoid.copy(alpha = 0.25f),
                                    BasaltVoid.copy(alpha = 0.65f),
                                    BasaltVoid.copy(alpha = 0.90f),
                                )
                            )
                        )
                )

                // Procedural Stele Arch, Lit Lanterns, Rising Bunna Steam & Greenery
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Ground terrace step silhouette
                    drawRect(
                        color = Color(0xFF1A1512).copy(alpha = 0.9f),
                        topLeft = Offset(0f, h * 0.78f),
                        size = androidx.compose.ui.geometry.Size(w, h * 0.22f),
                    )

                    // Golden inlay beam connecting lit lanterns
                    val lanternY = h * 0.44f
                    val marginX = w * 0.08f
                    val usableW = w - marginX * 2
                    drawLine(
                        color = BrassGold.copy(alpha = 0.3f),
                        start = Offset(marginX, lanternY - 22f),
                        end = Offset(w - marginX, lanternY - 22f),
                        strokeWidth = 2f,
                    )

                    // 12 Hanging Shrine Lanterns (lit based on progress)
                    for (i in 0 until 12) {
                        val frac = i / 11f
                        val lx = marginX + usableW * frac
                        val sag = sin(frac * Math.PI).toFloat() * 30f
                        val ly = lanternY + sag
                        val isLit = i < litCount

                        drawLine(
                            color = BrassGold.copy(alpha = if (isLit) 0.7f else 0.22f),
                            start = Offset(lx, lanternY - 22f),
                            end = Offset(lx, ly),
                            strokeWidth = 1.5f,
                        )
                        if (isLit) {
                            // Warm radial lantern halo
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        AmberLantern.copy(alpha = 0.55f * flicker),
                                        AmberLantern.copy(alpha = 0.0f),
                                    ),
                                    center = Offset(lx, ly + 8f),
                                    radius = 34f,
                                ),
                                radius = 34f,
                                center = Offset(lx, ly + 8f),
                            )
                        }
                        drawCircle(
                            color = if (isLit) BrassBright else Color(0xFF3E352F),
                            radius = if (isLit) 6.5f else 4.5f,
                            center = Offset(lx, ly + 6f),
                        )
                    }

                    // Gentle stylized Jebena silhouette + rising bunna incense steam at center
                    val cx = w / 2f
                    val baseY = h * 0.79f
                    drawCircle(
                        color = Color(0xFF2B211C),
                        radius = 18f,
                        center = Offset(cx, baseY - 12f),
                    )
                    drawCircle(
                        color = BrassGold.copy(alpha = 0.55f),
                        radius = 18f,
                        center = Offset(cx, baseY - 12f),
                        style = Stroke(width = 2f),
                    )
                    drawLine(
                        color = BrassGold.copy(alpha = 0.7f),
                        start = Offset(cx, baseY - 30f),
                        end = Offset(cx, baseY - 48f),
                        strokeWidth = 4f,
                    )

                    // Rising curling steam wisps
                    for (s in 0 until 3) {
                        val sp = (steamPhase + s * 0.33f) % 1f
                        val sy = (baseY - 54f) - sp * 58f
                        val sx = cx + sin((sp * 6.28f + s).toDouble()).toFloat() * 12f
                        drawCircle(
                            color = ParchmentPrimary.copy(alpha = (1f - sp) * 0.25f),
                            radius = 6f + sp * 9f,
                            center = Offset(sx, sy),
                        )
                    }

                    // Acacia greenery tufts sprout as lanterns increase
                    val greenPairs = (litCount / 2).coerceAtLeast(1)
                    for (g in 1..greenPairs) {
                        val offset = g * (w * 0.07f)
                        listOf(cx - 28f - offset, cx + 28f + offset).forEach { gx ->
                            val leafPath = Path().apply {
                                moveTo(gx, baseY)
                                quadraticTo(gx - 8f, baseY - 24f, gx, baseY - 32f)
                                quadraticTo(gx + 8f, baseY - 24f, gx, baseY)
                            }
                            drawPath(leafPath, color = AcaciaSage.copy(alpha = 0.72f))
                        }
                    }
                }

                // Shrine Progress Overlay Bottom Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$litCount / 12 LANTERNS LIT",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = BrassBright,
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        LinearProgressIndicator(
                            progress = { litCount / 12f },
                            color = AmberLantern,
                            trackColor = BasaltSurface,
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                    Text(
                        text = "${progress.boardsCleared} Cleared",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = AcaciaSage,
                    )
                }
            }
        }

        item {
            TibebBorderStrip(height = 8.dp)
        }

        item {
            Text(
                text = "REGIONAL CHAPTERS",
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
            )
        }

        items(Chapter.entries) { chapter ->
            val unlocked = progress.currentLevel >= chapter.minLevel
            val accent = Color(chapter.accentHex)

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BasaltDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (unlocked) accent.copy(alpha = 0.45f) else BasaltSurface,
                        shape = RoundedCornerShape(20.dp),
                    )
                    .clickable(enabled = unlocked) { onLaunchChapter(chapter.minLevel) }
                    .testTag("chapter_card_${chapter.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = chapter.backdropRes),
                            contentDescription = chapter.title,
                            contentScale = ContentScale.Crop,
                            alpha = if (unlocked) 0.95f else 0.35f,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (!unlocked) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = ParchmentSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (unlocked) ParchmentPrimary else ParchmentMuted,
                        )
                        Text(
                            text = "${chapter.regionTag} · ${chapter.spiritTheme}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (unlocked) accent else ParchmentMuted.copy(alpha = 0.7f),
                        )
                        Text(
                            text = if (unlocked) "Starts at Level ${chapter.minLevel}" else "Unlocks at Level ${chapter.minLevel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentMuted,
                        )
                    }

                    if (unlocked) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play ${chapter.title}",
                                tint = accent,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
