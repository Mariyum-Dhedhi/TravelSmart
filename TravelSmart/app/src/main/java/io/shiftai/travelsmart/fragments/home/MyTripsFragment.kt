package io.shiftai.travelsmart.fragments.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.data.CustomPlan
import io.shiftai.travelsmart.databinding.FragmentMyTripsBinding
import io.shiftai.travelsmart.databinding.ItemMyTripBinding
import io.shiftai.travelsmart.util.cityImage

/** Trips the user generated and saved, stored in Firestore under user/{uid}/trips. */
class MyTripsFragment : Fragment(R.layout.fragment_my_trips) {
    private lateinit var binding: FragmentMyTripsBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMyTripsBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.back.setOnClickListener {
            findNavController().navigate(R.id.action_myTripsFragment_to_homeFragment)
        }
        binding.newTrip.setOnClickListener {
            findNavController().navigate(R.id.action_myTripsFragment_to_datesFragment)
        }
        loadTrips()
    }

    private fun loadTrips() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            showEmpty("Sign in to see your saved trips.")
            return
        }
        binding.progress.visibility = View.VISIBLE
        FirebaseFirestore.getInstance()
            .collection("user").document(uid).collection("trips")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { snapshot ->
                if (!isAdded) return@addOnSuccessListener
                binding.progress.visibility = View.GONE
                val trips = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(CustomPlan::class.java)?.copy(id = doc.id)
                }
                if (trips.isEmpty()) showEmpty("No saved trips yet. Tap New Trip to plan one.") else showTrips(trips)
            }
            .addOnFailureListener { e ->
                if (!isAdded) return@addOnFailureListener
                binding.progress.visibility = View.GONE
                showEmpty("Could not load trips: ${e.message}")
            }
    }

    private fun showTrips(trips: List<CustomPlan>) {
        binding.emptyTrips.visibility = View.GONE
        val container = binding.tripsContainer
        container.removeAllViews()
        for (trip in trips) {
            val item = ItemMyTripBinding.inflate(layoutInflater, container, false)
            item.tripImage.setImageResource(cityImage(trip.destination))
            item.tripTitle.text = trip.planTitle
            item.tripDates.text = "${trip.startDate} – ${trip.endDate}"
            item.tripMeta.text = "${trip.numOfDays} days · ${trip.days.sumOf { it.stops.size }} stops"
            item.root.setOnClickListener {
                val bundle = Bundle().apply { putParcelable("plan", trip) }
                findNavController().navigate(R.id.action_myTripsFragment_to_genDayDetailsFragment, bundle)
            }
            container.addView(item.root)
        }
    }

    private fun showEmpty(message: String) {
        binding.tripsContainer.removeAllViews()
        binding.emptyTrips.text = message
        binding.emptyTrips.visibility = View.VISIBLE
    }
}
