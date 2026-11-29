package io.shiftai.travelsmart.planner

import io.shiftai.travelsmart.data.Place

/**
 * Built-in places the trip planner chooses from. Coordinates are approximate (to about 1 km),
 * which is enough to order stops sensibly. Category names match the activity cards in the app.
 */
object PlaceCatalog {

    const val FOOD = "Food"
    const val NATURE = "Nature"
    const val CULTURE = "Culture"
    const val BEACH = "Beach"
    const val ADVENTURE = "Adventure"
    const val LUXURY = "Luxury"
    const val SHOPPING = "Shopping"
    const val ART_MUSIC = "Art & Music"

    val categories = listOf(FOOD, NATURE, CULTURE, BEACH, ADVENTURE, LUXURY, SHOPPING, ART_MUSIC)

    private fun p(name: String, city: String, lat: Double, lon: Double, desc: String, vararg cats: String) =
        Place(name, city, cats.toList(), lat, lon, desc)

    val places: List<Place> = listOf(
        // Karachi
        p("Mazar-e-Quaid", "Karachi", 24.8754, 67.0401, "Mausoleum of Muhammad Ali Jinnah", CULTURE),
        p("Clifton Beach", "Karachi", 24.7925, 67.0305, "Sea View promenade on the Arabian Sea", BEACH, NATURE),
        p("Burns Road Food Street", "Karachi", 24.8566, 67.0187, "Old Karachi street food", FOOD),
        p("Port Grand", "Karachi", 24.8433, 66.9950, "Harbour-side food and leisure strip", FOOD, LUXURY),
        p("Mohatta Palace Museum", "Karachi", 24.8131, 67.0331, "Art museum in a 1920s palace", ART_MUSIC, CULTURE),
        p("Frere Hall", "Karachi", 24.8473, 67.0335, "Colonial hall with Sadequain murals", CULTURE, ART_MUSIC),
        p("Dolmen Mall Clifton", "Karachi", 24.8022, 67.0293, "Large mall by the sea", SHOPPING, LUXURY),
        p("Zainab Market", "Karachi", 24.8540, 67.0300, "Bargain market in Saddar", SHOPPING),
        p("French Beach", "Karachi", 24.8537, 66.8538, "Quiet rocky beach west of the city", BEACH),
        p("Churna Island", "Karachi", 24.9030, 66.6060, "Snorkelling and cliff diving", ADVENTURE, BEACH),
        p("Do Darya", "Karachi", 24.7800, 67.0480, "Seafront restaurants in DHA", FOOD, LUXURY),
        p("National Museum of Pakistan", "Karachi", 24.8590, 67.0170, "Indus Valley and Gandhara collections", CULTURE),

        // Lahore
        p("Badshahi Mosque", "Lahore", 31.5881, 74.3107, "Mughal mosque from 1673", CULTURE),
        p("Lahore Fort", "Lahore", 31.5880, 74.3153, "Mughal citadel and Sheesh Mahal", CULTURE),
        p("Fort Road Food Street", "Lahore", 31.5866, 74.3112, "Rooftop dining facing the mosque", FOOD),
        p("Shalimar Gardens", "Lahore", 31.5858, 74.3820, "Mughal terraced gardens", NATURE, CULTURE),
        p("Lahore Museum", "Lahore", 31.5682, 74.3083, "Art and history museum on the Mall", ART_MUSIC, CULTURE),
        p("Anarkali Bazaar", "Lahore", 31.5700, 74.3070, "Old bazaar for clothes and crafts", SHOPPING),
        p("Packages Mall", "Lahore", 31.4710, 74.3560, "Large modern mall", SHOPPING, LUXURY),
        p("Alhamra Arts Council", "Lahore", 31.5560, 74.3360, "Theatre, music and exhibitions", ART_MUSIC),
        p("Jallo Park", "Lahore", 31.5730, 74.4700, "Wildlife park and lakes", NATURE, ADVENTURE),
        p("Wagah Border Ceremony", "Lahore", 31.6047, 74.5728, "Daily flag-lowering ceremony", CULTURE),

        // Islamabad
        p("Faisal Mosque", "Islamabad", 33.7295, 73.0372, "Landmark mosque below the Margalla Hills", CULTURE),
        p("Daman-e-Koh", "Islamabad", 33.7380, 73.0570, "Viewpoint over the city", NATURE),
        p("Pakistan Monument", "Islamabad", 33.6931, 73.0689, "Petal-shaped national monument", CULTURE),
        p("Lok Virsa Museum", "Islamabad", 33.6880, 73.0830, "Folk heritage, music and crafts", ART_MUSIC, CULTURE),
        p("Monal Pir Sohawa", "Islamabad", 33.7590, 73.0830, "Hilltop restaurants with city views", FOOD, LUXURY),
        p("Margalla Trail 3", "Islamabad", 33.7330, 73.0740, "Popular hiking trail", ADVENTURE, NATURE),
        p("Centaurus Mall", "Islamabad", 33.7080, 73.0500, "Mall in the city centre", SHOPPING, LUXURY),
        p("Rawal Lake", "Islamabad", 33.7000, 73.1250, "Lake park and boating", NATURE),
        p("Saidpur Village", "Islamabad", 33.7410, 73.0680, "Restored village with restaurants", FOOD, CULTURE),

        // Naran
        p("Lake Saiful Muluk", "Naran", 34.8770, 73.6930, "Alpine lake below Malika Parbat", NATURE),
        p("Lulusar Lake", "Naran", 35.0830, 73.9060, "High lake that feeds the Kunhar River", NATURE),
        p("Babusar Top", "Naran", 35.1470, 74.0420, "Mountain pass at about 4,170 m", ADVENTURE, NATURE),
        p("Naran Bazaar", "Naran", 34.9090, 73.6510, "Trout restaurants and shops", FOOD, SHOPPING),
        p("Lalazar Meadows", "Naran", 34.9130, 73.7030, "Jeep ride to pine meadows", ADVENTURE, NATURE),
        p("Batakundi", "Naran", 34.9370, 73.7380, "Valley stop on the Kunhar River", NATURE),

        // Hunza
        p("Baltit Fort", "Hunza", 36.3270, 74.6680, "Old royal fort above Karimabad", CULTURE),
        p("Altit Fort", "Hunza", 36.3170, 74.6810, "Oldest fort in the valley", CULTURE),
        p("Attabad Lake", "Hunza", 36.3220, 74.8610, "Turquoise lake with boating", NATURE, ADVENTURE),
        p("Passu Cones", "Hunza", 36.4600, 74.8930, "Cathedral-shaped peaks", NATURE),
        p("Hussaini Suspension Bridge", "Hunza", 36.4250, 74.8850, "Famous rope-and-plank bridge", ADVENTURE),
        p("Eagle's Nest Duikar", "Hunza", 36.3330, 74.7010, "Sunrise viewpoint over the valley", NATURE),
        p("Karimabad Bazaar", "Hunza", 36.3240, 74.6670, "Cafés, apricots and handicrafts", FOOD, SHOPPING),
        p("Khunjerab Pass", "Hunza", 36.8500, 75.4280, "China border at about 4,700 m", ADVENTURE),

        // Skardu
        p("Shangrila Resort", "Skardu", 35.4230, 75.4480, "Resort on Lower Kachura Lake", LUXURY, NATURE),
        p("Upper Kachura Lake", "Skardu", 35.4350, 75.4390, "Clear mountain lake", NATURE),
        p("Shigar Fort", "Skardu", 35.4240, 75.7340, "Restored fort palace", CULTURE, LUXURY),
        p("Deosai Plains", "Skardu", 35.0400, 75.4800, "High-altitude plateau", NATURE, ADVENTURE),
        p("Katpana Cold Desert", "Skardu", 35.3170, 75.5690, "High desert with sand dunes", ADVENTURE),
        p("Satpara Lake", "Skardu", 35.2260, 75.6300, "Lake above the town", NATURE),
        p("Kharpocho Fort", "Skardu", 35.2970, 75.6370, "Fort on the rock above Skardu", CULTURE),
        p("Skardu Bazaar", "Skardu", 35.2930, 75.6330, "Main market for food and gems", SHOPPING, FOOD),
    )

    val cities: List<String> = places.map { it.city }.distinct()

    /** Finds a supported city in free text such as "karachi" or "Naran Valley". */
    fun matchCity(text: String): String? {
        val query = text.trim().lowercase()
        if (query.isEmpty()) return null
        return cities.firstOrNull { query.contains(it.lowercase()) || (query.length >= 3 && it.lowercase().startsWith(query)) }
    }

    fun placesIn(city: String): List<Place> = places.filter { it.city.equals(city, ignoreCase = true) }
}
