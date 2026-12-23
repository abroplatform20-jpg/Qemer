package com.example.core.engine

import androidx.annotation.DrawableRes
import com.example.R

enum class GamePhase {
    IDLE,
    TELEGRAPH,
    SOLVE,
    FRACTURE_RECOVER,
    RESOLVE,
    TRANSITION,
}

enum class MathRule(
    val shortCode: String,
    val title: String,
    val formulaLabel: String,
    val compactInstruction: String,
) {
    EXACT_ECHO(
        shortCode = "ECHO",
        title = "Harmonic Echo",
        formulaLabel = "xᵢ → xᵢ",
        compactInstruction = "Tap lit relics in order",
    ),
    ASCENDING_SORT(
        shortCode = "ASC ↑",
        title = "Rising Numerals",
        formulaLabel = "min → max",
        compactInstruction = "Tap lit relics lowest to highest",
    ),
    MIRROR_HORIZONTAL(
        shortCode = "MIR ↔",
        title = "Lalibela Mirror",
        formulaLabel = "(r, c) → (r, N-1-c)",
        compactInstruction = "Mirror left ↔ right in order",
    ),
    MIRROR_VERTICAL(
        shortCode = "MIR ↕",
        title = "Stele Reflection",
        formulaLabel = "(r, c) → (N-1-r, c)",
        compactInstruction = "Mirror top ↕ bottom in order",
    ),
    SHIFT_PLUS_ONE(
        shortCode = "+1",
        title = "Sacred Step +1",
        formulaLabel = "v → (v mod N²) + 1",
        compactInstruction = "Tap each value +1",
    ),
    SHIFT_MINUS_ONE(
        shortCode = "-1",
        title = "Echo Step -1",
        formulaLabel = "v → ((v-2) mod N²) + 1",
        compactInstruction = "Tap each value -1",
    ),
    PAIR_SUM_TARGET(
        shortCode = "Σ",
        title = "Weave Sum",
        formulaLabel = "a + b = T",
        compactInstruction = "Tap pairs that sum to target",
    ),
    MODULO_CYCLE(
        shortCode = "MOD 3",
        title = "Triad Cycle",
        formulaLabel = "v ≡ r (mod 3)",
        compactInstruction = "Tap lit relics matching mod 3",
    ),
}

enum class WeaveShape {
    DIAMOND,
    CROSS,
    CIRCLE,
    TRIANGLE,
    HEXAGON,
    LOZENGE,
}

enum class Chapter(
    val id: String,
    val title: String,
    val regionTag: String,
    val spiritTheme: String,
    val minLevel: Int,
    @param:DrawableRes val backdropRes: Int,
    val tintHex: Long,
    val accentHex: Long,
    val secondaryAccentHex: Long,
) {
    AXUM(
        id = "axum",
        title = "Axum Steles",
        regionTag = "Northern Monoliths",
        spiritTheme = "Mentorship & Origin",
        minLevel = 1,
        backdropRes = R.drawable.img_bg_axum_1798036358799,
        tintHex = 0x55120E0B,
        accentHex = 0xFFE5AE49,
        secondaryAccentHex = 0xFFC76B38,
    ),
    TIGRAY(
        id = "tigray",
        title = "Tigray Highlands",
        regionTag = "Cliffside Terraces",
        spiritTheme = "Debo · Shared Effort",
        minLevel = 6,
        backdropRes = R.drawable.img_bg_tigray_1798036359405,
        tintHex = 0x5A1C120B,
        accentHex = 0xFFF2A950,
        secondaryAccentHex = 0xFFB85432,
    ),
    GONDAR(
        id = "gondar",
        title = "Gondar Stoneworks",
        regionTag = "Lantern Courtyards",
        spiritTheme = "Bunna · Quiet Focus",
        minLevel = 12,
        backdropRes = R.drawable.img_bg_gondar_1798036358904,
        tintHex = 0x5A0D121A,
        accentHex = 0xFFE6BE6A,
        secondaryAccentHex = 0xFF5D9B9B,
    ),
    HARAR(
        id = "harar",
        title = "Harar Alleyways",
        regionTag = "Woven Courtyards",
        spiritTheme = "Storytelling Circles",
        minLevel = 18,
        backdropRes = R.drawable.img_bg_harar_rift_1798036358522,
        tintHex = 0x66261111,
        accentHex = 0xFFE38B4F,
        secondaryAccentHex = 0xFF5BA88E,
    ),
    RIFT_VALLEY(
        id = "rift",
        title = "Rift Valley Horizon",
        regionTag = "Acacia Dusk",
        spiritTheme = "Endless Harmony",
        minLevel = 25,
        backdropRes = R.drawable.img_bg_harar_rift_1798036358522,
        tintHex = 0x4A18110A,
        accentHex = 0xFFF5C96B,
        secondaryAccentHex = 0xFF81B27A,
    );

    companion object {
        fun forLevel(level: Int): Chapter {
            return entries.lastOrNull { level >= it.minLevel } ?: AXUM
        }
    }
}

