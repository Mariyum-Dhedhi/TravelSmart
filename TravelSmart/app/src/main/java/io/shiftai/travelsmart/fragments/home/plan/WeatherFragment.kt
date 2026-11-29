package io.shiftai.travelsmart.fragments.home.plan

import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.TextPaint
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import io.shiftai.travelsmart.BuildConfig
import io.shiftai.travelsmart.R
import io.shiftai.travelsmart.data.Plan
import io.shiftai.travelsmart.databinding.FragmentExploreBinding
import io.shiftai.travelsmart.databinding.FragmentWeatherBinding
import io.shiftai.travelsmart.util.hideBottomNavigationView
import io.shiftai.travelsmart.util.verticalGradientText
import org.json.JSONException
import org.json.JSONObject
import java.net.URLEncoder
import java.text.DecimalFormat

class WeatherFragment : Fragment() {
    private companion object {
        const val COUNTRY = "PK"
    }

    private lateinit var binding: FragmentWeatherBinding
    private lateinit var df: DecimalFormat
    private val args by navArgs<WeatherFragmentArgs>()
    private val url = "https://api.openweathermap.org/data/2.5/weather"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentWeatherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        df = DecimalFormat("#.##")
        val plan = args.plan
        getWeatherDetails(plan)

        binding.back.setOnClickListener {
            val bundle = Bundle().apply {
                putParcelable("plan", plan)
            }
            findNavController().navigate(R.id.action_weatherFragment_to_planFragment, bundle)
        }
    }

    private fun getWeatherDetails(plan: Plan) {
        val city = plan.destination.trim()
        if (city.isEmpty()) {
            binding.tvResult.text = "This plan has no destination to show the weather for."
            return
        }
        if (BuildConfig.OPENWEATHER_API_KEY.isEmpty()) {
            binding.tvResult.text = "Weather is not set up: add OPENWEATHER_API_KEY to local.properties."
            return
        }
        binding.tvResult.text = "Loading the weather for $city…"

        val query = URLEncoder.encode("$city,$COUNTRY", "UTF-8")
        val requestUrl = "$url?q=$query&units=metric&appid=${BuildConfig.OPENWEATHER_API_KEY}"
        val stringRequest = StringRequest(
            Request.Method.GET, requestUrl,
            { response ->
                if (!isAdded) return@StringRequest
                try {
                    val json = JSONObject(response)
                    val description = json.getJSONArray("weather").getJSONObject(0).getString("description")
                    val main = json.getJSONObject("main")
                    val wind = json.getJSONObject("wind").getDouble("speed")
                    val clouds = json.getJSONObject("clouds").getInt("all")
                    val cityName = json.getString("name")
                    val countryName = json.getJSONObject("sys").getString("country")
                    binding.tvResult.setTextColor(Color.WHITE)
                    binding.tvResult.text = buildString {
                        append("Current weather of $cityName ($countryName)")
                        append("\n Temp: ${df.format(main.getDouble("temp"))} °C")
                        append("\n Feels Like: ${df.format(main.getDouble("feels_like"))} °C")
                        append("\n Humidity: ${main.getInt("humidity")}%")
                        append("\n Description: $description")
                        append("\n Wind Speed: $wind m/s")
                        append("\n Cloudiness: $clouds%")
                        append("\n Pressure: ${main.getInt("pressure")} hPa")
                    }
                } catch (e: JSONException) {
                    binding.tvResult.text = "Could not read the weather data."
                }
            },
            { error ->
                if (!isAdded) return@StringRequest
                val status = error.networkResponse?.statusCode
                binding.tvResult.text = when (status) {
                    404 -> "No weather found for $city."
                    401 -> "The weather API key is not valid."
                    else -> "Could not load the weather. Check your internet connection."
                }
            }
        )
        Volley.newRequestQueue(requireContext()).add(stringRequest)
    }

    override fun onResume() {
        super.onResume()

        hideBottomNavigationView()
    }
}