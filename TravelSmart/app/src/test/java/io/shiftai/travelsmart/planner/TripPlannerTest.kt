package io.shiftai.travelsmart.planner

import io.shiftai.travelsmart.data.Place
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TripPlannerTest {

    // The 7 places from TSP.ipynb
    private val notebookPlaces = listOf(
        Place("Nathia Gali", lat = 34.07001635937411, lon = 73.39222911181074),
        Place("Kalash Valley", lat = 35.71712899349611, lon = 71.75502048832747),
        Place("Kaghan Valley", lat = 34.542072615609854, lon = 73.35015019497992),
        Place("Mahodand Lake", lat = 35.70291721965972, lon = 72.65772831380825),
        Place("Green Top Kalam", lat = 35.475533031042524, lon = 72.60536927198704),
        Place("Kawai Waterfall", lat = 34.634401233577776, lon = 73.44376337344023),
        Place("Miranjani", lat = 34.10498160833067, lon = 73.40732932449558),
    )

    @Test
    fun haversineMatchesKnownDistance() {
        // Karachi to Lahore is about 1,030 km in a straight line
        val km = haversineKm(24.8607, 67.0011, 31.5204, 74.3587)
        assertEquals(1030.0, km, 20.0)
    }

    @Test
    fun geneticAlgorithmFindsShortestRoundTripLikeTheNotebook() {
        val distances = TripPlanner.distanceMatrix(notebookPlaces)
        val route = RouteOptimizer().optimise(distances)
        val gaKm = RouteOptimizer.routeLength(route, distances)

        assertEquals(530.6, bruteForceShortest(distances), 0.1) // same value as the notebook
        assertEquals(bruteForceShortest(distances), gaKm, 0.01)
    }

    @Test
    fun geneticAlgorithmIsNearOptimalOnRandomCities() {
        val random = Random(7)
        repeat(5) {
            val places = List(8) { Place("P$it", lat = 33 + random.nextDouble() * 3, lon = 72 + random.nextDouble() * 3) }
            val distances = TripPlanner.distanceMatrix(places)
            val gaKm = RouteOptimizer.routeLength(RouteOptimizer().optimise(distances), distances)
            val best = bruteForceShortest(distances)
            assertTrue("GA $gaKm km vs optimum $best km", gaKm <= best * 1.05)
        }
    }

    @Test
    fun everyPlaceIsVisitedExactlyOnce() {
        val distances = TripPlanner.distanceMatrix(notebookPlaces)
        val route = RouteOptimizer().optimise(distances)
        assertEquals((0 until notebookPlaces.size).toSet(), route.toSet())
        assertEquals(notebookPlaces.size, route.size)
    }

    @Test
    fun planUsesChosenActivitiesAndSplitsIntoDays() {
        val days = TripPlanner().plan("Karachi", listOf(PlaceCatalog.FOOD, PlaceCatalog.BEACH), 2)

        assertEquals(2, days.size)
        assertEquals(listOf(1, 2), days.map { it.num })
        val stops = days.flatMap { it.stops }
        assertTrue(stops.all { PlaceCatalog.FOOD in it.categories || PlaceCatalog.BEACH in it.categories })
        assertEquals(stops.size, stops.distinct().size)
        assertTrue(days.all { it.stops.size <= TripPlanner.STOPS_PER_DAY })
        assertTrue(days.all { it.stops.isNotEmpty() })
    }

    @Test
    fun fewMatchesAreToppedUpWithOtherPlaces() {
        // Naran has no beach: the planner still fills the days with other places in Naran
        val days = TripPlanner().plan("Naran", listOf(PlaceCatalog.BEACH), 2)
        val stops = days.flatMap { it.stops }
        assertTrue(stops.size >= 2 * TripPlanner.MIN_STOPS_PER_DAY)
        assertTrue(stops.all { it.city == "Naran" })
    }

    @Test
    fun dayDistanceIsTheSumOfItsLegs() {
        val days = TripPlanner().plan("Lahore", emptyList(), 2)
        for (day in days) {
            assertEquals(TripPlanner.pathKm(day.stops), day.km, 1e-9)
        }
    }

    @Test
    fun unknownCityGivesNoPlan() {
        assertTrue(TripPlanner().plan("Atlantis", emptyList(), 3).isEmpty())
    }

    @Test
    fun cityMatching() {
        assertEquals("Naran", PlaceCatalog.matchCity("Naran Valley"))
        assertEquals("Karachi", PlaceCatalog.matchCity("  karachi "))
        assertEquals("Islamabad", PlaceCatalog.matchCity("isla"))
        assertNull(PlaceCatalog.matchCity("a"))
        assertNull(PlaceCatalog.matchCity("Paris"))
    }

    private fun bruteForceShortest(distances: Array<DoubleArray>): Double {
        val rest = (1 until distances.size).toList()
        var best = Double.MAX_VALUE
        fun permute(prefix: List<Int>, remaining: List<Int>) {
            if (remaining.isEmpty()) {
                best = minOf(best, RouteOptimizer.routeLength((listOf(0) + prefix).toIntArray(), distances))
                return
            }
            for (r in remaining) permute(prefix + r, remaining - r)
        }
        permute(emptyList(), rest)
        return best
    }
}
