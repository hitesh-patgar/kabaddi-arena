package com.kabaddi.arena.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kabaddi.arena.data.entity.Match

@Dao
interface MatchDao {
    @Insert
    suspend fun insertMatch(match: Match): Long

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)

    @Query("SELECT * FROM matches ORDER BY id DESC")
    fun getAllMatches(): LiveData<List<Match>>

    @Query("SELECT * FROM matches WHERE id = :matchId")
    suspend fun getMatchById(matchId: Int): Match?
}
