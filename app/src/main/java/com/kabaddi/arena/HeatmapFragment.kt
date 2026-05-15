package com.kabaddi.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.kabaddi.arena.data.database.AppDatabase
import com.kabaddi.arena.data.entity.MatchEvent
import com.kabaddi.arena.databinding.FragmentHeatmapBinding
import com.kabaddi.arena.viewmodel.MatchViewModel
import kotlinx.coroutines.launch

class HeatmapFragment : Fragment() {

    private var _binding: FragmentHeatmapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatchViewModel by viewModels()
    private val args: HeatmapFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHeatmapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        android.util.Log.d("HeatmapFragment", "Loading match ${args.matchId}")
        viewModel.loadMatch(args.matchId)
        
        viewModel.eventLog.observe(viewLifecycleOwner) { events ->
            android.util.Log.d("HeatmapFragment", "Received ${events.size} events")
            
            // Check if events have zero coordinates and fix them
            val hasZeroCoords = events.any { it.zoneX == 0f && it.zoneY == 0f }
            if (hasZeroCoords) {
                android.util.Log.d("HeatmapFragment", "Found events with zero coordinates, fixing...")
                fixOldEvents(events)
            } else {
                events.forEach { event ->
                    android.util.Log.d("HeatmapFragment", "Event: ${event.eventType} at (${event.zoneX}, ${event.zoneY})")
                }
                binding.courtView.setEvents(events)
            }
        }
    }
    
    private fun fixOldEvents(events: List<MatchEvent>) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val eventDao = db.matchEventDao()
            
            events.forEach { event ->
                if (event.zoneX == 0f && event.zoneY == 0f) {
                    // Generate random coordinates
                    val newX = (0.2f + Math.random() * 0.6f).toFloat()
                    val newY = (0.2f + Math.random() * 0.6f).toFloat()
                    val updatedEvent = event.copy(zoneX = newX, zoneY = newY)
                    eventDao.updateEvent(updatedEvent)
                    android.util.Log.d("HeatmapFragment", "Updated ${event.eventType} to ($newX, $newY)")
                }
            }
            
            // Reload the match to get updated events
            viewModel.loadMatch(args.matchId)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
