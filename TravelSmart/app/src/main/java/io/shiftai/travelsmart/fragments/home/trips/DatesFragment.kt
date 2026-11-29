package io.shiftai.travelsmart.fragments.home.trips

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.data.CustomPlan
import io.shiftai.travelsmart.databinding.FragmentDatesBinding
import io.shiftai.travelsmart.planner.PlaceCatalog
import io.shiftai.travelsmart.util.showBottomNavigationView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Step 1 of planning a trip: where and when. */
class DatesFragment : Fragment() {
    private lateinit var binding: FragmentDatesBinding
    private val calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDatesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.startDate.setOnClickListener { showDatePicker(binding.startDate) }
        binding.endDate.setOnClickListener { showDatePicker(binding.endDate) }
        binding.dropdown.setOnClickListener { showCityPicker() }

        binding.next.setOnClickListener {
            val city = PlaceCatalog.matchCity(binding.searchEditText.text.toString())
            val days = numberOfDays()
            when {
                city == null -> {
                    toast("Choose one of: ${PlaceCatalog.cities.joinToString()}")
                    showCityPicker()
                }
                days == null -> toast("Choose a start and an end date")
                days < 1 -> toast("The end date can't be before the start date")
                days > MAX_DAYS -> toast("Trips can be at most $MAX_DAYS days")
                else -> {
                    val plan = CustomPlan(
                        destination = city,
                        planTitle = "$city trip",
                        planDesc = "Your personalised $days-day trip to $city",
                        startDate = binding.startDate.text.toString(),
                        endDate = binding.endDate.text.toString(),
                        numOfDays = days.toString(),
                    )
                    val bundle = Bundle().apply { putParcelable("plan", plan) }
                    findNavController().navigate(R.id.action_datesFragment_to_categoryFragment, bundle)
                }
            }
        }

        binding.back.setOnClickListener {
            findNavController().navigate(R.id.action_datesFragment_to_homeFragment)
        }
    }

    private fun showCityPicker() {
        val cities = PlaceCatalog.cities.toTypedArray()
        AlertDialog.Builder(requireContext())
            .setTitle("Where to?")
            .setItems(cities) { _, which -> binding.searchEditText.setText(cities[which]) }
            .show()
    }

    private fun showDatePicker(editText: EditText) {
        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth -> editText.setText("${month + 1}/$dayOfMonth/$year") },
            calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis() - 1000 // no past dates
        datePickerDialog.show()
    }

    /** Days of the trip, counting both the start and the end day, or null if a date is missing. */
    private fun numberOfDays(): Int? {
        val sdf = SimpleDateFormat("M/d/yyyy", Locale.US)
        return try {
            val start = sdf.parse(binding.startDate.text.toString()) ?: return null
            val end = sdf.parse(binding.endDate.text.toString()) ?: return null
            (TimeUnit.MILLISECONDS.toDays(end.time - start.time) + 1).toInt()
        } catch (e: Exception) {
            null
        }
    }

    private fun toast(message: String) = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    override fun onResume() {
        super.onResume()
        showBottomNavigationView()
    }

    companion object {
        const val MAX_DAYS = 14
    }
}
