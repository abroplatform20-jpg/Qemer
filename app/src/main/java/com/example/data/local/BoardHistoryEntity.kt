package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "board_history")
data class BoardHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val level: Int,
    val seedCode: String,
    val ruleCode: String,
    val chapterTitle: String,
    val clearTimeMs: Long,
    val perfectRecall: Boolean,
    val shardsEarned: Int,
    val completedAtMs: Long = System.currentTimeMillis(),
)
