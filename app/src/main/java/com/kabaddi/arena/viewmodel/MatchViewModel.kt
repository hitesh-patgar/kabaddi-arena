package com.kabaddi.arena.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.kabaddi.arena.data.MatchRepository
import com.kabaddi.arena.data.database.AppDatabase
import com.kabaddi.arena.data.entity.Match
import com.kabaddi.arena.data.entity.MatchEvent
import kotlinx.coroutines.launch

class MatchViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MatchRepository
    val allMatches: LiveData<List<Match>>

    private val _currentMatch = MutableLiveData<Match?>()
    val currentMatch: LiveData<Match?> = _currentMatch

    private val _eventLog = MutableLiveData<List<MatchEvent>>(emptyList())
    val eventLog: LiveData<List<MatchEvent>> = _eventLog

    init {
        val db = AppDatabase.getDatabase(application)
        repository = MatchRepository(db.matchDao(), db.matchEventDao())
        allMatches = repository.allMatches
    }

    // --- Match Setup ---
    fun createMatch(playerName: String, opponentTeam: String, matchDate: String, onCreated: (Int) -> Unit) {
        viewModelScope.launch {
            val match = Match(
                playerName = playerName,
                opponentTeam = opponentTeam,
                matchDate = matchDate
            )
            val id = repository.insertMatch(match)
            val created = repository.getMatchById(id.toInt())
            _currentMatch.postValue(created)
            onCreated(id.toInt())
        }
    }

    fun loadMatch(matchId: Int) {
        viewModelScope.launch {
            val match = repository.getMatchById(matchId)
            _currentMatch.postValue(match)
            val events = repository.getEventsForMatch(matchId)
            _eventLog.postValue(events)
        }
    }

    // --- Live Logger Actions ---
    suspend fun logEventSync(matchId: Int, eventType: String, zoneX: Float = 0f, zoneY: Float = 0f, raidId: Long = 0L) {
        android.util.Log.d("MatchViewModel", "logEventSync START: eventType=$eventType, matchId=$matchId, raidId=$raidId")
        
        val event = MatchEvent(matchId = matchId, eventType = eventType, zoneX = zoneX, zoneY = zoneY, raidId = raidId)
        repository.insertEvent(event)
        android.util.Log.d("MatchViewModel", "Event inserted into DB")

        val match = repository.getMatchById(matchId) ?: return
        android.util.Log.d("MatchViewModel", "Current match state BEFORE update: totalTackles=${match.totalTackles}, successfulTackles=${match.successfulTackles}, superTackles=${match.superTackles}, touchPoints=${match.touchPoints}, bonusPoints=${match.bonusPoints}")
        
        val updated = when (eventType) {
            "RAID_SUCCESS"   -> match.copy(totalRaids = match.totalRaids + 1, successfulRaids = match.successfulRaids + 1)
            "RAID_FAIL"      -> match.copy(totalRaids = match.totalRaids + 1)
            "EMPTY_RAID"     -> match.copy(totalRaids = match.totalRaids + 1, successfulRaids = match.successfulRaids + 1)
            "TOUCH_POINT"    -> match.copy(touchPoints = match.touchPoints + 1)
            "BONUS_POINT"    -> match.copy(bonusPoints = match.bonusPoints + 1)
            "TACKLE_SUCCESS" -> match.copy(totalTackles = match.totalTackles + 1, successfulTackles = match.successfulTackles + 1)
            "TACKLE_FAIL"    -> match.copy(totalTackles = match.totalTackles + 1)  // Increases total but not successful
            "SUPER_TACKLE"   -> match.copy(superTackles = match.superTackles + 1)
            else -> match
        }
        
        android.util.Log.d("MatchViewModel", "Updated match state AFTER update: totalTackles=${updated.totalTackles}, successfulTackles=${updated.successfulTackles}, superTackles=${updated.superTackles}, touchPoints=${updated.touchPoints}, bonusPoints=${updated.bonusPoints}")
        
        repository.updateMatch(updated)
        android.util.Log.d("MatchViewModel", "Match updated in DB")
        
        _currentMatch.postValue(updated)
        android.util.Log.d("MatchViewModel", "LiveData posted")

        val events = repository.getEventsForMatch(matchId)
        _eventLog.postValue(events)
        
        android.util.Log.d("MatchViewModel", "logEventSync END: Total events=${events.size}")
    }
    
    fun logEvent(matchId: Int, eventType: String, zoneX: Float = 0f, zoneY: Float = 0f, raidId: Long = 0L) {
        viewModelScope.launch {
            logEventSync(matchId, eventType, zoneX, zoneY, raidId)
        }
    }

    fun undoLastEvent(matchId: Int) {
        viewModelScope.launch {
            val lastEvent = repository.getLastEvent(matchId) ?: return@launch
            val lastRaidId = lastEvent.raidId
            
            // Get all events from the last raid
            val eventsToUndo = if (lastRaidId > 0) {
                repository.getEventsByRaidId(matchId, lastRaidId)
            } else {
                listOf(lastEvent)  // Old events without raidId
            }
            
            android.util.Log.d("MatchViewModel", "Undoing ${eventsToUndo.size} events from raid $lastRaidId")
            
            // Delete all events from this raid
            if (lastRaidId > 0) {
                repository.deleteEventsByRaidId(matchId, lastRaidId)
            } else {
                repository.deleteEvent(lastEvent)
            }

            // Revert match stats for all events
            var match = repository.getMatchById(matchId) ?: return@launch
            
            eventsToUndo.forEach { event ->
                match = when (event.eventType) {
                    "RAID_SUCCESS"   -> match.copy(
                        totalRaids = maxOf(0, match.totalRaids - 1), 
                        successfulRaids = maxOf(0, match.successfulRaids - 1)
                    )
                    "RAID_FAIL"      -> match.copy(
                        totalRaids = maxOf(0, match.totalRaids - 1)
                    )
                    "EMPTY_RAID"     -> match.copy(
                        totalRaids = maxOf(0, match.totalRaids - 1), 
                        successfulRaids = maxOf(0, match.successfulRaids - 1)
                    )
                    "TOUCH_POINT"    -> match.copy(
                        touchPoints = maxOf(0, match.touchPoints - 1)
                    )
                    "BONUS_POINT"    -> match.copy(
                        bonusPoints = maxOf(0, match.bonusPoints - 1)
                    )
                    "TACKLE_SUCCESS" -> match.copy(
                        totalTackles = maxOf(0, match.totalTackles - 1), 
                        successfulTackles = maxOf(0, match.successfulTackles - 1)
                    )
                    "TACKLE_FAIL"    -> match.copy(
                        totalTackles = maxOf(0, match.totalTackles - 1)
                    )
                    "SUPER_TACKLE"   -> match.copy(
                        superTackles = maxOf(0, match.superTackles - 1)
                    )
                    else -> match
                }
            }
            
            repository.updateMatch(match)
            _currentMatch.postValue(match)

            val events = repository.getEventsForMatch(matchId)
            _eventLog.postValue(events)
        }
    }

    fun saveVideoLink(matchId: Int, link: String) {
        viewModelScope.launch {
            val match = repository.getMatchById(matchId) ?: return@launch
            repository.updateMatch(match.copy(videoLink = link))
            _currentMatch.postValue(repository.getMatchById(matchId))
        }
    }

    fun deleteMatch(match: Match) {
        viewModelScope.launch { repository.deleteMatch(match) }
    }

    // --- Stats Helpers ---
    fun getRaidSuccessPercent(match: Match) = repository.calculateRaidSuccess(match)
    fun getTackleSuccessPercent(match: Match) = repository.calculateTackleSuccess(match)
    fun getTotalPoints(match: Match) = repository.calculateTotalPoints(match)
}
