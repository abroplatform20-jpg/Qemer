package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.engine.BoardSkin
import com.example.core.engine.MathRule
import com.example.core.engine.SoundPack
import com.example.data.local.PlayerProgressEntity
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
fun CraftScreen(
    progress: PlayerProgressEntity,
    onSelectSkin: (BoardSkin) -> Unit,
    onSelectPack: (SoundPack) -> Unit,
    onPreviewPack: (SoundPack) -> Unit,
    onToggleHighContrast: () -> Unit,
    onToggleRelaxedPacing: () -> Unit,
    onToggleAssistCues: () -> Unit,
    onToggleLargeType: () -> Unit,
    onToggleAudio: () -> Unit,
    onToggleHaptics: () -> Unit,
    onResetJourney: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unlockedSkins = progress.unlockedSkinSet()
    val unlockedPacks = progress.unlockedPackSet()
    var showResetConfirm by remember { mutableStateOf(false) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = BasaltDeep,
            title = { Text("Reset Journey Level?", color = ParchmentPrimary) },
            text = {
                Text(
                    "Your current level and active streak will return to Level 1. Your Shards, Skins, and Stamps stay saved.",
                    color = ParchmentSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetJourney()
                    }
                ) { Text("Reset", color = TerracottaWarm) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Keep Playing", color = BrassBright)
                }
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasaltVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Craft & Access",
                        style = MaterialTheme.typography.headlineLarge,
                        color = BrassBright,
                    )
                    Text(
                        text = "Tune materials, pentatonic scales, and comfort.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentSecondary,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(BasaltDeep)
                        .border(1.dp, BrassGold.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = BrassBright,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = progress.resonanceShards.toString(),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 14.sp,
                        color = ParchmentPrimary,
                    )
                }
            }
        }

        // Board Skins Section
        item {
            Text(
                text = stringResource(R.string.setting_board_skin).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
            )
        }
        items(BoardSkin.entries) { skin ->
            val owned = skin.id in unlockedSkins
            val selected = progress.selectedSkinId == skin.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) BasaltSurface else BasaltDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (selected) 1.6.dp else 1.dp,
                        color = if (selected) BrassGold else BasaltSurface,
                        shape = RoundedCornerShape(18.dp),
                    )
                    .clickable { onSelectSkin(skin) }
                    .testTag("skin_option_${skin.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(skin.stoneTopHex), Color(skin.stoneBottomHex))
                                )
                            )
                            .border(2.dp, Color(skin.rimHex), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(Color(skin.glowHex))
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(skin.title, style = MaterialTheme.typography.titleMedium, color = ParchmentPrimary)
                        Text(skin.subtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                    }

                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AcaciaSage)
                    } else if (owned) {
                        Text("EQUIP", style = MaterialTheme.typography.labelMedium, color = BrassBright)
                    } else {
                        Text(
                            text = "${skin.costShards} ✦",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            color = if (progress.resonanceShards >= skin.costShards) BrassBright else ParchmentMuted,
                        )
                    }
                }
            }
        }

        item {
            TibebBorderStrip(height = 8.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.setting_sound_pack).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
            )
        }

        items(SoundPack.entries) { pack ->
            val owned = pack.id in unlockedPacks
            val selected = progress.selectedPackId == pack.id
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (selected) BasaltSurface else BasaltDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (selected) 1.6.dp else 1.dp,
                        color = if (selected) BrassGold else BasaltSurface,
                        shape = RoundedCornerShape(18.dp),
                    )
                    .clickable { onSelectPack(pack) },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(onClick = { onPreviewPack(pack) }) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = "Preview ${pack.title}",
                            tint = BrassBright,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pack.title, style = MaterialTheme.typography.titleMedium, color = ParchmentPrimary)
                        Text(pack.scaleLabel, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
                    }
                    if (selected) {
                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = AcaciaSage)
                    } else if (owned) {
                        Text("TUNE", style = MaterialTheme.typography.labelMedium, color = BrassBright)
                    } else {
                        Text(
                            text = "${pack.costShards} ✦",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            color = if (progress.resonanceShards >= pack.costShards) BrassBright else ParchmentMuted,
                        )
                    }
                }
            }
        }

        item {
            TibebBorderStrip(height = 8.dp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "ACCESSIBILITY & PACING",
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = BasaltDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    ToggleRow(
                        title = stringResource(R.string.setting_high_contrast),
                        subtitle = stringResource(R.string.setting_high_contrast_desc),
                        checked = progress.highContrast,
                        onToggle = onToggleHighContrast,
                    )
                    ToggleRow(
                        title = stringResource(R.string.setting_timer_cues),
                        subtitle = stringResource(R.string.setting_timer_cues_desc),
                        checked = progress.relaxedPacing,
                        onToggle = onToggleRelaxedPacing,
                    )
                    ToggleRow(
                        title = stringResource(R.string.setting_assist_cues),
                        subtitle = stringResource(R.string.setting_assist_cues_desc),
                        checked = progress.assistCues,
                        onToggle = onToggleAssistCues,
                    )
                    ToggleRow(
                        title = stringResource(R.string.setting_large_type),
                        subtitle = stringResource(R.string.setting_large_type_desc),
                        checked = progress.largeType,
                        onToggle = onToggleLargeType,
                    )
                    ToggleRow(
                        title = stringResource(R.string.setting_audio),
                        subtitle = stringResource(R.string.setting_audio_desc),
                        checked = progress.audioEnabled,
                        onToggle = onToggleAudio,
                    )
                    ToggleRow(
                        title = stringResource(R.string.setting_haptics),
                        subtitle = stringResource(R.string.setting_haptics_desc),
                        checked = progress.hapticsEnabled,
                        onToggle = onToggleHaptics,
                    )
                }
            }
        }

        // Concise Logic Rule Codices
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "QEMER RULE CODEX",
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentMuted,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = BasaltDeep,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MathRule.entries.forEach { rule ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rule.title, style = MaterialTheme.typography.titleMedium, color = ParchmentPrimary)
                                Text(rule.compactInstruction, style = MaterialTheme.typography.labelSmall, color = ParchmentMuted)
                            }
                            Text(
                                text = rule.formulaLabel,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = BrassGold,
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TerracottaWarm),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reset_journey_button"),
            ) {
                Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Return Journey to Level 1", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = ParchmentPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = ParchmentMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = BasaltVoid,
                checkedTrackColor = BrassGold,
                uncheckedThumbColor = ParchmentMuted,
                uncheckedTrackColor = BasaltSurface,
            ),
        )
    }
}
