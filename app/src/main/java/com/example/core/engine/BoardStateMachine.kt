package com.example.core.engine

import kotlin.math.max
import kotlin.math.min

sealed interface TapResult {
    data class Correct(
        val tileIndex: Int,
        val progress: Int,
        val total: Int,
        val nextState: GameSessionState,
    ) : TapResult

    data class BoardCleared(
        val tileIndex: Int,
        val shardsEarned: Int,
        val callout: String,
        val nextState: GameSessionState,
    ) : TapResult

    data class Fractured(
        val tileIndex: Int,
        val expectedTileIndex: Int,
        val nextState: GameSessionState,
    ) : TapResult

    data object Ignored : TapResult
}

/**
 * Pure deterministic BoardStateMachine implementing:
 * IDLE -> TELEGRAPH -> SOLVE -> RESOLVE -> FRACTURE_RECOVER -> TRANSITION
 */
object BoardStateMachine {

    fun createSession(puzzle: BoardPuzzle, currentStreak: Int): GameSessionState {
        return GameSessionState(
            phase = GamePhase.TELEGRAPH,
            puzzle = puzzle,
            activeTelegraphIndex = -1,
            telegraphStepPosition = -1,
            solvedTileIndices = emptyList(),
            inputCursor = 0,
            mistakesThisBoard = 0,
            hintsUsedThisBoard = 0,
            fracturedTileIndex = null,
            hintedTileIndex = null,
            calloutText = null,
            lastShardsEarned = 0,
            lastClearMillis = 0L,
            perfectRecall = true,
            comboMultiplier = computeMultiplier(currentStreak),
            timerRemainingSec = puzzle.timeLimitSeconds.toFloat(),
            totalTimerSec = puzzle.timeLimitSeconds.toFloat(),
        )
    }

    fun computeMultiplier(streak: Int): Int = min(5, 1 + (streak / 3))

    fun onTileTapped(
        state: GameSessionState,
        tappedIndex: Int,
        currentStreak: Int,
        elapsedBoardMs: Long,
    ): TapResult {
        if (state.phase != GamePhase.SOLVE) return TapResult.Ignored
        val expectedList = state.puzzle.expectedSolution
        if (state.inputCursor >= expectedList.size) return TapResult.Ignored

        val isOrderFlexible = state.puzzle.rule == MathRule.PAIR_SUM_TARGET ||
            state.puzzle.rule == MathRule.MODULO_CYCLE

        val expectedIndex = expectedList[state.inputCursor]
        val remainingExpected = expectedList.filterNot { it in state.solvedTileIndices }

        val isHit = if (isOrderFlexible) {
            tappedIndex in remainingExpected
        } else {
            tappedIndex == expectedIndex
        }

        if (!isHit) {
            // Soft Fractured Echo — never Game Over!
            return TapResult.Fractured(
                tileIndex = tappedIndex,
                expectedTileIndex = if (isOrderFlexible) remainingExpected.first() else expectedIndex,
                nextState = state.copy(
                    phase = GamePhase.FRACTURE_RECOVER,
                    fracturedTileIndex = tappedIndex,
                    hintedTileIndex = if (isOrderFlexible) remainingExpected.first() else expectedIndex,
                    mistakesThisBoard = state.mistakesThisBoard + 1,
                    perfectRecall = false,
                    comboMultiplier = 1,
                    calloutText = "Fractured Echo",
                ),
            )
        }

        val updatedSolved = state.solvedTileIndices + tappedIndex
        val nextCursor = state.inputCursor + 1
        val isComplete = nextCursor >= expectedList.size

        if (isComplete) {
            val baseShards = 6 + state.puzzle.level / 2 + (state.puzzle.gridSize - 3) * 4
            val perfectBonus = if (state.perfectRecall && state.hintsUsedThisBoard == 0) 5 else 0
            val speedBonus = if (elapsedBoardMs in 1..12_000L) 3 else 0
            val multiplier = computeMultiplier(currentStreak + 1)
            val totalShards = max(5, (baseShards + perfectBonus + speedBonus) * multiplier / 2 + 3)

            val callout = when {
                state.perfectRecall && elapsedBoardMs < 10_000L -> "Luminous Flow!"
                state.perfectRecall && state.hintsUsedThisBoard == 0 -> "Perfect Recall"
                currentStreak + 1 >= 5 -> "Debo Harmony ×$multiplier"
                else -> "Relic Restored"
            }

            return TapResult.BoardCleared(
                tileIndex = tappedIndex,
                shardsEarned = totalShards,
                callout = callout,
                nextState = state.copy(
                    phase = GamePhase.RESOLVE,
                    solvedTileIndices = updatedSolved,
                    inputCursor = nextCursor,
                    fracturedTileIndex = null,
                    hintedTileIndex = null,
                    lastShardsEarned = totalShards,
                    lastClearMillis = elapsedBoardMs,
                    comboMultiplier = multiplier,
                    calloutText = callout,
                ),
            )
        }

        return TapResult.Correct(
            tileIndex = tappedIndex,
            progress = nextCursor,
            total = expectedList.size,
            nextState = state.copy(
                solvedTileIndices = updatedSolved,
                inputCursor = nextCursor,
                fracturedTileIndex = null,
                hintedTileIndex = null,
            ),
        )
    }

    fun recoverFromFracture(state: GameSessionState): GameSessionState {
        if (state.phase != GamePhase.FRACTURE_RECOVER) return state
        return state.copy(
            phase = GamePhase.SOLVE,
            fracturedTileIndex = null,
            calloutText = null,
        )
    }

    fun requestHint(state: GameSessionState): GameSessionState {
        if (state.phase != GamePhase.SOLVE) return state
        val isOrderFlexible = state.puzzle.rule == MathRule.PAIR_SUM_TARGET ||
            state.puzzle.rule == MathRule.MODULO_CYCLE
        val nextExpected = if (isOrderFlexible) {
            state.puzzle.expectedSolution.firstOrNull { it !in state.solvedTileIndices }
        } else {
            state.puzzle.expectedSolution.getOrNull(state.inputCursor)
        } ?: return state

        return state.copy(
            hintedTileIndex = nextExpected,
            hintsUsedThisBoard = state.hintsUsedThisBoard + 1,
            perfectRecall = false,
            calloutText = "Whispered Tile",
        )
    }
}
