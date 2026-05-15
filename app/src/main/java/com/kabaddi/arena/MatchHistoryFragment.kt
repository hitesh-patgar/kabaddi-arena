package com.kabaddi.arena

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.kabaddi.arena.databinding.FragmentMatchHistoryBinding
import com.kabaddi.arena.viewmodel.MatchViewModel
import com.kabaddi.arena.data.entity.Match

class MatchHistoryFragment : Fragment() {

    private var _binding: FragmentMatchHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatchViewModel by viewModels()
    private lateinit var adapter: MatchAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("MatchHistoryFragment", "onCreateView")
        _binding = FragmentMatchHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("MatchHistoryFragment", "onViewCreated")

        // Show empty state immediately for testing
        binding.tvEmptyState.visibility = View.VISIBLE
        Log.d("MatchHistoryFragment", "Empty state set to VISIBLE")

        adapter = MatchAdapter(
            onItemClick = { match ->
                val action = MatchHistoryFragmentDirections.actionMatchHistoryFragmentToPerformanceCardFragment(match.id)
                findNavController().navigate(action)
            },
            onLongClick = { match ->
                showDeleteConfirmation(match)
            }
        )

        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter

        viewModel.allMatches.observe(viewLifecycleOwner) { matches ->
            Log.d("MatchHistoryFragment", "Matches updated: ${matches.size}")
            adapter.submitList(matches)
            // Show empty state if no matches
            binding.tvEmptyState.visibility = if (matches.isEmpty()) View.VISIBLE else View.GONE
            Log.d("MatchHistoryFragment", "Empty state visibility: ${if (matches.isEmpty()) "VISIBLE" else "GONE"}")
        }
    }

    private fun showDeleteConfirmation(match: Match) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Match")
            .setMessage("Are you sure you want to delete this match history?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteMatch(match)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
