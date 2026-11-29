package io.shiftai.travelsmart.planner

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/** Great-circle distance between two points in kilometres (haversine formula). */
fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val earthRadiusKm = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val h = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    return 2 * earthRadiusKm * asin(sqrt(h))
}

/**
 * Orders places so the round trip through all of them is short, with a genetic algorithm.
 * This is the algorithm from TSP.ipynb: a population of routes evolves through elitism,
 * roulette-wheel selection, ordered crossover and swap mutation.
 */
class RouteOptimizer(
    private val populationSize: Int = 100,
    private val eliteSize: Int = 5,
    private val mutationRate: Double = 0.01,
    private val generations: Int = 300,
    private val random: Random = Random(42),
) {

    /**
     * Returns the visiting order as indices into [distances], a symmetric matrix of distances in km.
     * The route is a round trip: the last place connects back to the first.
     */
    fun optimise(distances: Array<DoubleArray>): IntArray {
        val n = distances.size
        if (n <= 3) return IntArray(n) { it } // every order of 3 or fewer places is equally long

        var population = List(populationSize) { IntArray(n) { it }.also { route -> route.shuffle(random) } }
        repeat(generations) { population = nextGeneration(population, distances) }
        return population.minByOrNull { routeLength(it, distances) }!!
    }

    private fun nextGeneration(population: List<IntArray>, distances: Array<DoubleArray>): List<IntArray> {
        val ranked = population.sortedBy { routeLength(it, distances) }
        val fitness = ranked.map { 1.0 / routeLength(it, distances) }
        val totalFitness = fitness.sum()

        // The best routes always survive; the rest of the mating pool is picked by roulette wheel
        val elites = ranked.take(eliteSize)
        val matingPool = elites + List(population.size - eliteSize) { pickByRoulette(ranked, fitness, totalFitness) }
        val shuffled = matingPool.shuffled(random)
        val children = List(population.size - eliteSize) { i ->
            mutate(breed(shuffled[i], shuffled[shuffled.size - i - 1]))
        }
        return elites.map { it.copyOf() } + children
    }

    private fun pickByRoulette(ranked: List<IntArray>, fitness: List<Double>, totalFitness: Double): IntArray {
        val pick = random.nextDouble() * totalFitness
        var cumulative = 0.0
        for (i in ranked.indices) {
            cumulative += fitness[i]
            if (pick <= cumulative) return ranked[i]
        }
        return ranked.last()
    }

    /** Ordered crossover: a slice of the first parent, then the other places in the second parent's order. */
    private fun breed(first: IntArray, second: IntArray): IntArray {
        val a = random.nextInt(first.size)
        val b = random.nextInt(first.size)
        val slice = first.copyOfRange(minOf(a, b), maxOf(a, b))
        val inSlice = slice.toHashSet()
        return slice + second.filter { it !in inSlice }.toIntArray()
    }

    /** Swap mutation on a copy of the route. */
    private fun mutate(route: IntArray): IntArray {
        val result = route.copyOf()
        for (i in result.indices) {
            if (random.nextDouble() < mutationRate) {
                val j = random.nextInt(result.size)
                val tmp = result[i]
                result[i] = result[j]
                result[j] = tmp
            }
        }
        return result
    }

    companion object {
        /** Length of a round trip in km. */
        fun routeLength(route: IntArray, distances: Array<DoubleArray>): Double {
            var total = 0.0
            for (i in route.indices) {
                total += distances[route[i]][route[(i + 1) % route.size]]
            }
            return total
        }
    }
}
