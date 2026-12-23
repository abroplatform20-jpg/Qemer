package com.example.core.engine

/**
 * Deterministic SplitMix64 PRNG so every level seed generates the exact same puzzle
 * across devices and sessions.
 */
class SeededRng(seed: Long) {
    private var state: Long = seed

    fun nextLong(): Long {
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive" }
        val r = nextLong() ushr 1
        return (r % bound.toLong()).toInt()
    }

    fun nextInt(origin: Int, bound: Int): Int {
        require(bound > origin) { "bound must exceed origin" }
        return origin + nextInt(bound - origin)
    }

    fun <T> shuffled(items: List<T>): List<T> {
        val list = items.toMutableList()
        for (i in list.lastIndex downTo 1) {
            val j = nextInt(i + 1)
            val tmp = list[i]
            list[i] = list[j]
            list[j] = tmp
        }
        return list
    }

    companion object {
        fun deriveLevelSeed(level: Int, journeySalt: Long = 2026L): Long {
            val mix = (level.toLong() * 0x9E3779B97F4A7C15UL.toLong()) xor journeySalt
            return mix xor (mix ushr 17)
        }
    }
}
