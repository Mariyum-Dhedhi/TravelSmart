package io.shiftai.travelsmart.util

import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import io.shiftai.travelsmart.data.Plan

/**
 * Sends a booking request for an agent plan: a document in the bookingRequests collection
 * that the travel agent reads. Calls [onSent] once it is stored.
 */
fun Fragment.sendBookingRequest(plan: Plan, onSent: () -> Unit) {
    val user = FirebaseAuth.getInstance().currentUser
    if (user == null) {
        Toast.makeText(requireContext(), "Sign in to book a plan", Toast.LENGTH_SHORT).show()
        return
    }
    val request = hashMapOf(
        "uid" to user.uid,
        "email" to (user.email ?: ""),
        "planId" to plan.id,
        "planTitle" to plan.planTitle,
        "destination" to plan.destination,
        "createdAt" to System.currentTimeMillis(),
        "status" to "requested",
    )
    FirebaseFirestore.getInstance().collection("bookingRequests").add(request)
        .addOnSuccessListener {
            if (!isAdded) return@addOnSuccessListener
            Toast.makeText(requireContext(), "Booking request sent to the agent", Toast.LENGTH_SHORT).show()
            onSent()
        }
        .addOnFailureListener { e ->
            if (!isAdded) return@addOnFailureListener
            Toast.makeText(requireContext(), "Could not send the booking request: ${e.message}", Toast.LENGTH_SHORT).show()
        }
}
