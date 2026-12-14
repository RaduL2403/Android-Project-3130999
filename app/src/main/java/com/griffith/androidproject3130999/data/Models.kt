// Radu Lupu 3130999


package com.griffith.androidproject3130999.data

import androidx.compose.ui.graphics.Color
import com.griffith.androidproject3130999.ui.theme.*

// Badges and border colors for each car tier
enum class CarRarity(
    val label: String,
    val color: Color,
    val borderColor: Color
) {
    SUPERCAR("SUPERCAR", SupercarOrange, SupercarBorder),
    HYPERCAR("HYPERCAR", HypercarRed, HypercarBorder),
    TRACK_EDITION("TRACK EDITION", TrackPurple, TrackBorder),
    EXOTIC("EXOTIC", ExoticGreen, ExoticBorder),
    COMMON("COMMON", CommonBlue, CommonBorder)
}

// ambient conditions at the time of a car spot
data class WeatherInfo(
    val dateString: String = "Thursday, June 12",
    val condition: String = "Light rain",
    val tempC: Int = 14,
    val description: String = "Great spotting weather"
)

// item for today's car hunt
data class DailyTask(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean =false,
    val carMakeHint: String = ""
)

//metadata for a spotted vehicle
data class CarSpot(
    val id: String,
    val brand: String,
    val model: String,
    val trim: String = "",
    val rarity: CarRarity =CarRarity.SUPERCAR,
    val location: String = "Grafton Street, Dublin",
    val timestamp: String = "8:42 AM",
    val weatherDescription: String = "Light rain · 14°C",
    val spotterName: String = "Alex BimBIm",
    val spotterInitials: String = "AC",
    val note: String = "Arancio orange against the Dublin skyline. A perfect morning catch.",
    val engineType: String = "5.2L V10",
    val bodyType: String = "Coupe",
    val horsepower: String = "640 HP",
    val topSpeed: String = "325 km/h",
    val year: String = "2023",
    val latitude: Double = 53.3418,
    val longitude: Double = -6.2599,
    val imageResId: Int? = null,
    val imageUri: String? = null
)

// Holds user details, stats, streak counter, and favorite car reference.
data class UserProfile(
    val name: String = "Alex BimBIm",
    val email: String = "alex.bimbim@exotichunt.com",
    val age: Int = 24,
    val country: String = "Ireland",
    val city: String = "Dublin",
    val streakCount: Int = 12,
    val totalSpots: Int = 42,
    val tasksCompleted: Int = 18,
    val favoriteCarSpotId: String = "lambo_1",
    val avatarUri: String? = null,
    val lastCatchTimestamp: Long = 0L
)

//The 5 main app pages
enum class Screen(val title: String){
    ACTIVITY("Activity"),
    MAP("Map"),
    CAMERA("Camera"),
    ALBUM("Album"),
    PROFILE("Profile")
}
