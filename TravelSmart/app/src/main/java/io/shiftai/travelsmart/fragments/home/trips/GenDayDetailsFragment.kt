package io.shiftai.travelsmart.fragments.home.trips

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.data.CustomPlan
import io.shiftai.travelsmart.databinding.FragmentGenDayDetailsBinding
import io.shiftai.travelsmart.databinding.ItemTripDayBinding
import io.shiftai.travelsmart.databinding.ItemTripStopBinding
import io.shiftai.travelsmart.planner.haversineKm
import io.shiftai.travelsmart.util.cityImage
import io.shiftai.travelsmart.util.showBottomNavigationView
import java.util.Locale

/** The generated itinerary: each day's stops in route order. Also opens saved trips from My Trips. */
class GenDayDetailsFragment : Fragment(R.layout.fragment_gen_day_details) {
    private lateinit var binding: FragmentGenDayDetailsBinding
    private val args by navArgs<GenDayDetailsFragmentArgs>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        showBottomNavigationView()
        binding = FragmentGenDayDetailsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val plan = args.plan
        val stopCount = plan.days.sumOf { it.stops.size }

        binding.apply {
            imgPlan.setBackgroundResource(cityImage(plan.destination))
            planTitle.text = plan.planTitle
            daysNum.text = "${plan.numOfDays} Days"
            planDesc.text = plan.planDesc
            startDate.text = plan.startDate
            endDate.text = plan.endDate
            routeSummary.text = String.format(
                Locale.US, "%d stops · %.1f km in total · route optimised with a genetic algorithm",
                stopCount, plan.totalKm
            )
        }
        showDays(plan)

        if (plan.id.isNotEmpty()) {
            // Opened from My Trips: it's already saved
            binding.saveTrip.visibility = View.GONE
        } else {
            binding.saveTrip.setOnClickListener { saveTrip(plan) }
        }
    }

    private fun showDays(plan: CustomPlan) {
        val container = binding.daysContainer
        container.removeAllViews()
        for (day in plan.days) {
            val dayBinding = ItemTripDayBinding.inflate(layoutInflater, container, false)
            dayBinding.dayTitle.text = "Day ${day.num}"
            dayBinding.dayKm.text = String.format(Locale.US, "%.1f km", day.km)

            if (day.stops.isEmpty()) {
                val free = ItemTripStopBinding.inflate(layoutInflater, dayBinding.stopsContainer, false)
                free.stopNumber.text = "–"
                free.stopName.text = "Free day"
                free.stopDesc.text = "Rest, or revisit a favourite place"
                free.stopMeta.visibility = View.GONE
                dayBinding.stopsContainer.addView(free.root)
            }

            day.stops.forEachIndexed { i, place ->
                val stop = ItemTripStopBinding.inflate(layoutInflater, dayBinding.stopsContainer, false)
                stop.stopNumber.text = "${i + 1}"
                stop.stopName.text = place.name
                stop.stopDesc.text = place.desc
                val categories = place.categories.joinToString()
                stop.stopMeta.text = if (i == 0) {
                    categories
                } else {
                    val prev = day.stops[i - 1]
                    val km = haversineKm(prev.lat, prev.lon, place.lat, place.lon)
                    String.format(Locale.US, "%s · %.1f km from the previous stop", categories, km)
                }
                dayBinding.stopsContainer.addView(stop.root)
            }
            container.addView(dayBinding.root)
        }
    }

    private fun saveTrip(plan: CustomPlan) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            Toast.makeText(requireContext(), "Sign in to save trips", Toast.LENGTH_SHORT).show()
            return
        }
        binding.saveTrip.isEnabled = false
        binding.saveTrip.text = "Saving…"
        FirebaseFirestore.getInstance()
            .collection("user").document(uid).collection("trips")
            .add(plan.copy(createdAt = System.currentTimeMillis()))
            .addOnSuccessListener {
                if (!isAdded) return@addOnSuccessListener
                Toast.makeText(requireContext(), "Trip saved", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_genDayDetailsFragment_to_myTripsFragment)
            }
            .addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                binding.saveTrip.isEnabled = true
                binding.saveTrip.text = "Save trip"
                Toast.makeText(requireContext(), "Could not save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
