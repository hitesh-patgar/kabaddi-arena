package com.kabaddi.arena.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val playerName: String,
    val opponentTeam: String,
    val matchDate: String,
    val totalRaids: Int = 0,
    val successfulRaids: Int = 0,
    val totalTackles: Int = 0,
    val successfulTackles: Int = 0,
    val touchPoints: Int = 0,
    val bonusPoints: Int = 0,
    val superTackles: Int = 0,
    val videoLink: String = ""
)
