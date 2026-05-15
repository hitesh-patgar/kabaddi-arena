package com.kabaddi.arena.data

import androidx.lifecycle.LiveData
import com.kabaddi.arena.data.dao.MatchDao
import com.kabaddi.arena.data.dao.MatchEventDao
import com.kabaddi.arena.data.entity.Match
import com.kabaddi.arena.data.entity.MatchEvent

class MatchRepository(
    private val matchDao: MatchDao,
    private val eventDao: MatchEventDao
) {
    val allMatches: LiveData<List<Match>> = matchDao.getAllMatches()

    suspend fun insertMatch(match: Match): Long = matchDao.insertMatch(match)
    suspend fun updateMatch(match: Match) = matchDao.updateMatch(match)
    suspend fun deleteMatch(match: Match) = matchDao.deleteMatch(match)
    suspend fun getMatchById(id: Int): Match? = matchDao.getMatchById(id)

    suspend fun insertEvent(event: MatchEvent) = eventDao.insertEvent(event)
    suspend fun deleteEvent(event: MatchEvent) = eventDao.deleteEvent(event)
    suspend fun getEventsForMatch(matchId: Int): List<MatchEvent> = eventDao.getEventsForMatch(matchId)
    suspend fun getLastEvent(matchId: Int): MatchEvent? = eventDao.getLastEvent(matchId)
    suspend fun getEventsByRaidId(matchId: Int, raidId: Long): List<MatchEvent> = eventDao.getEventsByRaidId(matchId, raidId)
    suspend fun deleteEventsByRaidId(matchId: Int, raidId: Long) = eventDao.deleteEventsByRaidId(matchId, raidId)

    fun calculateRaidSuccess(match: Match): Float {
        if (match.totalRaids == 0) return 0f
        return (match.successfulRaids.toFloat() / match.totalRaids) * 100
    }

    fun calculateTackleSuccess(match: Match): Float {
        if (match.totalTackles == 0) return 0f
        return (match.successfulTackles.toFloat() / match.totalTackles) * 100
    }

    fun calculateTotalPoints(match: Match): Int {
        // Touch points + Bonus points + Successful tackles (1 each) + Super tackles (2 each)
        return match.touchPoints + match.bonusPoints + match.successfulTackles + (match.superTackles * 2)
    }
}