enum class BoardSkin(
    val id: String,
    val title: String,
    val subtitle: String,
    val costShards: Int,
    val stoneTopHex: Long,
    val stoneBottomHex: Long,
    val rimHex: Long,
    val glowHex: Long,
    val inlayHex: Long,
) {
    AXUM_BASALT(
        id = "axum_basalt",
        title = "Axum Basalt",
        subtitle = "Volcanic stone & brushed gold",
        costShards = 0,
        stoneTopHex = 0xFF2B2420,
        stoneBottomHex = 0xFF181412,
        rimHex = 0xFFC89B49,
        glowHex = 0xFFF5B942,
        inlayHex = 0xFF6B5335,
    ),
    MESOB_WEAVE(
        id = "mesob_weave",
        title = "Mesob Amber",
        subtitle = "Woven reed & warm terracotta",
        costShards = 45,
        stoneTopHex = 0xFF3E261C,
        stoneBottomHex = 0xFF21130E,
        rimHex = 0xFFE08C4B,
        glowHex = 0xFFFFCA68,
        inlayHex = 0xFF91442A,
    ),
    GONDAR_BRONZE(
        id = "gondar_bronze",
        title = "Gondar Bronze",
        subtitle = "Lantern slate & highland teal",
        costShards = 90,
        stoneTopHex = 0xFF1D282C,
        stoneBottomHex = 0xFF10171A,
        rimHex = 0xFF7CB7A8,
        glowHex = 0xFFEAC773,
        inlayHex = 0xFF3C6464,
    ),
    RIFT_OBSIDIAN(
        id = "rift_obsidian",
        title = "Rift Obsidian",
        subtitle = "Dark glass & crimson tibeb",
        costShards = 150,
        stoneTopHex = 0xFF1C1720,
        stoneBottomHex = 0xFF0E0B11,
        rimHex = 0xFFD96459,
        glowHex = 0xFFFFD37A,
        inlayHex = 0xFF69353F,
    );

    companion object {
        fun byId(id: String): BoardSkin = entries.firstOrNull { it.id == id } ?: AXUM_BASALT
    }
}

enum class SoundPack(
    val id: String,
    val title: String,
    val scaleLabel: String,
    val costShards: Int,
    /** Frequencies in Hz for pentatonic modal scale (9 notes) */
    val scaleHz: DoubleArray,
) {
    TIZITA(
        id = "tizita",
        title = "Krar · Tizita",
        scaleLabel = "Warm nostalgic pentatonic",
        costShards = 0,
        scaleHz = doubleArrayOf(261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33, 659.25, 783.99),
    ),
    BATI(
        id = "bati",
        title = "Begena · Bati",
        scaleLabel = "Radiant ceremonial fifths",
        costShards = 60,
        scaleHz = doubleArrayOf(261.63, 329.63, 349.23, 392.00, 493.88, 523.25, 659.25, 698.46, 783.99),
    ),
    AMBASSEL(
        id = "ambassel",
        title = "Masinko · Ambassel",
        scaleLabel = "Mystic highland twilight",
        costShards = 110,
        scaleHz = doubleArrayOf(261.63, 277.18, 349.23, 392.00, 415.30, 523.25, 554.37, 698.46, 783.99),
    );

    companion object {
        fun byId(id: String): SoundPack = entries.firstOrNull { it.id == id } ?: TIZITA
    }
}

