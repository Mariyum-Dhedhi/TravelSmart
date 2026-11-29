package io.shiftai.travelsmart.util

import io.shiftai.travelsmart.R

/** Header image for a generated trip, from the images that ship with the app (cities without a matching photo get the brand colour). */
fun cityImage(city: String): Int = when (city.lowercase()) {
    "islamabad" -> R.drawable.faisal_explore
    "naran" -> R.drawable.naran
    "skardu" -> R.drawable.skardu_explore
    "hunza" -> R.drawable.musa_full // snowy northern peaks
    else -> R.color.dark_green // no matching photo in the app: plain brand colour
}
