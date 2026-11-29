# TravelSmart

An Android travel planner for Pakistan (Kotlin), built as a B.Sc. final-year project at SZABIST. Travellers can book ready-made tour plans from travel agents, or generate their own day-by-day itinerary. The generated route is optimised with a genetic algorithm that solves the Travelling Salesman Problem, so the stops are visited in an order that keeps travel distance short.

The repository has two parts:

| Part | What it is |
|------|------------|
| [`TravelSmart/`](TravelSmart) | The Android app (Kotlin, Firebase) |
| [`TSP.ipynb`](TSP.ipynb) | The route-optimisation research notebook (Python): the genetic algorithm, tested against the true shortest route |

## Walkthrough

| Plan a trip | Save and reopen | Agent plans |
|:---:|:---:|:---:|
| <img src="docs/clips/plan.gif" width="230" alt="Choosing Hunza, dates and activities, then the generated 3-day itinerary"> | <img src="docs/clips/saved.gif" width="230" alt="Saving the trip and opening it again from My Trips"> | <img src="docs/clips/agent.gif" width="230" alt="Browsing agent plans, opening a plan and its weather"> |

The app animations are recreated from the app's own layouts, fonts, colours, icons and images, not screen recordings. The itinerary in them is the planner's real output for a 3-day Hunza trip (Nature, Culture, Adventure). The agent plans, dates and weather values are placeholders: in the real app they come from Firestore and OpenWeatherMap.

<p align="center">
<img src="docs/clips/route-optimisation.gif" width="560" alt="The genetic algorithm shortening a 15-stop route over 500 generations">
</p>

This one is the real algorithm: the genetic algorithm from the notebook on a 15-stop road trip through northern Pakistan, showing the best route of each generation. It goes from 1,857 km in the first generation to 1,084 km, which an exact solver (Held-Karp) confirms is the shortest possible round trip. A random order averages about 2,650 km.

## Features

**Plan your own trip**
- Pick a destination (Karachi, Lahore, Islamabad, Naran, Hunza or Skardu) and travel dates
- Choose the activities you like: Food, Nature, Culture, Beach, Adventure, Luxury, Shopping, Art & Music
- TravelSmart picks matching places, orders them into a short route with the genetic algorithm and splits the route into days, so places close to each other are visited on the same day
- See every day's stops with the distance between them, then save the trip to **My Trips** (stored in Firestore per user)

**Agent tour plans**
- Browse plans published by travel agents, filtered by All, Latest and Popular (rating)
- Plan details: budget, duration, rating, what is included and excluded, and a day-by-day schedule
- Current weather at the destination (OpenWeatherMap)
- Download the plan as a PDF
- Send a booking request to the agent

**Explore and account**
- Explore pages for Skardu, Rama Lake, the Tomb of Bibi Jawindi and Faisal Mosque
- Sign up, sign in and password reset (Firebase Authentication), profile picture upload (Firebase Storage)

## How the route optimisation works

The places of a trip form a Travelling Salesman Problem: find the order that visits every place once with the shortest total distance. The number of possible orders grows very fast (15 places already have over 43 billion round trips), so TravelSmart uses a genetic algorithm:

1. **Population:** 100 random routes
2. **Selection:** the 5 shortest routes always survive (elitism); the rest are picked by roulette wheel, where shorter routes have a bigger chance
3. **Crossover:** ordered crossover combines two parent routes into a child that still visits every place exactly once
4. **Mutation:** occasionally two places in a route swap
5. Repeat for 300 generations (500 in the notebook), then take the shortest route

Distances are great-circle distances in kilometres (haversine formula).

**Result in the notebook:** for 7 places in northern Pakistan (Nathia Gali, Kalash Valley, Kaghan Valley, Mahodand Lake, Green Top Kalam, Kawai Waterfall, Miranjani), the genetic algorithm finds a 530.6 km round trip. Checking all 360 possible round trips confirms this is the shortest one. It is 37 % shorter than the average route in a random order (847.4 km).

The app uses the same algorithm ([`RouteOptimizer.kt`](TravelSmart/app/src/main/java/io/shiftai/travelsmart/planner/RouteOptimizer.kt)), and the unit tests check it against the brute-force optimum. [`TripPlanner.kt`](TravelSmart/app/src/main/java/io/shiftai/travelsmart/planner/TripPlanner.kt) then opens the round trip at its longest leg and splits it into days.

## Architecture

- **MVVM** with ViewModels exposing Kotlin `StateFlow` and a `Resource` loading/success/error wrapper
- **Dependency injection** with Dagger Hilt
- **Navigation Component** with Safe Args and a bottom navigation bar
- **Firebase:** Authentication, Cloud Firestore, Storage
- **Kotlin Coroutines** (the genetic algorithm runs off the main thread), ViewBinding, Glide, Volley

### Firestore data model

```
agentPlans/{planId}                    tour plans published by agents
agentPlans/{planId}/daysList/{dayId}   day-by-day schedule of a plan
bookingRequests/{requestId}            booking requests sent from the app
user/{uid}                             profile
user/{uid}/trips/{tripId}              trips the user generated and saved
```

## Run it

1. Open the `TravelSmart/` folder in Android Studio.
2. Create a Firebase project with **Email/Password** sign-in, **Cloud Firestore** and **Storage**. Register the Android app `io.shiftai.travelsmart` and put its `google-services.json` in `TravelSmart/app/`. The file is not in this repository.
3. For the weather screen, get a free API key from [OpenWeatherMap](https://openweathermap.org/api) and add it to `TravelSmart/local.properties`:
   ```
   OPENWEATHER_API_KEY=your_key
   ```
4. Run the app (Android 5.0 / API 21 or newer). Run the unit tests with `./gradlew testDebugUnitTest`.

To run the notebook: `pip install numpy pandas matplotlib jupyter`, then open `TSP.ipynb`.

## Limits

- The trip planner chooses from a built-in list of 53 places in 6 cities ([`PlaceCatalog.kt`](TravelSmart/app/src/main/java/io/shiftai/travelsmart/planner/PlaceCatalog.kt)), with coordinates accurate to about 1 km. Distances are straight-line distances, not road distances.
- Agent plans and their day schedules are created directly in Firestore; there is no agent app.
- A booking request is stored in Firestore for the agent to follow up; there is no payment.

## Changelog

**November 2026**
- Completed the custom trip planner: activity choices are used, an itinerary is generated with the genetic algorithm, and trips can be saved and reopened from My Trips (before, the categories were ignored, no itinerary was generated and My Trips was a static mock-up)
- Notebook: fixed mutation (it swapped whole routes instead of places within a route), switched to real distances in km, added a convergence plot and a brute-force check against the true optimum
- Each agent plan now shows its own day schedule (before, every plan loaded one hard-coded plan's days)
- PDF download works on Android 10 and newer (it wrote to a folder those versions block)
- Book now stores a booking request for the agent instead of only showing a message
- Weather: the API key moved out of the source code into `local.properties`; the request, error messages and city lookup were fixed
- The project builds again: three libraries were only available on JCenter, which has shut down. Two were unused and were removed; the loading button was replaced with a small class in the project
- Fixed crashes when a plan had fewer than two images, and when continuing without dates
- Unit tests for the route optimiser and trip planner
- `google-services.json` is no longer tracked; the README explains the Firebase setup
