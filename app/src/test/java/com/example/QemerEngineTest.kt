package com.example

import com.example.core.engine.BoardStateMachine
import com.example.core.engine.GamePhase
import com.example.core.engine.MathRule
import com.example.core.engine.PuzzleGenerator
import com.example.core.engine.TapResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QemerEngineTest {

    @Test
    fun generatorIsDeterministicAndValidAcross40Levels() {
        for (level in 1..40) {
            val a = PuzzleGenerator.generate(level)
            val b = PuzzleGenerator.generate(level)
            assertEquals("Seed must be deterministic for level $level", a.seed, b.seed)
            assertEquals("Rule must match for level $level", a.rule, b.rule)
            assertEquals("Solution must match for level $level", a.expectedSolution, b.expectedSolution)
            assertTrue("Puzzle must be valid for level $level", PuzzleGenerator.isValid(a))
        }
    }

    @Test
    fun stateMachineRecoversSoftlyFromFracturedEchoAndClearsBoard() {
        val puzzle = PuzzleGenerator.generate(level = 1)
        assertEquals(MathRule.EXACT_ECHO, puzzle.rule)
        var state = BoardStateMachine.createSession(puzzle, currentStreak = 2)
            .copy(phase = GamePhase.SOLVE)

        // Tap a wrong tile first
        val wrongIndex = puzzle.tiles.indices.first { it != puzzle.expectedSolution.first() }
        val fractured = BoardStateMachine.onTileTapped(state, wrongIndex, currentStreak = 2, elapsedBoardMs = 1500L)
        assertTrue(fractured is TapResult.Fractured)
        state = (fractured as TapResult.Fractured).nextState
        assertEquals(GamePhase.FRACTURE_RECOVER, state.phase)
        assertEquals(1, state.mistakesThisBoard)

        // Recover back into SOLVE
        state = BoardStateMachine.recoverFromFracture(state)
        assertEquals(GamePhase.SOLVE, state.phase)

        // Now complete the sequence
        puzzle.expectedSolution.forEachIndexed { idx, expectedTile ->
            val res = BoardStateMachine.onTileTapped(state, expectedTile, currentStreak = 0, elapsedBoardMs = 4200L)
            if (idx < puzzle.expectedSolution.lastIndex) {
                assertTrue(res is TapResult.Correct)
                state = (res as TapResult.Correct).nextState
            } else {
                assertTrue(res is TapResult.BoardCleared)
                val cleared = res as TapResult.BoardCleared
                assertEquals(GamePhase.RESOLVE, cleared.nextState.phase)
                assertTrue(cleared.shardsEarned > 0)
            }
        }
    }
}
