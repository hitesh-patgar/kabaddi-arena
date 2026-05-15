package com.kabaddi.arena

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.kabaddi.arena.databinding.FragmentPerformanceCardBinding
import com.kabaddi.arena.viewmodel.MatchViewModel

class PerformanceCardFragment : Fragment() {

    private var _binding: FragmentPerformanceCardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatchViewModel by viewModels()
    private val args: PerformanceCardFragmentArgs by navArgs()
    
    private var savedVideoUri: Uri? = null
    
    // Video picker launcher
    private val videoPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                // Take persistable permission to access video even after app restart
                try {
                    requireContext().contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                    savedVideoUri = uri
                    viewModel.saveVideoLink(args.matchId, uri.toString())
                    Toast.makeText(requireContext(), "Video clip saved!", Toast.LENGTH_SHORT).show()
                    updateVideoButton()
                } catch (e: Exception) {
                    // If persistable permission fails, still save the URI
                    savedVideoUri = uri
                    viewModel.saveVideoLink(args.matchId, uri.toString())
                    Toast.makeText(requireContext(), "Video clip saved!", Toast.LENGTH_SHORT).show()
                    updateVideoButton()
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerformanceCardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadMatch(args.matchId)

        viewModel.currentMatch.observe(viewLifecycleOwner) { match ->
            match?.let {
                binding.tvMatchInfo.text = "${it.playerName} vs ${it.opponentTeam}"
                binding.tvMatchDate.text = it.matchDate
                binding.tvStatTotalPoints.text = viewModel.getTotalPoints(it).toString()
                binding.tvStatRaidPercent.text = "${viewModel.getRaidSuccessPercent(it).toInt()}%"
                binding.tvStatTacklePercent.text = "${viewModel.getTackleSuccessPercent(it).toInt()}%"
                binding.tvStatTouchPoints.text = it.touchPoints.toString()
                binding.tvStatBonusPoints.text = it.bonusPoints.toString()
                binding.tvStatSuperTackles.text = it.superTackles.toString()
                
                // Load saved video link
                if (it.videoLink.isNotEmpty()) {
                    savedVideoUri = Uri.parse(it.videoLink)
                    updateVideoButton()
                }
            }
        }

        binding.btnSaveVideo.setOnClickListener {
            showVideoOptionsDialog()
        }

        binding.btnShare.setOnClickListener {
            shareCard()
        }

        binding.btnViewHeatmap.setOnClickListener {
            val action = PerformanceCardFragmentDirections.actionPerformanceCardFragmentToHeatmapFragment(args.matchId)
            findNavController().navigate(action)
        }

        binding.btnAiCoach.setOnClickListener {
            val action = PerformanceCardFragmentDirections.actionPerformanceCardFragmentToAICoachFragment(args.matchId)
            findNavController().navigate(action)
        }

        binding.btnDeleteMatch.setOnClickListener {
            showDeleteConfirmation()
        }
    }
    
    private fun showVideoOptionsDialog() {
        val options = if (savedVideoUri != null) {
            arrayOf("Select Video from Gallery", "Add YouTube/Link", "Play Saved Video", "Remove Video")
        } else {
            arrayOf("Select Video from Gallery", "Add YouTube/Link")
        }
        
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Best Match Clip")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> selectVideoFromGallery()
                    1 -> showVideoLinkDialog()
                    2 -> if (savedVideoUri != null) playVideo()
                    3 -> if (savedVideoUri != null) removeVideo()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun selectVideoFromGallery() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "video/*"
            addCategory(Intent.CATEGORY_OPENABLE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        videoPickerLauncher.launch(intent)
    }
    
    private fun showVideoLinkDialog() {
        val input = android.widget.EditText(requireContext())
        input.hint = "Paste YouTube or video link"
        
        // Pre-fill with existing link if it's a URL
        viewModel.currentMatch.value?.videoLink?.let { link ->
            if (link.startsWith("http")) {
                input.setText(link)
            }
        }
        
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Add Video Link")
            .setMessage("Paste the link to your best match clip (YouTube, Instagram, etc.)")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val link = input.text.toString().trim()
                if (link.isNotEmpty()) {
                    viewModel.saveVideoLink(args.matchId, link)
                    savedVideoUri = Uri.parse(link)
                    Toast.makeText(requireContext(), "Video link saved!", Toast.LENGTH_SHORT).show()
                    updateVideoButton()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun playVideo() {
        savedVideoUri?.let { uri ->
            try {
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "video/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Cannot play video. Link may be invalid.", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun removeVideo() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Remove Video")
            .setMessage("Remove the saved video clip?")
            .setPositiveButton("Remove") { _, _ ->
                savedVideoUri = null
                viewModel.saveVideoLink(args.matchId, "")
                Toast.makeText(requireContext(), "Video removed", Toast.LENGTH_SHORT).show()
                updateVideoButton()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun updateVideoButton() {
        if (savedVideoUri != null) {
            binding.btnSaveVideo.text = "📹 VIEW CLIP"
            binding.btnSaveVideo.setBackgroundColor(resources.getColor(R.color.success_green, null))
        } else {
            binding.btnSaveVideo.text = "SAVE LINK"
            binding.btnSaveVideo.setBackgroundColor(resources.getColor(R.color.industrial_dark_gray, null))
        }
    }

    private fun showDeleteConfirmation() {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Match")
            .setMessage("Are you sure you want to delete this match? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.currentMatch.value?.let { match ->
                    viewModel.deleteMatch(match)
                    // Navigate back to match history
                    findNavController().popBackStack(R.id.matchHistoryFragment, false)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun shareCard() {
        val bitmap = Bitmap.createBitmap(
            binding.performanceCardContainer.width,
            binding.performanceCardContainer.height,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(bitmap)
        binding.performanceCardContainer.draw(canvas)

        val path = MediaStore.Images.Media.insertImage(
            requireContext().contentResolver,
            bitmap,
            "MatchSummary_${args.matchId}",
            null
        )
        val uri = Uri.parse(path)

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
        }
        startActivity(Intent.createChooser(intent, "Share Performance Card"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
