package io.shiftai.travelsmart.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/** A place a trip can visit. Default values give Firestore the empty constructor it needs. */
@Parcelize
data class Place(
    val name: String = "",
    val city: String = "",
    val categories: List<String> = emptyList(),
    val lat: Double = 0.0,
    val lon: Double = 0.0,
    val desc: String = "",
) : Parcelable

/** One day of a generated trip: its stops in visiting order and the distance between them. */
@Parcelize
data class TripDay(
    val num: Int = 0,
    val stops: List<Place> = emptyList(),
    val km: Double = 0.0,
) : Parcelable
