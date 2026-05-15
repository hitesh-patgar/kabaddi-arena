package com.kabaddi.arena

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.kabaddi.arena.databinding.FragmentAiCoachBinding
import com.kabaddi.arena.viewmodel.MatchViewModel

class AICoachFragment : Fragment() {

    private var _binding: FragmentAiCoachBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MatchViewModel by viewModels()
    private val args: AICoachFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAiCoachBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.loadMatch(args.matchId)

        viewModel.currentMatch.observe(viewLifecycleOwner) { match ->
            match?.let {
                val analysis = analyzePerformance(it)
                displayAnalysis(analysis)
                setupQuickQuestions(analysis)
            }
        }
    }

    private fun setupQuickQuestions(analysis: PerformanceAnalysis) {
        binding.btnAskWeakAreas.setOnClickListener {
            showWeakAreas(analysis)
        }

        binding.btnAskImprove.setOnClickListener {
            showImprovementTips(analysis)
        }

        binding.btnAskStrengths.setOnClickListener {
            showStrengths(analysis)
        }
    }

    private fun showWeakAreas(analysis: PerformanceAnalysis) {
        val sb = StringBuilder()
        sb.append("🎯 YOUR WEAK AREAS\n\n")
        
        if (analysis.weaknesses.isEmpty()) {
            sb.append("Great job! No major weaknesses detected. Keep up the good work! 💪")
        } else {
            analysis.weaknesses.forEach { sb.append("$it\n") }
        }
        
        binding.tvAnalysis.text = sb.toString()
    }

    private fun showImprovementTips(analysis: PerformanceAnalysis) {
        val sb = StringBuilder()
        sb.append("💡 IMPROVEMENT TIPS\n\n")
        
        if (analysis.suggestions.isEmpty()) {
            sb.append("You're performing well! Continue practicing to maintain your level.")
        } else {
            analysis.suggestions.forEachIndexed { index, suggestion ->
                sb.append("${index + 1}. $suggestion\n\n")
            }
        }
        
        binding.tvAnalysis.text = sb.toString()
    }

    private fun showStrengths(analysis: PerformanceAnalysis) {
        val sb = StringBuilder()
        sb.append("💪 YOUR STRENGTHS\n\n")
        
        if (analysis.strengths.isEmpty()) {
            sb.append("Keep playing to discover your strengths! Every match helps you improve.")
        } else {
            analysis.strengths.forEach { sb.append("$it\n") }
        }
        
        binding.tvAnalysis.text = sb.toString()
    }

    private fun analyzePerformance(match: com.kabaddi.arena.data.entity.Match): PerformanceAnalysis {
        // Determine player role
        val role = when {
            match.totalRaids > 0 && match.totalTackles == 0 -> PlayerRole.RAIDER
            match.totalTackles > 0 && match.totalRaids == 0 -> PlayerRole.DEFENDER
            match.totalRaids > 0 && match.totalTackles > 0 -> PlayerRole.ALL_ROUNDER
            else -> PlayerRole.UNKNOWN
        }

        val raidSuccessRate = viewModel.getRaidSuccessPercent(match)
        val tackleSuccessRate = viewModel.getTackleSuccessPercent(match)
        val totalPoints = viewModel.getTotalPoints(match)
        val avgPointsPerRaid = if (match.totalRaids > 0) totalPoints.toFloat() / match.totalRaids else 0f

        val strengths = mutableListOf<String>()
        val weaknesses = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        when (role) {
            PlayerRole.RAIDER -> {
                // Analyze raiding performance
                if (raidSuccessRate >= 60) {
                    strengths.add("✅ Excellent raid success rate (${raidSuccessRate.toInt()}%)")
                } else if (raidSuccessRate >= 40) {
                    strengths.add("⚠️ Decent raid success rate (${raidSuccessRate.toInt()}%)")
                    suggestions.add("Try to improve raid success to 60%+ by varying your approach")
                } else {
                    weaknesses.add("❌ Low raid success rate (${raidSuccessRate.toInt()}%)")
                    suggestions.add("Focus on safer raids - aim for bonus points when defenders are spread out")
                }

                if (match.bonusPoints >= match.totalRaids * 0.3) {
                    strengths.add("✅ Good bonus point collection")
                } else if (match.bonusPoints > 0) {
                    suggestions.add("Try to cross the bonus line more often - it's a safe point")
                } else {
                    weaknesses.add("❌ No bonus points scored")
                    suggestions.add("Practice crossing the bonus line before attempting touches")
                }

                if (avgPointsPerRaid >= 1.5f) {
                    strengths.add("✅ High scoring efficiency (${String.format("%.1f", avgPointsPerRaid)} pts/raid)")
                } else if (avgPointsPerRaid >= 0.8f) {
                    suggestions.add("Aim for multi-point raids by touching 2-3 defenders")
                } else {
                    weaknesses.add("❌ Low scoring efficiency (${String.format("%.1f", avgPointsPerRaid)} pts/raid)")
                    suggestions.add("Focus on getting at least 1 point per successful raid")
                }

                if (match.touchPoints < match.successfulRaids) {
                    weaknesses.add("⚠️ Many empty raids - try to score more touch points")
                }
            }

            PlayerRole.DEFENDER -> {
                // Analyze defending performance
                if (tackleSuccessRate >= 50) {
                    strengths.add("✅ Strong tackle success rate (${tackleSuccessRate.toInt()}%)")
                } else if (tackleSuccessRate >= 30) {
                    strengths.add("⚠️ Moderate tackle success (${tackleSuccessRate.toInt()}%)")
                    suggestions.add("Work on timing and coordination with other defenders")
                } else {
                    weaknesses.add("❌ Low tackle success rate (${tackleSuccessRate.toInt()}%)")
                    suggestions.add("Practice ankle holds and thigh holds for better tackle success")
                }

                if (match.superTackles >= match.successfulTackles * 0.3) {
                    strengths.add("✅ Excellent super tackle conversion")
                } else if (match.superTackles > 0) {
                    suggestions.add("Try to get more super tackles when 3 or fewer defenders are on mat")
                } else {
                    weaknesses.add("❌ No super tackles")
                    suggestions.add("Focus on solo tackles when you're one of the last defenders")
                }

                val tacklesPerMatch = match.totalTackles
                if (tacklesPerMatch >= 8) {
                    strengths.add("✅ High defensive involvement")
                } else if (tacklesPerMatch >= 4) {
                    suggestions.add("Be more aggressive in attempting tackles")
                } else {
                    weaknesses.add("❌ Low tackle attempts")
                    suggestions.add("Increase your defensive participation - attempt more tackles")
                }
            }

            PlayerRole.ALL_ROUNDER -> {
                // Analyze both aspects
                if (raidSuccessRate >= 50) {
                    strengths.add("✅ Good raiding skills (${raidSuccessRate.toInt()}%)")
                } else {
                    weaknesses.add("⚠️ Raiding needs improvement (${raidSuccessRate.toInt()}%)")
                    suggestions.add("As an all-rounder, aim for 50%+ raid success")
                }

                if (tackleSuccessRate >= 40) {
                    strengths.add("✅ Solid defending skills (${tackleSuccessRate.toInt()}%)")
                } else {
                    weaknesses.add("⚠️ Defending needs work (${tackleSuccessRate.toInt()}%)")
                    suggestions.add("Practice defensive techniques to balance your all-round game")
                }

                if (match.totalRaids > match.totalTackles * 2 || match.totalTackles > match.totalRaids * 2) {
                    suggestions.add("Try to balance your raiding and defending contributions")
                } else {
                    strengths.add("✅ Well-balanced all-rounder")
                }
            }

            PlayerRole.UNKNOWN -> {
                suggestions.add("Start playing to get personalized analysis!")
            }
        }

        return PerformanceAnalysis(
            role = role,
            strengths = strengths,
            weaknesses = weaknesses,
            suggestions = suggestions,
            overallRating = calculateOverallRating(match, role)
        )
    }

    private fun calculateOverallRating(match: com.kabaddi.arena.data.entity.Match, role: PlayerRole): String {
        val raidSuccess = viewModel.getRaidSuccessPercent(match)
        val tackleSuccess = viewModel.getTackleSuccessPercent(match)

        return when (role) {
            PlayerRole.RAIDER -> when {
                raidSuccess >= 60 -> "⭐⭐⭐⭐⭐ Elite Raider"
                raidSuccess >= 50 -> "⭐⭐⭐⭐ Strong Raider"
                raidSuccess >= 40 -> "⭐⭐⭐ Average Raider"
                raidSuccess >= 30 -> "⭐⭐ Developing Raider"
                else -> "⭐ Beginner Raider"
            }
            PlayerRole.DEFENDER -> when {
                tackleSuccess >= 50 -> "⭐⭐⭐⭐⭐ Elite Defender"
                tackleSuccess >= 40 -> "⭐⭐⭐⭐ Strong Defender"
                tackleSuccess >= 30 -> "⭐⭐⭐ Average Defender"
                tackleSuccess >= 20 -> "⭐⭐ Developing Defender"
                else -> "⭐ Beginner Defender"
            }
            PlayerRole.ALL_ROUNDER -> {
                val avgSuccess = (raidSuccess + tackleSuccess) / 2
                when {
                    avgSuccess >= 50 -> "⭐⭐⭐⭐⭐ Elite All-Rounder"
                    avgSuccess >= 40 -> "⭐⭐⭐⭐ Strong All-Rounder"
                    avgSuccess >= 30 -> "⭐⭐⭐ Balanced All-Rounder"
                    else -> "⭐⭐ Developing All-Rounder"
                }
            }
            PlayerRole.UNKNOWN -> "No data yet"
        }
    }

    private fun displayAnalysis(analysis: PerformanceAnalysis) {
        val sb = StringBuilder()

        // Role
        sb.append("🎯 PLAYER ROLE: ${analysis.role.displayName}\n\n")

        // Overall Rating
        sb.append("📊 OVERALL RATING\n")
        sb.append("${analysis.overallRating}\n\n")

        // Strengths
        if (analysis.strengths.isNotEmpty()) {
            sb.append("💪 STRENGTHS\n")
            analysis.strengths.forEach { sb.append("$it\n") }
            sb.append("\n")
        }

        // Weaknesses
        if (analysis.weaknesses.isNotEmpty()) {
            sb.append("⚠️ AREAS TO IMPROVE\n")
            analysis.weaknesses.forEach { sb.append("$it\n") }
            sb.append("\n")
        }

        // Suggestions
        if (analysis.suggestions.isNotEmpty()) {
            sb.append("💡 AI COACH SUGGESTIONS\n")
            analysis.suggestions.forEachIndexed { index, suggestion ->
                sb.append("${index + 1}. $suggestion\n")
            }
        }

        binding.tvAnalysis.text = sb.toString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    enum class PlayerRole(val displayName: String) {
        RAIDER("Raider"),
        DEFENDER("Defender"),
        ALL_ROUNDER("All-Rounder"),
        UNKNOWN("Unknown")
    }

    data class PerformanceAnalysis(
        val role: PlayerRole,
        val strengths: List<String>,
        val weaknesses: List<String>,
        val suggestions: List<String>,
        val overallRating: String
    )
}
