package com.example.core.engine

import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic math-memory puzzle generator with guaranteed unique solvability
 * and smooth escalating chapter progression.
 */
object PuzzleGenerator {

    fun generate(level: Int, explicitSeed: Long? = null): BoardPuzzle {
        val safeLevel = max(1, level)
        val seed = explicitSeed ?: SeededRng.deriveLevelSeed(safeLevel)
        val rng = SeededRng(seed)
        val chapter = Chapter.forLevel(safeLevel)

        val gridSize = when {
            safeLevel < 8 -> 3
            safeLevel % 4 == 0 && safeLevel >= 8 -> 4
            safeLevel >= 12 -> 4
            else -> 3
        }
        val tileCount = gridSize * gridSize

        val rule = chooseRuleForLevel(safeLevel, gridSize, rng)
        val rawValues = rng.shuffled((1..tileCount).toList())
        val shapes = WeaveShape.entries

        val tiles = rawValues.mapIndexed { index, value ->
            val row = index / gridSize
            val col = index % gridSize
            RelicTile(
                index = index,
                row = row,
                col = col,
                value = value,
                geezGlyph = GeezNumerals.format(value),
                weaveShape = shapes[(value - 1) % shapes.size],
                pitchIndex = (value - 1) % 9,
            )
        }

        val valueToIndex = tiles.associate { it.value to it.index }
        val maxVal = tileCount

        val baseSeqLen = when {
            safeLevel == 1 -> 3
            safeLevel == 2 -> 3
            safeLevel <= 4 -> 4
            safeLevel <= 7 -> 4
            safeLevel <= 11 -> 5
            safeLevel <= 16 -> 5
            else -> min(7, 5 + (safeLevel - 15) / 6)
        }

        var targetValue: Int? = null
        val telegraphSequence: List<Int>
        val expectedSolution: List<Int>

        when (rule) {
            MathRule.EXACT_ECHO -> {
                telegraphSequence = rng.shuffled(tiles.indices.toList()).take(baseSeqLen)
                expectedSolution = telegraphSequence
            }

            MathRule.ASCENDING_SORT -> {
                val subset = rng.shuffled(tiles.indices.toList()).take(min(tileCount, baseSeqLen))
                telegraphSequence = subset
                expectedSolution = subset.sortedBy { tiles[it].value }
            }

            MathRule.MIRROR_HORIZONTAL -> {
                // Avoid center column for 3x3 when possible so every reflection moves visibly
                val candidates = tiles.filter { !(gridSize % 2 == 1 && it.col == gridSize / 2) }
                    .map { it.index }
                    .ifEmpty { tiles.indices.toList() }
                telegraphSequence = rng.shuffled(candidates).take(min(candidates.size, baseSeqLen))
                expectedSolution = telegraphSequence.map { idx ->
                    val t = tiles[idx]
                    val mirrorCol = (gridSize - 1) - t.col
                    t.row * gridSize + mirrorCol
                }
            }

            MathRule.MIRROR_VERTICAL -> {
                val candidates = tiles.filter { !(gridSize % 2 == 1 && it.row == gridSize / 2) }
                    .map { it.index }
                    .ifEmpty { tiles.indices.toList() }
                telegraphSequence = rng.shuffled(candidates).take(min(candidates.size, baseSeqLen))
                expectedSolution = telegraphSequence.map { idx ->
                    val t = tiles[idx]
                    val mirrorRow = (gridSize - 1) - t.row
                    mirrorRow * gridSize + t.col
                }
            }

            MathRule.SHIFT_PLUS_ONE -> {
                val seqLen = min(4, baseSeqLen)
                telegraphSequence = rng.shuffled(tiles.indices.toList()).take(seqLen)
                expectedSolution = telegraphSequence.map { idx ->
                    val shifted = (tiles[idx].value % maxVal) + 1
                    valueToIndex.getValue(shifted)
                }
                targetValue = 1
            }

            MathRule.SHIFT_MINUS_ONE -> {
                val seqLen = min(4, baseSeqLen)
                telegraphSequence = rng.shuffled(tiles.indices.toList()).take(seqLen)
                expectedSolution = telegraphSequence.map { idx ->
                    val v = tiles[idx].value
                    val shifted = if (v == 1) maxVal else v - 1
                    valueToIndex.getValue(shifted)
                }
                targetValue = -1
            }

            MathRule.PAIR_SUM_TARGET -> {
                // Build guaranteed complementary pair summing to target S
                val targetSum = if (gridSize == 3) {
                    rng.nextInt(8, 12) // e.g., 8..11 has multiple clean pairs in 1..9
                } else {
                    rng.nextInt(14, 19)
                }
                val validPairs = mutableListOf<Pair<Int, Int>>()
                for (a in 1..maxVal) {
                    val b = targetSum - a
                    if (b in (a + 1)..maxVal) {
                        validPairs.add(a to b)
                    }
                }
                val chosenPair = validPairs[rng.nextInt(validPairs.size)]
                val secondPair = validPairs.filter { it != chosenPair }.takeIf { it.isNotEmpty() }?.let {
                    it[rng.nextInt(it.size)]
                }

                val pairIndices = mutableListOf<Int>()
                pairIndices.add(valueToIndex.getValue(chosenPair.first))
                pairIndices.add(valueToIndex.getValue(chosenPair.second))
                if (secondPair != null && safeLevel >= 7) {
                    pairIndices.add(valueToIndex.getValue(secondPair.first))
                    pairIndices.add(valueToIndex.getValue(secondPair.second))
                }
                // Telegraph shows the target anchors briefly; player taps both tiles of the pairs
                telegraphSequence = pairIndices
                expectedSolution = pairIndices.sortedBy { tiles[it].value }
                targetValue = targetSum
            }

            MathRule.MODULO_CYCLE -> {
                val remainder = rng.nextInt(3) // 0, 1, or 2
                val matching = tiles.filter { it.value % 3 == remainder }.map { it.index }
                val nonMatching = tiles.filter { it.value % 3 != remainder }.map { it.index }
                // Telegraph shows matching anchors mixed with 2 decoys so player applies mod 3 filter
                val decoyCount = min(2, nonMatching.size)
                val pool = rng.shuffled(matching.take(min(4, matching.size)) + rng.shuffled(nonMatching).take(decoyCount))
                val required = pool.filter { tiles[it].value % 3 == remainder }
                telegraphSequence = pool
                expectedSolution = required.sortedBy { tiles[it].value }
                targetValue = remainder
            }
        }

        val telegraphStepMs = when {
            safeLevel <= 2 -> 760L
            safeLevel <= 6 -> 660L
            safeLevel <= 12 -> 560L
            else -> 480L
        }

        val timeLimitSec = when (rule) {
            MathRule.EXACT_ECHO -> 32
            MathRule.ASCENDING_SORT -> 38
            MathRule.MIRROR_HORIZONTAL, MathRule.MIRROR_VERTICAL -> 42
            MathRule.SHIFT_PLUS_ONE, MathRule.SHIFT_MINUS_ONE -> 45
            MathRule.PAIR_SUM_TARGET -> 48
            MathRule.MODULO_CYCLE -> 48
        } + (gridSize - 3) * 10

        val puzzle = BoardPuzzle(
            level = safeLevel,
            seed = seed,
            chapter = chapter,
            gridSize = gridSize,
            rule = rule,
            tiles = tiles,
            telegraphSequence = telegraphSequence,
            expectedSolution = expectedSolution,
            targetValue = targetValue,
            telegraphStepMs = telegraphStepMs,
            timeLimitSeconds = timeLimitSec,
        )

        check(isValid(puzzle)) { "Generated puzzle failed validation for level $safeLevel seed $seed" }
        return puzzle
    }

