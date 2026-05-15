package com.kabaddi.arena.data.dao

import androidx.room.*
import com.kabaddi.arena.data.entity.MatchEvent

@Dao
interface MatchEventDao {
    @Insert
    suspend fun insertEvent(event: MatchEvent)

    @Delete
    suspend fun deleteEvent(event: MatchEvent)

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY timestamp DESC")
    suspend fun getEventsForMatch(matchId: Int): List<MatchEvent>

    @Query("SELECT * FROM match_events WHERE matchId = :matchId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastEvent(matchId: Int): MatchEvent?
    
    @Update
    suspend fun updateEvent(event: MatchEvent)
    
    @Query("SELECT * FROM match_events WHERE zoneX = 0.0 AND zoneY = 0.0")
    suspend fun getEventsWithZeroCoordinates(): List<MatchEvent>
    
    @Query("SELECT * FROM match_events WHERE matchId = :matchId AND raidId = :raidId")
    suspend fun getEventsByRaidId(matchId: Int, raidId: Long): List<MatchEvent>
    
    @Query("DELETE FROM match_events WHERE matchId = :matchId AND raidId = :raidId")
    suspend fun deleteEventsByRaidId(matchId: Int, raidId: Long)
}
