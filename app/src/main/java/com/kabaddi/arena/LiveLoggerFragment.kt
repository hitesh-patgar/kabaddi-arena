package com.kabaddi.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.kabaddi.arena.databinding.FragmentLiveLoggerBinding
import com.kabaddi.arena.viewmodel.MatchViewModel
import kotlinx.coroutines.launch

class LiveLoggerFragment : Fragment() {

    private var _binding: FragmentLiveLoggerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatchViewModel by viewModels()
    private val args: LiveLoggerFragmentArgs by navArgs()
    
    private var currentRaidTouchPoints = 0
    private var isRaidSuccessful = false
    private var bonusClicked = false  // Track if bonus was already clicked
    
    // Store coordinates for each event
    private val touchPointPositions = mutableListOf<Pair<Float, Float>>()
    private var bonusPointPosition: Pair<Float, Float>? = null
    
    // Generate random position for heatmap visualization
    private fun randomZone() = (0.2f + Math.random() * 0.6f).toFloat()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLiveLoggerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadMatch(args.matchId)

        setupObservers()
        setupClickListeners()
    }

    private fun setupObservers() {
        viewModel.currentMatch.observe(viewLifecycleOwner) { match ->
            match?.let {
                // Row 1: Points, Raids, Raid %
                val totalPoints = viewModel.getTotalPoints(it)
                val raidPercent = viewModel.getRaidSuccessPercent(it)
                
                binding.tvTotalPoints.text = totalPoints.toString()
                binding.tvTotalRaids.text = it.totalRaids.toString()
                binding.tvRaidPercent.text = "${raidPercent.toInt()}%"
                
                // Row 2: Tackles, Tackle %, Super Tackles
                val tacklePercent = viewModel.getTackleSuccessPercent(it)
                
                binding.tvTotalTackles.text = it.totalTackles.toString()
                binding.tvTacklePercent.text = "${tacklePercent.toInt()}%"
                binding.tvSuperTackles.text = it.superTackles.toString()
                
                android.util.Log.d("LiveLogger", "UI Updated - Points=$totalPoints, Raids=${it.totalRaids}, SuccessfulRaids=${it.successfulRaids}, RaidPercent=$raidPercent%, Tackles=${it.totalTackles}, TackleSuccess=${it.successfulTackles}, TacklePercent=$tacklePercent%, SuperTackles=${it.superTackles}, TouchPoints=${it.touchPoints}, BonusPoints=${it.bonusPoints}")
            }
        }

        viewModel.eventLog.observe(viewLifecycleOwner) { events ->
            android.util.Log.d("LiveLogger", "Event log updated: ${events.size} events")
        }
    }

    private fun setupClickListeners() {
        // Mode Selection
        binding.btnModeRaid.setOnClickListener {
            showRaidOptions()
        }

        binding.btnModeDefence.setOnClickListener {
            showDefenceOptions()
        }

        // Raid Options
        binding.btnRaidTouchPoints.setOnClickListener {
            // Show court dialog to mark where this touch point happened
            showCourtDialog("Touch Point ${currentRaidTouchPoints + 1}") { x, y ->
                touchPointPositions.add(Pair(x, y))
                currentRaidTouchPoints++
                isRaidSuccessful = true
                binding.btnRaidTouchPoints.text = "TOUCH POINTS ($currentRaidTouchPoints)"
            }
        }

        binding.btnRaidBonus.setOnClickListener {
            if (!bonusClicked) {
                // Show court dialog to mark where bonus point happened
                showCourtDialog("Bonus Point") { x, y ->
                    bonusPointPosition = Pair(x, y)
                    isRaidSuccessful = true
                    bonusClicked = true
                    binding.btnRaidBonus.text = "BONUS ✓"
                    binding.btnRaidBonus.isEnabled = false
                    binding.btnRaidBonus.alpha = 0.5f
                }
            }
        }

        binding.btnRaidEmpty.setOnClickListener {
            // Empty raid doesn't need position - log directly with random position
            lifecycleScope.launch {
                val raidId = System.currentTimeMillis()
                viewModel.logEventSync(args.matchId, "EMPTY_RAID", randomZone(), randomZone(), raidId)
                viewModel.loadMatch(args.matchId)
                resetRaidAndShowModeSelection()
            }
        }

        binding.btnRaidGotOut.setOnClickListener {
            // Show court dialog to mark where raider got out
            showCourtDialog("Got Out Position") { x, y ->
                lifecycleScope.launch {
                    val raidId = System.currentTimeMillis()
                    viewModel.logEventSync(args.matchId, "RAID_FAIL", x, y, raidId)
                    viewModel.loadMatch(args.matchId)
                    resetRaidAndShowModeSelection()
                }
            }
        }

        binding.btnRaidDone.setOnClickListener {
            completeRaid()
        }

        // Defence Options
        binding.btnTackleSuccess.setOnClickListener {
            // Show court dialog to mark where tackle happened
            showCourtDialog("Tackle Position") { x, y ->
                lifecycleScope.launch {
                    val raidId = System.currentTimeMillis()
                    android.util.Log.d("LiveLogger", "Logging TACKLE_SUCCESS at ($x, $y)")
                    viewModel.logEventSync(args.matchId, "TACKLE_SUCCESS", x, y, raidId)
                    android.util.Log.d("LiveLogger", "Reloading match data")
                    viewModel.loadMatch(args.matchId)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        showModeSelection()
                    }, 200)
                }
            }
        }

        binding.btnSuperTackle.setOnClickListener {
            // Show court dialog to mark where super tackle happened
            showCourtDialog("Super Tackle Position") { x, y ->
                lifecycleScope.launch {
                    val raidId = System.currentTimeMillis()
                    android.util.Log.d("LiveLogger", "Logging TACKLE_SUCCESS and SUPER_TACKLE at ($x, $y)")
                    viewModel.logEventSync(args.matchId, "TACKLE_SUCCESS", x, y, raidId)
                    viewModel.logEventSync(args.matchId, "SUPER_TACKLE", x, y, raidId)
                    android.util.Log.d("LiveLogger", "Reloading match data")
                    viewModel.loadMatch(args.matchId)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        showModeSelection()
                    }, 200)
                }
            }
        }

        binding.btnTackleFail.setOnClickListener {
            // Defender got out - this is a FAILED tackle attempt
            // Show court dialog to mark where defender got out
            showCourtDialog("Defender Got Out Position") { x, y ->
                lifecycleScope.launch {
                    val raidId = System.currentTimeMillis()
                    android.util.Log.d("LiveLogger", "Logging TACKLE_FAIL at ($x, $y)")
                    viewModel.logEventSync(args.matchId, "TACKLE_FAIL", x, y, raidId)
                    android.util.Log.d("LiveLogger", "Reloading match data")
                    viewModel.loadMatch(args.matchId)
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        showModeSelection()
                    }, 200)
                }
            }
        }

        binding.btnDefenceDone.setOnClickListener {
            showModeSelection()
        }

        // Other buttons
        binding.btnUndo.setOnClickListener {
            viewModel.undoLastEvent(args.matchId)
            // Reload to ensure UI is updated
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                viewModel.loadMatch(args.matchId)
            }, 200)
        }

        binding.btnEndMatch.setOnClickListener {
            val action = LiveLoggerFragmentDirections.actionLiveLoggerFragmentToPerformanceCardFragment(args.matchId)
            findNavController().navigate(action)
        }
    }

    private fun showRaidOptions() {
        binding.layoutModeSelection.visibility = View.GONE
        binding.layoutRaidOptions.visibility = View.VISIBLE
        binding.layoutDefenceOptions.visibility = View.GONE
        currentRaidTouchPoints = 0
        isRaidSuccessful = false
        bonusClicked = false  // Reset bonus flag
        binding.btnRaidTouchPoints.text = "TOUCH POINTS (Tap multiple times)"
        binding.btnRaidBonus.text = "BONUS POINT"
        binding.btnRaidBonus.isEnabled = true  // Re-enable bonus button
        binding.btnRaidBonus.alpha = 1.0f  // Make it fully visible
    }

    private fun showDefenceOptions() {
        binding.layoutModeSelection.visibility = View.GONE
        binding.layoutRaidOptions.visibility = View.GONE
        binding.layoutDefenceOptions.visibility = View.VISIBLE
    }

    private fun showModeSelection() {
        binding.layoutModeSelection.visibility = View.VISIBLE
        binding.layoutRaidOptions.visibility = View.GONE
        binding.layoutDefenceOptions.visibility = View.GONE
    }

    private fun completeRaid() {
        android.util.Log.d("LiveLogger", "completeRaid: touchPoints=$currentRaidTouchPoints, bonus=$bonusClicked")
        
        // Generate unique raid ID for this raid
        val raidId = System.currentTimeMillis()
        
        // Use coroutine to log events sequentially
        lifecycleScope.launch {
            // Log all touch points with their individual positions
            if (currentRaidTouchPoints > 0) {
                android.util.Log.d("LiveLogger", "Logging $currentRaidTouchPoints touch points")
                touchPointPositions.forEachIndexed { index, (x, y) ->
                    android.util.Log.d("LiveLogger", "Logging TOUCH_POINT #${index + 1} at ($x, $y)")
                    viewModel.logEventSync(args.matchId, "TOUCH_POINT", x, y, raidId)
                }
            }
            
            // Log bonus if clicked with its position
            if (bonusClicked && bonusPointPosition != null) {
                val (x, y) = bonusPointPosition!!
                android.util.Log.d("LiveLogger", "Logging BONUS_POINT at ($x, $y)")
                viewModel.logEventSync(args.matchId, "BONUS_POINT", x, y, raidId)
            }
            
            // Log the raid success/fail at the first touch point position (or random if no touches)
            val (raidX, raidY) = if (touchPointPositions.isNotEmpty()) {
                touchPointPositions.first()
            } else if (bonusPointPosition != null) {
                bonusPointPosition!!
            } else {
                Pair(randomZone(), randomZone())
            }
            
            if (isRaidSuccessful || currentRaidTouchPoints > 0 || bonusClicked) {
                android.util.Log.d("LiveLogger", "Logging RAID_SUCCESS at ($raidX, $raidY)")
                viewModel.logEventSync(args.matchId, "RAID_SUCCESS", raidX, raidY, raidId)
            } else {
                android.util.Log.d("LiveLogger", "Logging RAID_FAIL at ($raidX, $raidY)")
                viewModel.logEventSync(args.matchId, "RAID_FAIL", raidX, raidY, raidId)
            }
            
            // Reload match data
            viewModel.loadMatch(args.matchId)
            
            resetRaidAndShowModeSelection()
        }
    }

    private fun completeRaidWithPosition(zoneX: Float, zoneY: Float) {
        android.util.Log.d("LiveLogger", "completeRaid: touchPoints=$currentRaidTouchPoints, bonus=$bonusClicked, position=($zoneX, $zoneY)")
        
        // Use coroutine to log events sequentially
        lifecycleScope.launch {
            // Log all touch points one by one, waiting for each to complete
            if (currentRaidTouchPoints > 0) {
                android.util.Log.d("LiveLogger", "Logging $currentRaidTouchPoints touch points")
                for (i in 1..currentRaidTouchPoints) {
                    viewModel.logEventSync(args.matchId, "TOUCH_POINT", zoneX, zoneY)
                }
            }
            
            // Log bonus if clicked
            if (bonusClicked) {
                android.util.Log.d("LiveLogger", "Logging BONUS_POINT")
                viewModel.logEventSync(args.matchId, "BONUS_POINT", zoneX, zoneY)
            }
            
            // Then log the raid as successful (this will increment total raids)
            if (isRaidSuccessful || currentRaidTouchPoints > 0 || bonusClicked) {
                android.util.Log.d("LiveLogger", "Logging RAID_SUCCESS")
                viewModel.logEventSync(args.matchId, "RAID_SUCCESS", zoneX, zoneY)
            } else {
                android.util.Log.d("LiveLogger", "Logging RAID_FAIL")
                viewModel.logEventSync(args.matchId, "RAID_FAIL", zoneX, zoneY)
            }
            
            // Reload match data
            viewModel.loadMatch(args.matchId)
            
            resetRaidAndShowModeSelection()
        }
    }

    private fun resetRaidAndShowModeSelection() {
        currentRaidTouchPoints = 0
        isRaidSuccessful = false
        bonusClicked = false
        touchPointPositions.clear()  // Clear stored positions
        bonusPointPosition = null    // Clear bonus position
        binding.btnRaidTouchPoints.text = "TOUCH POINTS (Tap multiple times)"
        binding.btnRaidBonus.text = "BONUS POINT"
        binding.btnRaidBonus.isEnabled = true
        binding.btnRaidBonus.alpha = 1.0f
        showModeSelection()
    }

    private fun showCourtDialog(eventTitle: String, onPositionSelected: (Float, Float) -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_court_position, null)
        val courtView = dialogView.findViewById<TouchableCourtView>(R.id.touchable_court)
        
        val dialog = androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Mark $eventTitle Position")
            .setView(dialogView)
            .setPositiveButton("Confirm", null)
            .setNegativeButton("Cancel", null)
            .create()
        
        var selectedX: Float? = null
        var selectedY: Float? = null
        
        courtView.onCourtTapped = { x, y ->
            selectedX = x
            selectedY = y
            android.util.Log.d("LiveLogger", "Court tapped at ($x, $y)")
        }
        
        dialog.setOnShowListener {
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (selectedX != null && selectedY != null) {
                    onPositionSelected(selectedX!!, selectedY!!)
                    dialog.dismiss()
                } else {
                    android.widget.Toast.makeText(requireContext(), "Please tap on the court to mark position", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
        
        dialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
