package com.kabaddi.arena

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.kabaddi.arena.databinding.FragmentMatchSetupBinding
import com.kabaddi.arena.viewmodel.MatchViewModel
import java.util.*

class MatchSetupFragment : Fragment() {

    private var _binding: FragmentMatchSetupBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: MatchViewModel by viewModels()
    private var selectedDate: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMatchSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Set default date to today
        val calendar = Calendar.getInstance()
        selectedDate = "${calendar.get(Calendar.YEAR)}-${calendar.get(Calendar.MONTH) + 1}-${calendar.get(Calendar.DAY_OF_MONTH)}"
        binding.btnPickDate.text = selectedDate

        binding.btnPickDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                selectedDate = "$year-${month + 1}-$day"
                binding.btnPickDate.text = selectedDate
                Log.d("MatchSetupFragment", "Date selected: $selectedDate")
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnStartMatch.setOnClickListener {
            Log.d("MatchSetupFragment", "Start Match button clicked")
            
            val playerName = binding.etPlayerName.text.toString().trim()
            val opponent = binding.etOpponentTeam.text.toString().trim()

            Log.d("MatchSetupFragment", "Player: $playerName, Opponent: $opponent, Date: $selectedDate")

            when {
                playerName.isBlank() -> {
                    Toast.makeText(requireContext(), "Please enter player name", Toast.LENGTH_SHORT).show()
                    binding.etPlayerName.requestFocus()
                }
                opponent.isBlank() -> {
                    Toast.makeText(requireContext(), "Please enter opponent team", Toast.LENGTH_SHORT).show()
                    binding.etOpponentTeam.requestFocus()
                }
                selectedDate.isBlank() -> {
                    Toast.makeText(requireContext(), "Please select a date", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    Log.d("MatchSetupFragment", "Creating match...")
                    Toast.makeText(requireContext(), "Creating match...", Toast.LENGTH_SHORT).show()
                    
                    viewModel.createMatch(playerName, opponent, selectedDate) { matchId ->
                        Log.d("MatchSetupFragment", "Match created with ID: $matchId")
                        val action = MatchSetupFragmentDirections.actionMatchSetupFragmentToLiveLoggerFragment(matchId)
                        findNavController().navigate(action)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