enum class MasteryStamp(
    val id: String,
    val title: String,
    val subtitle: String,
    val rewardShards: Int,
) {
    FIRST_ECHO("first_echo", "First Echo", "Restore your first relic board", 10),
    BUNNA_CALM("bunna_calm", "Bunna Calm", "Clear 5 boards with zero hints", 25),
    DEBO_STREAK("debo_streak", "Debo Circle", "Reach a 5-board streak", 30),
    MIRROR_EYE("mirror_eye", "Mirror Eye", "Solve 3 reflection boards", 25),
    SUM_ALCHEMIST("sum_alchemist", "Sum Weaver", "Solve 3 pair-sum boards", 25),
    SHIFT_SCHOLAR("shift_scholar", "Qemer Scholar", "Solve 3 shift or modulo boards", 30),
    SPEED_WEAVER("speed_weaver", "Swift Krar", "Restore a board in under 10s", 35),
    SHRINE_KEEPER("shrine_keeper", "Lantern Keeper", "Ignite 6 lanterns in the Shrine", 40),
    COLLECTOR("collector", "Artisan Patron", "Unlock a skin or tuning pack", 20),
    HIGHLAND_SAGE("highland_sage", "Axum Sage", "Reach Level 15 in one journey", 50);
}

data class RelicTile(
    val index: Int,
    val row: Int,
    val col: Int,
    val value: Int,
    val geezGlyph: String,
    val weaveShape: WeaveShape,
    val pitchIndex: Int,
)

data class BoardPuzzle(
    val level: Int,
    val seed: Long,
    val chapter: Chapter,
    val gridSize: Int,
    val rule: MathRule,
    val tiles: List<RelicTile>,
    /** Tile indices illuminated during TELEGRAPH phase */
    val telegraphSequence: List<Int>,
    /** Tile indices player must tap during SOLVE phase */
    val expectedSolution: List<Int>,
    /** Target sum or modulo remainder when applicable */
    val targetValue: Int? = null,
    val telegraphStepMs: Long,
    val timeLimitSeconds: Int,
)

data class Particle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val life: Float,
    val maxLife: Float,
    val radius: Float,
    val colorHex: Long,
)

data class GameSessionState(
    val phase: GamePhase = GamePhase.IDLE,
    val puzzle: BoardPuzzle,
    val activeTelegraphIndex: Int = -1,
    val telegraphStepPosition: Int = -1,
    val solvedTileIndices: List<Int> = emptyList(),
    val inputCursor: Int = 0,
    val mistakesThisBoard: Int = 0,
    val hintsUsedThisBoard: Int = 0,
    val fracturedTileIndex: Int? = null,
    val hintedTileIndex: Int? = null,
    val calloutText: String? = null,
    val lastShardsEarned: Int = 0,
    val lastClearMillis: Long = 0L,
    val perfectRecall: Boolean = true,
    val comboMultiplier: Int = 1,
    val timerRemainingSec: Float = 45f,
    val totalTimerSec: Float = 45f,
    val newlyUnlockedStamps: List<MasteryStamp> = emptyList(),
)

object GeezNumerals {
    private val numerals = listOf(
        "፩", "፪", "፫", "፬", "፭", "፮", "፯", "፰", "፱", "፲",
        "፲፩", "፲፪", "፲፫", "፲፬", "፲፭", "፲፮",
    )

    fun format(value: Int): String {
        return numerals.getOrElse(value - 1) { value.toString() }
    }
}
