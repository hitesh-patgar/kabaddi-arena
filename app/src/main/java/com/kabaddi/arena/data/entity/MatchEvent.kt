package com.kabaddi.arena.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_events")
data class MatchEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val matchId: Int,
    val eventType: String,
    val timestamp: Long = System.currentTimeMillis(),
    val zoneX: Float = 0f,
    val zoneY: Float = 0f,
    val raidId: Long = 0L  // Groups events from same raid
)
