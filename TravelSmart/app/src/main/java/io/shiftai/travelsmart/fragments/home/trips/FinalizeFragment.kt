package io.shiftai.travelsmart.fragments.home.trips

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.databinding.FragmentFinalizeBinding
import io.shiftai.travelsmart.planner.TripPlanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Step 3 of planning a trip: summary, then generate the itinerary. */
class FinalizeFragment : Fragment(R.layout.fragment_finalize) {
    private lateinit var binding: FragmentFinalizeBinding
    private val args by navArgs<FinalizeFragmentArgs>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentFinalizeBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val plan = args.plan

        binding.apply {
            destination.text = plan.destination
            startDate.text = plan.startDate
            endDate.text = plan.endDate
            daysNum.text = plan.numOfDays
            activities.text = plan.categories.joinToString().ifEmpty { "A bit of everything" }
        }

        binding.back.setOnClickListener {
            val bundle = Bundle().apply { putParcelable("plan", plan) }
            findNavController().navigate(R.id.action_finalizeFragment_to_categoryFragment, bundle)
        }

        binding.submit.setOnClickListener {
            binding.submit.isEnabled = false
            binding.submit.text = "Generating…"
            viewLifecycleOwner.lifecycleScope.launch {
                // The genetic algorithm runs off the main thread
                val days = withContext(Dispatchers.Default) {
                    TripPlanner().plan(plan.destination, plan.categories, plan.numOfDays.toIntOrNull() ?: 1)
                }
                binding.submit.isEnabled = true
                binding.submit.text = "Generate trip"
                if (days.isEmpty()) {
                    Toast.makeText(requireContext(), "No places found for ${plan.destination}", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val generated = plan.copy(days = days, totalKm = days.sumOf { it.km })
                val bundle = Bundle().apply { putParcelable("plan", generated) }
                findNavController().navigate(R.id.action_finalizeFragment_to_genDayDetailsFragment, bundle)
            }
        }
    }
}
