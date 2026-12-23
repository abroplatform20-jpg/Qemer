package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.core.engine.BoardSkin
import com.example.core.engine.SoundPack

@Entity(tableName = "player_progress")
data class PlayerProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentLevel: Int = 1,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val boardsCleared: Int = 0,
    val resonanceShards: Int = 20,
    val totalScore: Long = 0L,
    val zeroHintClears: Int = 0,
    val mirrorClears: Int = 0,
    val sumClears: Int = 0,
    val shiftOrModClears: Int = 0,
    val shrineLanternsLit: Int = 1,
    val unlockedSkinsCsv: String = BoardSkin.AXUM_BASALT.id,
    val selectedSkinId: String = BoardSkin.AXUM_BASALT.id,
    val unlockedPacksCsv: String = SoundPack.TIZITA.id,
    val selectedPackId: String = SoundPack.TIZITA.id,
    val unlockedStampsCsv: String = "",
    val highContrast: Boolean = false,
    val relaxedPacing: Boolean = false,
    val assistCues: Boolean = true,
    val audioEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val largeType: Boolean = false,
    val schemaVersion: Int = 1,
    val updatedAtMs: Long = System.currentTimeMillis(),
) {
    fun unlockedSkinSet(): Set<String> =
        unlockedSkinsCsv.split(",").filter { it.isNotBlank() }.toSet()

    fun unlockedPackSet(): Set<String> =
        unlockedPacksCsv.split(",").filter { it.isNotBlank() }.toSet()

    fun unlockedStampSet(): Set<String> =
        unlockedStampsCsv.split(",").filter { it.isNotBlank() }.toSet()
}
