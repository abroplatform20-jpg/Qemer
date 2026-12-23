package com.example.data.local

import com.example.core.engine.BoardPuzzle
import com.example.core.engine.BoardSkin
import com.example.core.engine.MasteryStamp
import com.example.core.engine.MathRule
import com.example.core.engine.PuzzleGenerator
import com.example.core.engine.SoundPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.max
import kotlin.math.min

class SaveRepository(private val dao: QemerDao) {

    val progressFlow: Flow<PlayerProgressEntity> = dao.observeProgress().map {
        it ?: PlayerProgressEntity()
    }

    val recentHistoryFlow: Flow<List<BoardHistoryEntity>> = dao.observeRecentHistory()

    suspend fun ensureInitialized(): PlayerProgressEntity {
        val existing = dao.getProgressOnce()
        if (existing != null) return existing
        val initial = PlayerProgressEntity()
        dao.upsertProgress(initial)
        return initial
    }

    suspend fun recordFracturedEcho() {
        val current = ensureInitialized()
        dao.upsertProgress(
            current.copy(
                currentStreak = 0,
                updatedAtMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun recordBoardClear(
        puzzle: BoardPuzzle,
        shardsEarned: Int,
        clearTimeMs: Long,
        perfectRecall: Boolean,
        hintsUsed: Int,
    ): List<MasteryStamp> {
        val current = ensureInitialized()
        val newStreak = current.currentStreak + 1
        val newCleared = current.boardsCleared + 1
        val newBestStreak = max(current.bestStreak, newStreak)
        val newZeroHint = current.zeroHintClears + if (hintsUsed == 0) 1 else 0
        val newMirror = current.mirrorClears + if (
            puzzle.rule == MathRule.MIRROR_HORIZONTAL || puzzle.rule == MathRule.MIRROR_VERTICAL
        ) 1 else 0
        val newSum = current.sumClears + if (puzzle.rule == MathRule.PAIR_SUM_TARGET) 1 else 0
        val newShiftOrMod = current.shiftOrModClears + if (
            puzzle.rule == MathRule.SHIFT_PLUS_ONE ||
            puzzle.rule == MathRule.SHIFT_MINUS_ONE ||
            puzzle.rule == MathRule.MODULO_CYCLE
        ) 1 else 0
        val newLevel = max(current.currentLevel, puzzle.level + 1)
        val lanternsLit = min(12, 1 + (newCleared / 2))

        val alreadyUnlocked = current.unlockedStampSet()
        val newlyEarned = mutableListOf<MasteryStamp>()

        fun checkStamp(stamp: MasteryStamp, condition: Boolean) {
            if (condition && stamp.id !in alreadyUnlocked) {
                newlyEarned.add(stamp)
            }
        }

        checkStamp(MasteryStamp.FIRST_ECHO, newCleared >= 1)
        checkStamp(MasteryStamp.BUNNA_CALM, newZeroHint >= 5)
        checkStamp(MasteryStamp.DEBO_STREAK, newBestStreak >= 5)
        checkStamp(MasteryStamp.MIRROR_EYE, newMirror >= 3)
        checkStamp(MasteryStamp.SUM_ALCHEMIST, newSum >= 3)
        checkStamp(MasteryStamp.SHIFT_SCHOLAR, newShiftOrMod >= 3)
        checkStamp(MasteryStamp.SPEED_WEAVER, clearTimeMs in 1..10_000L)
        checkStamp(MasteryStamp.SHRINE_KEEPER, lanternsLit >= 6)
        checkStamp(MasteryStamp.HIGHLAND_SAGE, newLevel >= 15)

        val bonusStampShards = newlyEarned.sumOf { it.rewardShards }
        val updatedStamps = (alreadyUnlocked + newlyEarned.map { it.id }).joinToString(",")

        val updatedProgress = current.copy(
            currentLevel = newLevel,
            currentStreak = newStreak,
            bestStreak = newBestStreak,
            boardsCleared = newCleared,
            resonanceShards = current.resonanceShards + shardsEarned + bonusStampShards,
            totalScore = current.totalScore + (shardsEarned * 120L) + if (perfectRecall) 250L else 0L,
            zeroHintClears = newZeroHint,
            mirrorClears = newMirror,
            sumClears = newSum,
            shiftOrModClears = newShiftOrMod,
            shrineLanternsLit = lanternsLit,
            unlockedStampsCsv = updatedStamps,
            updatedAtMs = System.currentTimeMillis(),
        )
        dao.upsertProgress(updatedProgress)

        dao.insertHistory(
            BoardHistoryEntity(
                level = puzzle.level,
                seedCode = PuzzleGenerator.formatSeedCode(puzzle.seed, puzzle.chapter),
                ruleCode = puzzle.rule.shortCode,
                chapterTitle = puzzle.chapter.title,
                clearTimeMs = clearTimeMs,
                perfectRecall = perfectRecall,
                shardsEarned = shardsEarned,
            )
        )
        return newlyEarned
    }

    suspend fun selectOrPurchaseSkin(skin: BoardSkin): Boolean {
        val current = ensureInitialized()
        val unlocked = current.unlockedSkinSet()
        if (skin.id in unlocked) {
            dao.upsertProgress(current.copy(selectedSkinId = skin.id, updatedAtMs = System.currentTimeMillis()))
            return true
        }
        if (current.resonanceShards < skin.costShards) return false
        val stampSet = current.unlockedStampSet() + MasteryStamp.COLLECTOR.id
        dao.upsertProgress(
            current.copy(
                resonanceShards = current.resonanceShards - skin.costShards,
                unlockedSkinsCsv = (unlocked + skin.id).joinToString(","),
                selectedSkinId = skin.id,
                unlockedStampsCsv = stampSet.joinToString(","),
                updatedAtMs = System.currentTimeMillis(),
            )
        )
        return true
    }

    suspend fun selectOrPurchaseSoundPack(pack: SoundPack): Boolean {
        val current = ensureInitialized()
        val unlocked = current.unlockedPackSet()
        if (pack.id in unlocked) {
            dao.upsertProgress(current.copy(selectedPackId = pack.id, updatedAtMs = System.currentTimeMillis()))
            return true
        }
        if (current.resonanceShards < pack.costShards) return false
        val stampSet = current.unlockedStampSet() + MasteryStamp.COLLECTOR.id
        dao.upsertProgress(
            current.copy(
                resonanceShards = current.resonanceShards - pack.costShards,
                unlockedPacksCsv = (unlocked + pack.id).joinToString(","),
                selectedPackId = pack.id,
                unlockedStampsCsv = stampSet.joinToString(","),
                updatedAtMs = System.currentTimeMillis(),
            )
        )
        return true
    }

    suspend fun updateAccessibility(transform: (PlayerProgressEntity) -> PlayerProgressEntity) {
        val current = ensureInitialized()
        dao.upsertProgress(transform(current).copy(updatedAtMs = System.currentTimeMillis()))
    }

    suspend fun resetJourneyProgress() {
        val current = ensureInitialized()
        dao.upsertProgress(
            current.copy(
                currentLevel = 1,
                currentStreak = 0,
                updatedAtMs = System.currentTimeMillis(),
            )
        )
    }
}
