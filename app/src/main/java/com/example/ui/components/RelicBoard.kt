package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.engine.BoardSkin
import com.example.core.engine.GamePhase
import com.example.core.engine.GameSessionState
import com.example.core.engine.RelicTile
import com.example.ui.theme.AcaciaSage
import com.example.ui.theme.HighContrastCyan
import com.example.ui.theme.HighContrastGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.ParchmentPrimary
import com.example.ui.theme.TerracottaWarm
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BurstDot(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
    val bornAt: Long,
)

/**
 * Tilted 2.5D PBR-inspired Ethiopian basalt & brass relic diorama board with:
 * - Diegetic combo ring glow around the perimeter
 * - Liquid-gold shockwave expansion on RESOLVE
 * - Tactile particle bursts on correct taps
 * - Subsurface amber illumination on TELEGRAPH and hints
 * - High-contrast geometric weave shapes for colorblind accessibility
 */
@Composable
fun RelicBoard(
    state: GameSessionState,
    skin: BoardSkin,
    highContrast: Boolean,
    assistCues: Boolean,
    largeType: Boolean,
    onTileClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val puzzle = state.puzzle
    val rimColor = Color(skin.rimHex)
    val glowColor = if (highContrast) HighContrastGold else Color(skin.glowHex)
    val solvedColor = if (highContrast) HighContrastCyan else AcaciaSage
    val stoneTop = Color(skin.stoneTopHex)
    val stoneBottom = Color(skin.stoneBottomHex)
    val inlayColor = Color(skin.inlayHex)

    // Subtle 2.5D camera tilt micro-bounce on resolve
    val resolvePulse = remember { Animatable(0f) }
    val shockwaveProgress = remember { Animatable(0f) }
    val shakeX = remember { Animatable(0f) }
    val bursts = remember { mutableStateListOf<BurstDot>() }
    var burstTick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(state.phase, state.puzzle.seed) {
        if (state.phase == GamePhase.RESOLVE) {
            shockwaveProgress.snapTo(0f)
            shockwaveProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            )
            resolvePulse.snapTo(1f)
            resolvePulse.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    LaunchedEffect(state.fracturedTileIndex, state.mistakesThisBoard) {
        if (state.phase == GamePhase.FRACTURE_RECOVER) {
            listOf(-10f, 10f, -6f, 6f, -3f, 0f).forEach { target ->
                shakeX.animateTo(target, tween(42))
            }
        }
    }

    // Spawn subtle burst particles when a tile is solved
    LaunchedEffect(state.solvedTileIndices.size) {
        if (state.solvedTileIndices.isNotEmpty()) {
            val lastIdx = state.solvedTileIndices.last()
            val row = lastIdx / puzzle.gridSize
            val col = lastIdx % puzzle.gridSize
            val cx = (col + 0.5f) / puzzle.gridSize
            val cy = (row + 0.5f) / puzzle.gridSize
            val now = System.currentTimeMillis()
            val count = if (state.phase == GamePhase.RESOLVE) 18 else 9
            repeat(count) { i ->
                val angle = (i.toDouble() / count) * Math.PI * 2 + Random.nextDouble() * 0.4
                val speed = 0.25f + Random.nextFloat() * 0.35f
                bursts.add(
                    BurstDot(
                        x = cx,
                        y = cy,
                        vx = cos(angle).toFloat() * speed,
                        vy = sin(angle).toFloat() * speed,
                        color = if (i % 2 == 0) glowColor else solvedColor,
                        radius = 4f + Random.nextFloat() * 5f,
                        bornAt = now,
                    )
                )
            }
        }
    }

    // Animate active burst particles briefly
    LaunchedEffect(bursts.size) {
        while (bursts.isNotEmpty()) {
            val now = System.currentTimeMillis()
            burstTick = now
            bursts.removeAll { now - it.bornAt > 560L }
            delay(16L)
        }
    }

    val progressFraction = if (puzzle.expectedSolution.isNotEmpty()) {
        state.inputCursor.toFloat() / puzzle.expectedSolution.size.toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "board_progress",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        contentAlignment = Alignment.Center,
    ) {
        val boardSize = maxWidth.coerceAtMost(420.dp)

        Box(
            modifier = Modifier
                .size(boardSize)
                .graphicsLayer {
                    rotationX = 4.5f - (resolvePulse.value * 4.5f)
                    cameraDistance = 18f * density
                    translationX = shakeX.value
                    val s = 1f + resolvePulse.value * 0.028f
                    scaleX = s
                    scaleY = s
                },
            contentAlignment = Alignment.Center,
        ) {
            // Diegetic combo ring + carved volcanic frame
            Canvas(modifier = Modifier.fillMaxSize()) {
                val outerCorner = 28.dp.toPx()
                // Drop elevation shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.52f),
                    topLeft = Offset(0f, 10.dp.toPx()),
                    size = size,
                    cornerRadius = CornerRadius(outerCorner, outerCorner),
                )

                // Carved basalt plinth base
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            stoneTop.copy(alpha = 0.96f),
                            stoneBottom.copy(alpha = 0.98f),
                        )
                    ),
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(outerCorner, outerCorner),
                )

                // Recessed inner inlay frame
                val inset = 8.dp.toPx()
                drawRoundRect(
                    color = inlayColor.copy(alpha = 0.36f),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - inset * 2, size.height - inset * 2),
                    cornerRadius = CornerRadius(outerCorner - 6.dp.toPx(), outerCorner - 6.dp.toPx()),
                    style = Stroke(width = 1.5.dp.toPx()),
                )

                // Outer brass rim border
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            rimColor.copy(alpha = 0.88f),
                            rimColor.copy(alpha = 0.28f),
                            rimColor.copy(alpha = 0.72f),
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height),
                    ),
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(outerCorner, outerCorner),
                    style = Stroke(width = 2.dp.toPx()),
                )

                // Diegetic progress arc around outer ring
                if (animatedProgress > 0.01f) {
                    val arcInset = 4.dp.toPx()
                    drawArc(
                        color = if (state.phase == GamePhase.RESOLVE) glowColor else solvedColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(arcInset, arcInset),
                        size = Size(size.width - arcInset * 2, size.height - arcInset * 2),
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }

                // Liquid-gold shockwave ring on RESOLVE
                if (state.phase == GamePhase.RESOLVE && shockwaveProgress.value in 0.01f..0.99f) {
                    val p = shockwaveProgress.value
                    val radius = (size.minDimension * 0.18f) + p * (size.minDimension * 0.56f)
                    drawCircle(
                        color = glowColor.copy(alpha = (1f - p) * 0.85f),
                        radius = radius,
                        center = Offset(size.width / 2f, size.height / 2f),
                        style = Stroke(width = (8.dp.toPx() * (1f - p)).coerceAtLeast(1.5f)),
                    )
                }
            }

            // Tile Grid
            val gridPadding = if (puzzle.gridSize == 4) 14.dp else 18.dp
            val spacing = if (puzzle.gridSize == 4) 9.dp else 12.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(gridPadding),
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                for (row in 0 until puzzle.gridSize) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        for (col in 0 until puzzle.gridSize) {
                            val tileIndex = row * puzzle.gridSize + col
                            val tile = puzzle.tiles[tileIndex]
                            val isTelegraphed = state.phase == GamePhase.TELEGRAPH &&
                                state.activeTelegraphIndex == tileIndex
                            val isSolved = tileIndex in state.solvedTileIndices
                            val isFractured = state.fracturedTileIndex == tileIndex
                            val isHinted = assistCues && state.hintedTileIndex == tileIndex
                            val telegraphBadge = if (isTelegraphed && state.telegraphStepPosition >= 0) {
                                state.telegraphStepPosition + 1
                            } else null

                            RelicTileCell(
                                tile = tile,
                                gridSize = puzzle.gridSize,
                                skin = skin,
                                isTelegraphed = isTelegraphed,
                                isSolved = isSolved,
                                isFractured = isFractured,
                                isHinted = isHinted,
                                highContrast = highContrast,
                                largeType = largeType,
                                telegraphBadge = telegraphBadge,
                                interactive = state.phase == GamePhase.SOLVE,
                                onClick = { onTileClick(tileIndex) },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        }
                    }
                }
            }

            // Particle Burst Canvas Layer
            if (bursts.isNotEmpty() && burstTick >= 0L) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val now = System.currentTimeMillis()
                    bursts.forEach { dot ->
                        val t = ((now - dot.bornAt) / 560f).coerceIn(0f, 1f)
                        val px = (dot.x + dot.vx * t) * size.width
                        val py = (dot.y + dot.vy * t - 0.08f * t * t) * size.height
                        drawCircle(
                            color = dot.color.copy(alpha = (1f - t) * 0.9f),
                            radius = dot.radius * (1f - t * 0.4f),
                            center = Offset(px, py),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RelicTileCell(
    tile: RelicTile,
    gridSize: Int,
    skin: BoardSkin,
    isTelegraphed: Boolean,
    isSolved: Boolean,
    isFractured: Boolean,
    isHinted: Boolean,
    highContrast: Boolean,
    largeType: Boolean,
    telegraphBadge: Int?,
    interactive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = when {
            isTelegraphed -> 1.07f
            isFractured -> 0.95f
            isSolved -> 0.98f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "tile_scale",
    )

    val elevation by animateDpAsState(
        targetValue = when {
            isTelegraphed -> 14.dp
            isHinted -> 10.dp
            isSolved -> 2.dp
            else -> 6.dp
        },
        label = "tile_elev",
    )

    val glowColor = if (highContrast) HighContrastGold else Color(skin.glowHex)
    val solvedColor = if (highContrast) HighContrastCyan else AcaciaSage
    val stoneTop = Color(skin.stoneTopHex)
    val stoneBottom = Color(skin.stoneBottomHex)

    val tileShape = RoundedCornerShape(if (gridSize == 4) 14.dp else 18.dp)

    val borderColor = when {
        isFractured -> TerracottaWarm
        isTelegraphed -> glowColor
        isSolved -> solvedColor.copy(alpha = 0.95f)
        isHinted -> glowColor.copy(alpha = 0.85f)
        highContrast -> ParchmentPrimary.copy(alpha = 0.6f)
        else -> Color(skin.rimHex).copy(alpha = 0.34f)
    }

    val borderWidth = when {
        isTelegraphed || isFractured || isHinted -> 2.5.dp
        isSolved -> 2.dp
        highContrast -> 1.8.dp
        else -> 1.2.dp
    }

    val cdText = stringResource(R.string.cd_tile, tile.index + 1, tile.value.toString())

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = elevation,
                shape = tileShape,
                ambientColor = if (isTelegraphed) glowColor else Color.Black,
                spotColor = if (isTelegraphed) glowColor else Color.Black,
            )
            .clip(tileShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = when {
                        isFractured -> listOf(TerracottaWarm.copy(alpha = 0.55f), Color(0xFF2B130E))
                        isTelegraphed -> listOf(glowColor.copy(alpha = 0.48f), stoneTop.copy(alpha = 0.98f))
                        isSolved -> listOf(solvedColor.copy(alpha = 0.34f), Color(0xFF142720))
                        isHinted -> listOf(glowColor.copy(alpha = 0.25f), stoneTop)
                        else -> listOf(
                            stoneTop.copy(alpha = 0.98f),
                            stoneBottom.copy(alpha = 0.99f),
                        )
                    }
                )
            )
            .border(width = borderWidth, color = borderColor, shape = tileShape)
            .clickable(
                enabled = interactive,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = glowColor.copy(alpha = 0.45f)),
                onClick = onClick,
            )
            .semantics { contentDescription = cdText }
            .testTag("relic_tile_${tile.index}"),
        contentAlignment = Alignment.Center,
    ) {
        // Subtle engraved geometric corner weave + subsurface top sheen
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sheenHeight = size.height * 0.42f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isTelegraphed) 0.24f else 0.08f),
                        Color.Transparent,
                    ),
                    endY = sheenHeight,
                ),
                size = Size(size.width, sheenHeight),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )

            // Inner etched weave ring (stronger in high-contrast colorblind mode)
            val glyphAlpha = when {
                isTelegraphed -> 0.58f
                isSolved -> 0.48f
                highContrast -> 0.48f
                else -> 0.16f
            }
            val shapeColor = when {
                isFractured -> TerracottaWarm
                isSolved -> solvedColor
                else -> glowColor
            }
            drawWeaveShape(
                shape = tile.weaveShape,
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.minDimension * 0.37f,
                color = shapeColor.copy(alpha = glyphAlpha),
                strokeWidth = if (highContrast) 2.6f else 1.5f,
            )
        }

        // Order step badge during TELEGRAPH
        if (telegraphBadge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(if (gridSize == 4) 18.dp else 22.dp)
                    .clip(CircleShape)
                    .background(glowColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = telegraphBadge.toString(),
                    color = Color(0xFF141110),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (gridSize == 4) 10.sp else 12.sp,
                )
            }
        }

        // Dual Ge'ez + crisp Arabic numeral readout for heritage + fast math
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            val arabicSize = when {
                gridSize == 4 && largeType -> 22.sp
                gridSize == 4 -> 19.sp
                largeType -> 30.sp
                else -> 26.sp
            }
            val geezSize = when {
                gridSize == 4 -> 10.sp
                largeType -> 13.sp
                else -> 11.sp
            }
            Text(
                text = tile.value.toString(),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = arabicSize,
                color = when {
                    isTelegraphed -> Color(0xFFFFF8E8)
                    isSolved -> solvedColor
                    isFractured -> Color(0xFFFFD8C8)
                    else -> ParchmentPrimary
                },
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = tile.geezGlyph,
                style = MaterialTheme.typography.labelSmall,
                fontSize = geezSize,
                color = when {
                    isTelegraphed -> glowColor
                    isSolved -> solvedColor.copy(alpha = 0.85f)
                    else -> ParchmentMuted
                },
            )
        }
    }
}
