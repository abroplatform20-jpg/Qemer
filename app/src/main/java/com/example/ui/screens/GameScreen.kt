package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.engine.BoardSkin
import com.example.core.engine.GamePhase
import com.example.core.engine.GameSessionState
import com.example.core.engine.MathRule
import com.example.core.engine.PuzzleGenerator
import com.example.data.local.PlayerProgressEntity
import com.example.ui.components.AmbientDustLayer
import com.example.ui.components.RelicBoard
import com.example.ui.components.TibebBorderStrip
import com.example.ui.theme.AcaciaSage
import com.example.ui.theme.BasaltDeep
import com.example.ui.theme.BasaltSurface
import com.example.ui.theme.BasaltVoid
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ParchmentMuted
import com.example.ui.theme.ParchmentPrimary
import com.example.ui.theme.ParchmentSecondary
import com.example.ui.theme.TerracottaWarm

@Composable
fun GameScreen(
    session: GameSessionState,
    progress: PlayerProgressEntity,
    onTileClick: (Int) -> Unit,
    onReplayPattern: () -> Unit,
    onRequestHint: () -> Unit,
    onNextBoard: () -> Unit,
    onToggleAudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val puzzle = session.puzzle
    val chapter = puzzle.chapter
    val skin = BoardSkin.byId(progress.selectedSkinId)
    val accent = Color(chapter.accentHex)

    Box(modifier = modifier.fillMaxSize()) {
        // Chapter Backdrop with soft twilight grading
        Image(
            painter = painterResource(id = chapter.backdropRes),
            contentDescription = stringResource(R.string.cd_chapter_backdrop),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BasaltVoid.copy(alpha = 0.72f),
                            Color(chapter.tintHex).copy(alpha = 0.62f),
                            BasaltVoid.copy(alpha = 0.86f),
                        )
                    )
                )
        )
        AmbientDustLayer(accentColor = accent)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            val isWide = maxWidth >= 700.dp

            if (isWide) {
                // Tablet / Foldable canonical two-pane game layout
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        GameTopHud(session, progress, accent, onToggleAudio)
                        RuleAltarCard(session, progress, accent)
                        GameActionRow(
                            session = session,
                            onReplayPattern = onReplayPattern,
                            onRequestHint = onRequestHint,
                        )
                        ResolveBanner(session = session, onNextBoard = onNextBoard)
                    }
                    Box(
                        modifier = Modifier.weight(1.1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        RelicBoard(
                            state = session,
                            skin = skin,
                            highContrast = progress.highContrast,
                            assistCues = progress.assistCues,
                            largeType = progress.largeType,
                            onTileClick = onTileClick,
                        )
                    }
                }
            } else {
                // Portrait 9:16 thumb-ergonomic layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GameTopHud(session, progress, accent, onToggleAudio)
                        RuleAltarCard(session, progress, accent)
                    }

                    // Centerpiece 2.5D Relic Board
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp),
                    ) {
                        // Phase Status Micro-Label & Callout
                        AnimatedContent(
                            targetState = session.calloutText ?: phaseTitle(session.phase),
                            transitionSpec = {
                                (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith
                                    (fadeOut() + scaleOut(targetScale = 0.95f))
                            },
                            label = "phase_callout",
                        ) { text ->
                            val isFracture = text == "Fractured Echo"
                            val isSuccess = session.phase == GamePhase.RESOLVE
                            Text(
                                text = text.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    letterSpacing = 1.6.sp,
                                    fontSize = if (progress.largeType) 14.sp else 12.sp,
                                ),
                                color = when {
                                    isFracture -> TerracottaWarm
                                    isSuccess -> AcaciaSage
                                    session.phase == GamePhase.TELEGRAPH -> BrassBright
                                    else -> ParchmentSecondary
                                },
                                modifier = Modifier.padding(bottom = 8.dp),
                            )
                        }

                        RelicBoard(
                            state = session,
                            skin = skin,
                            highContrast = progress.highContrast,
                            assistCues = progress.assistCues,
                            largeType = progress.largeType,
                            onTileClick = onTileClick,
                        )
                    }

                    // Bottom Ergonomic Controls & Resolve Flow
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 460.dp)
                            .padding(bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ResolveBanner(session = session, onNextBoard = onNextBoard)
                        if (session.phase != GamePhase.RESOLVE) {
                            GameActionRow(
                                session = session,
                                onReplayPattern = onReplayPattern,
                                onRequestHint = onRequestHint,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTopHud(
    session: GameSessionState,
    progress: PlayerProgressEntity,
    accent: Color,
    onToggleAudio: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // Level & Chapter Pill
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(BasaltDeep.copy(alpha = 0.82f))
                .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                Text(
                    text = "LVL ${session.puzzle.level}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = BrassBright,
                )
                Text(
                    text = session.puzzle.chapter.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentMuted,
                )
            }
        }

        // Streak + Shards + Audio Mute
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HudChip(
                icon = Icons.Filled.Whatshot,
                value = if (session.comboMultiplier > 1) {
                    "${progress.currentStreak} ×${session.comboMultiplier}"
                } else {
                    progress.currentStreak.toString()
                },
                tint = TerracottaWarm,
            )
            HudChip(
                icon = Icons.Filled.AutoAwesome,
                value = progress.resonanceShards.toString(),
                tint = accent,
            )
            IconButton(
                onClick = onToggleAudio,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BasaltDeep.copy(alpha = 0.82f))
                    .border(1.dp, accent.copy(alpha = 0.25f), CircleShape)
                    .testTag("audio_toggle_button"),
            ) {
                Icon(
                    imageVector = if (progress.audioEnabled) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.AutoMirrored.Filled.VolumeOff
                    },
                    contentDescription = stringResource(R.string.cd_audio_toggle),
                    tint = if (progress.audioEnabled) BrassBright else ParchmentMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun HudChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BasaltDeep.copy(alpha = 0.82f))
            .border(1.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = ParchmentPrimary,
        )
    }
}