    private fun chooseRuleForLevel(level: Int, gridSize: Int, rng: SeededRng): MathRule {
        return when (level) {
            1 -> MathRule.EXACT_ECHO
            2 -> MathRule.ASCENDING_SORT
            3 -> MathRule.MIRROR_HORIZONTAL
            4 -> MathRule.SHIFT_PLUS_ONE
            5 -> MathRule.PAIR_SUM_TARGET
            6 -> MathRule.MIRROR_VERTICAL
            7 -> MathRule.SHIFT_MINUS_ONE
            8 -> MathRule.MODULO_CYCLE
            else -> {
                val pool = if (gridSize == 3) {
                    MathRule.entries
                } else {
                    listOf(
                        MathRule.EXACT_ECHO,
                        MathRule.ASCENDING_SORT,
                        MathRule.MIRROR_HORIZONTAL,
                        MathRule.MIRROR_VERTICAL,
                        MathRule.SHIFT_PLUS_ONE,
                        MathRule.SHIFT_MINUS_ONE,
                        MathRule.PAIR_SUM_TARGET,
                        MathRule.MODULO_CYCLE,
                    )
                }
                pool[rng.nextInt(pool.size)]
            }
        }
    }

    /** Guarantees all indices are in-bounds and solution is non-empty. */
    fun isValid(puzzle: BoardPuzzle): Boolean {
        val count = puzzle.gridSize * puzzle.gridSize
        if (puzzle.tiles.size != count) return false
        if (puzzle.telegraphSequence.isEmpty() || puzzle.expectedSolution.isEmpty()) return false
        if (puzzle.telegraphSequence.any { it !in 0 until count }) return false
        if (puzzle.expectedSolution.any { it !in 0 until count }) return false
        return true
    }

    /** Formats a short human-readable seed tag like AXM-4F82 */
    fun formatSeedCode(seed: Long, chapter: Chapter): String {
        val prefix = chapter.id.take(3).uppercase()
        val hex = (seed and 0xFFFFL).toString(16).uppercase().padStart(4, '0')
        return "$prefix-$hex"
    }
}
