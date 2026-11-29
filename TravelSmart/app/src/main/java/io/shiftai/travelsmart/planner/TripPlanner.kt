package io.shiftai.travelsmart.planner

import io.shiftai.travelsmart.data.Place
import io.shiftai.travelsmart.data.TripDay

/**
 * Builds a day-by-day itinerary:
 * 1. picks places in the city that match the chosen activities (balanced across them),
 * 2. orders them into a short route with [RouteOptimizer],
 * 3. opens the round trip at its longest leg, so that leg is never travelled,
 * 4. splits the route into consecutive days, so places close together share a day.
 */
class TripPlanner(
    private val catalog: List<Place> = PlaceCatalog.places,
    private val optimizer: RouteOptimizer = RouteOptimizer(),
) {

    fun plan(city: String, categories: List<String>, numDays: Int): List<TripDay> {
        require(numDays >= 1) { "A trip needs at least one day" }
        val inCity = catalog.filter { it.city.equals(city, ignoreCase = true) }
        if (inCity.isEmpty()) return emptyList()

        val chosen = choosePlaces(inCity, categories, numDays)
        val route = orderByShortestRoute(chosen)
        return splitIntoDays(route, numDays)
    }

    internal fun choosePlaces(inCity: List<Place>, categories: List<String>, numDays: Int): List<Place> {
        val maxStops = numDays * STOPS_PER_DAY
        val minStops = minOf(numDays * MIN_STOPS_PER_DAY, inCity.size)
        if (categories.isEmpty()) return inCity.take(maxStops)

        // Take places round-robin across the chosen activities, so one activity doesn't crowd out the rest
        val queues = categories.map { cat -> inCity.filter { cat in it.categories }.toMutableList() }
        val chosen = LinkedHashSet<Place>()
        while (chosen.size < maxStops && queues.any { it.isNotEmpty() }) {
            for (queue in queues) {
                while (queue.isNotEmpty() && queue.first() in chosen) queue.removeAt(0)
                if (queue.isNotEmpty() && chosen.size < maxStops) chosen.add(queue.removeAt(0))
            }
        }
        // Too few matches for the trip length: fill up with other places in the city
        for (place in inCity) {
            if (chosen.size >= minStops) break
            chosen.add(place)
        }
        return chosen.toList()
    }

    internal fun orderByShortestRoute(places: List<Place>): List<Place> {
        if (places.size <= 2) return places
        val distances = distanceMatrix(places)
        val order = optimizer.optimise(distances)

        // Open the round trip at its longest leg: leg i goes from order[i] to order[i + 1]
        fun leg(i: Int) = distances[order[i]][order[(i + 1) % order.size]]
        val longestLeg = order.indices.maxByOrNull { leg(it) }!!
        val start = (longestLeg + 1) % order.size
        return List(order.size) { places[order[(start + it) % order.size]] }
    }

    internal fun splitIntoDays(route: List<Place>, numDays: Int): List<TripDay> {
        val days = mutableListOf<TripDay>()
        var index = 0
        for (day in 1..numDays) {
            // Spread the stops evenly; earlier days take the extra stop when it doesn't divide evenly
            val remainingDays = numDays - day + 1
            val count = (route.size - index + remainingDays - 1) / remainingDays
            val stops = route.subList(index, index + count)
            index += count
            days.add(TripDay(num = day, stops = stops, km = pathKm(stops)))
        }
        return days
    }

    companion object {
        const val STOPS_PER_DAY = 4
        const val MIN_STOPS_PER_DAY = 2

        fun distanceMatrix(places: List<Place>): Array<DoubleArray> =
            Array(places.size) { i ->
                DoubleArray(places.size) { j -> haversineKm(places[i].lat, places[i].lon, places[j].lat, places[j].lon) }
            }

        /** Distance of visiting the stops in order (not returning to the start). */
        fun pathKm(stops: List<Place>): Double =
            stops.zipWithNext { a, b -> haversineKm(a.lat, a.lon, b.lat, b.lon) }.sum()
    }
}
