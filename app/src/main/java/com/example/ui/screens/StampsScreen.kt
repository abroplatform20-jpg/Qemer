package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.engine.MasteryStamp
import com.example.data.local.BoardHistoryEntity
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
fun StampsScreen(
    progress: PlayerProgressEntity,
    history: List<BoardHistoryEntity>,
    modifier: Modifier = Modifier,
) {
    val unlockedSet = progress.unlockedStampSet()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BasaltVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Mastery Stamps",
                    style = MaterialTheme.typography.headlineLarge,
                    color = BrassBright,
                )
                Text(
                    text = "${unlockedSet.size} of ${MasteryStamp.entries.size} seals earned across your journey.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentSecondary,
                )
            }
        }

        // Top Summary Metrics Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(BasaltDeep)
                    .border(1.dp, BrassGold.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                    .padding(vertical = 14.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StampStat("SCORE", progress.totalScore.toString())
                StampStat("CLEARED", progress.boardsCleared.toString())
                StampStat("NO-HINT", progress.zeroHintClears.toString())
                StampStat("BEST", progress.bestStreak.toString())
            }
        }

        items(MasteryStamp.entries) { stamp ->
            val earned = stamp.id in unlockedSet
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (earned) BasaltSurface else BasaltDeep,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (earned) BrassGold.copy(alpha = 0.52f) else BasaltSurface,
                        shape = RoundedCornerShape(18.dp),
                    ),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                if (earned) BrassGold.copy(alpha = 0.2f) else BasaltVoid
                            )
                            .border(
                                width = 1.5.dp,
                                color = if (earned) BrassGold else ParchmentMuted.copy(alpha = 0.3f),
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (earned) Icons.Filled.WorkspacePremium else Icons.Filled.Lock,
                            contentDescription = stamp.title,
                            tint = if (earned) BrassBright else ParchmentMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stamp.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (earned) ParchmentPrimary else ParchmentMuted,
                        )
                        Text(
                            text = stamp.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParchmentSecondary.copy(alpha = if (earned) 0.9f else 0.55f),
                        )
                    }

                    if (earned) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Earned",
                            tint = AcaciaSage,
                            modifier = Modifier.size(22.dp),
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = BrassGold.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "+${stamp.rewardShards}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = BrassGold.copy(alpha = 0.8f),
                            )
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            TibebBorderStrip(height = 8.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = BrassGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "RECENT ECHOES",
                    style = MaterialTheme.typography.labelLarge,
                    color = ParchmentMuted,
                )
            }
        }

        if (history.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = BasaltDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Restore your first relic board to begin your carved ledger.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentMuted,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            items(history) { entry ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BasaltDeep,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "LVL ${entry.level} · ${entry.ruleCode} (${entry.seedCode})",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = ParchmentPrimary,
                            )
                            Text(
                                text = entry.chapterTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = ParchmentMuted,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "+${entry.shardsEarned} ✦",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = if (entry.perfectRecall) AcaciaSage else BrassBright,
                            )
                            Text(
                                text = "${(entry.clearTimeMs / 100f).toInt() / 10f}s",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (entry.perfectRecall) AcaciaSage else TerracottaWarm,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StampStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 18.sp,
            color = BrassBright,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ParchmentMuted,
        )
    }
}