@Composable
private fun RuleAltarCard(
    session: GameSessionState,
    progress: PlayerProgressEntity,
    accent: Color,
) {
    val puzzle = session.puzzle
    val rule = puzzle.rule
    val ruleTag = when (rule) {
        MathRule.PAIR_SUM_TARGET -> "Σ = ${puzzle.targetValue}"
        MathRule.MODULO_CYCLE -> "≡ ${puzzle.targetValue} (mod 3)"
        else -> rule.shortCode
    }
    val seedCode = PuzzleGenerator.formatSeedCode(puzzle.seed, puzzle.chapter)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = BasaltDeep.copy(alpha = 0.86f),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(18.dp)),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = ruleTag,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (progress.largeType) 15.sp else 13.sp,
                            color = BrassBright,
                        )
                    }
                    Column {
                        Text(
                            text = rule.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (progress.largeType) 17.sp else 15.sp,
                            ),
                            color = ParchmentPrimary,
                        )
                        Text(
                            text = rule.compactInstruction,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = if (progress.largeType) 14.sp else 12.sp,
                            ),
                            color = ParchmentSecondary,
                        )
                    }
                }

                // Compact step progress & seed
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${session.inputCursor}/${puzzle.expectedSolution.size}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = AcaciaSage,
                    )
                    Text(
                        text = seedCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = ParchmentMuted,
                    )
                }
            }

            if (!progress.relaxedPacing && session.phase == GamePhase.SOLVE) {
                val frac = (session.timerRemainingSec / session.totalTimerSec).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { frac },
                    color = if (frac < 0.25f) TerracottaWarm else accent,
                    trackColor = BasaltSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                )
            } else {
                TibebBorderStrip(height = 4.dp, primaryColor = accent.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun GameActionRow(
    session: GameSessionState,
    onReplayPattern: () -> Unit,
    onRequestHint: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FilledTonalButton(
            onClick = onReplayPattern,
            enabled = session.phase == GamePhase.SOLVE || session.phase == GamePhase.FRACTURE_RECOVER,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = BasaltSurface.copy(alpha = 0.92f),
                contentColor = ParchmentPrimary,
            ),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .border(1.dp, BrassGold.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                .testTag("replay_pattern_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Replay,
                contentDescription = stringResource(R.string.cd_replay_pattern),
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_replay),
                style = MaterialTheme.typography.labelLarge,
            )
        }

        FilledTonalButton(
            onClick = onRequestHint,
            enabled = session.phase == GamePhase.SOLVE,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = BasaltSurface.copy(alpha = 0.92f),
                contentColor = BrassBright,
            ),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .border(1.dp, BrassGold.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                .testTag("hint_button"),
        ) {
            Icon(
                imageVector = Icons.Filled.Lightbulb,
                contentDescription = stringResource(R.string.cd_hint),
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_hint),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun ResolveBanner(
    session: GameSessionState,
    onNextBoard: () -> Unit,
) {
    AnimatedVisibility(
        visible = session.phase == GamePhase.RESOLVE,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut(),
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BasaltDeep.copy(alpha = 0.95f),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, AcaciaSage.copy(alpha = 0.72f), RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.calloutText ?: stringResource(R.string.phase_resolve),
                        style = MaterialTheme.typography.titleMedium,
                        color = AcaciaSage,
                    )
                    Text(
                        text = "+${session.lastShardsEarned} Shards · ${(session.lastClearMillis / 1000f).formatOneDecimal()}s",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = BrassBright,
                        textAlign = TextAlign.Start,
                    )
                }
                Button(
                    onClick = onNextBoard,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrassGold,
                        contentColor = BasaltVoid,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("next_board_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_next_board),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Filled.FastForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

private fun phaseTitle(phase: GamePhase): String = when (phase) {
    GamePhase.IDLE -> "Ready"
    GamePhase.TELEGRAPH -> "Listen & Watch"
    GamePhase.SOLVE -> "Restore the Relic"
    GamePhase.FRACTURE_RECOVER -> "Fractured Echo"
    GamePhase.RESOLVE -> "Harmonic Seal"
    GamePhase.TRANSITION -> "Rising Dawn"
}

private fun Float.formatOneDecimal(): String {
    val tenths = (this * 10f).toInt()
    return "${tenths / 10}.${tenths % 10}"
}
