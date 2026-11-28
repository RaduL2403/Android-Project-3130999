// Radu Lupu 3130999
package com.griffith.androidproject3130999.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

// State manager for the app
object AppRepository {

    // Check if user is logged in
    var isLoggedIn by mutableStateOf(true)
        private set

    // Current User Profile
    var userProfile by mutableStateOf(SampleData.defaultProfile)
        private set

    // Active Navigation Screen
    var currentScreen by mutableStateOf(Screen.ACTIVITY)
        private set

    // Weather Info
    var weather by mutableStateOf(SampleData.sampleWeather)
        private set

    // Daily Tasks
    var tasks by mutableStateOf(SampleData.sampleTasks)
        private set

    // All spotted vehicles
    var spots by mutableStateOf(SampleData.latestCaptures)
        private set

    // Spot of the day
    var spotOfTheDay by mutableStateOf(SampleData.spotOfTheDay)
        private set

    // Currently selected car spot for the detail popup
    var activeDetailSpot by mutableStateOf<CarSpot?>(null)
        private set

    // Picked gallery image URI for AI Review Screen (not really AI yet)
    var pickedGalleryUri by mutableStateOf<String?>(null)
        private set

    // Selected car spot on the Map page
    var selectedMapSpot by mutableStateOf<CarSpot?>(null)
        private set

    // Light sensor reading (in Lux units)
    var currentLux by mutableStateOf(300f)
        private set

    // Night spotting mode (lux < 40 lux)
    val isNightMode: Boolean
        get() = currentLux < 40f

    // Total phone shake triggers count
    var shakeCount by mutableStateOf(0)
        private set

    //Shake notification banner
    var shakeFeedbackMessage by mutableStateOf<String?>(null)
        private set

    //Loading userr profile details from SharedPreferences
    fun loadPersistedData(context: Context){
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val savedName = prefs.getString("user_name", null)
        val savedEmail = prefs.getString("user_email", null)
        val savedAge = prefs.getInt("user_age", -1)
        val savedCountry = prefs.getString("user_country", null)
        val savedCity = prefs.getString("user_city", null)
        val savedAvatar = prefs.getString("user_avatar", null)

        if(savedName != null){
            userProfile = userProfile.copy(
                name = savedName,
                email = savedEmail ?: userProfile.email,
                age = if (savedAge !=-1) savedAge else userProfile.age,
                country = savedCountry ?: userProfile.country,
                city = savedCity ?: userProfile.city,
                avatarUri = savedAvatar ?: userProfile.avatarUri

            )
        }

    }

    // Persist user profile details to SharedPreferences
    private fun persistUserProfile(context: Context) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("user_name", userProfile.name)
            .putString("user_email", userProfile.email)
            .putInt("user_age", userProfile.age)
            .putString("user_country", userProfile.country)
            .putString("user_city", userProfile.city)
            .putString("user_avatar", userProfile.avatarUri)
            .apply()
    }

    //Updating light sensor value and weather status
    fun updateLightSensor(lux: Float) {
        currentLux = lux
        if (lux < 40f){
            weather = weather.copy(
                condition = "Night Spotting",
                description = "Low-light hunting conditions"
            )

        } else {
            weather = weather.copy(
                condition = "Light rain",
                description = "Great spotting weather"
            )
        }

    }

    //Updating temperature sensor reading
    fun updateTemperatureSensor(tempC: Float) {
        weather = weather.copy(tempC = tempC.toInt())
    }

    // Shake event (refreshes Spot of the Day and creates more weather-based tasks )
    fun onPhoneShakeDetected(){
        shakeCount++

        if (spots.isNotEmpty()) {
            val randomSpot = spots.filter {it.id != spotOfTheDay.id }.randomOrNull() ?: spots.random()
            spotOfTheDay = randomSpot
            shakeFeedbackMessage = "👋 Shake Motion Detected! Refreshed Spot of the Day & Daily Tasks"
        }

        //task generation based on weather and more car brands
        tasks = if (isNightMode) {
            listOf(
                DailyTask("task_1", "McLaren 720S", "Capture headlamp glow in light Dublin rain", false, "McLaren"),
                DailyTask("task_2", "Aston Martin DBS", "Find a supercar reflected on a wet street", false, "Aston Martin"),
                DailyTask("task_3", "Audi RS6", "Spot wet street reflections near Docklands", false, "Audi")
            )
        } else{
            listOf(
                DailyTask("task_1", "Bugatti Chiron", "Capture a hypercar under clear Dublin sky", false, "Bugatti"),
                DailyTask("task_2", "Lexus LFA", "Spot V10 engine sound reflection near Grafton St", false, "Lexus"),
                DailyTask("task_3", "Mercedes-AMG GT", "Capture a coupe contrasting overcast sky", false, "Mercedes")
            )

        }


    }

    //Dismiss shake notification banner
    fun dismissShakeFeedback() {
        shakeFeedbackMessage = null
    }

    //Select a car spot on the Map screen
    fun selectMapSpot(spot: CarSpot?) {
        selectedMapSpot = spot
    }

    //gallery uri for AI review
    fun updatePickedGalleryUri(uri: String?){
        pickedGalleryUri = uri
    }

    //Toggle authentication state
    fun toggleAuth(){
        isLoggedIn = !isLoggedIn
    }

    //Navigate to a specific tab
    fun navigateTo(screen: Screen) {
        currentScreen = screen
    }

    //Open the popup for a specific car spot
    fun openSpotDetail(spot: CarSpot) {
        activeDetailSpot = spot
    }

    //Close the active car detail popup
    fun closeSpotDetail(){
        activeDetailSpot = null
    }

    // Toggle completion status of a daily task
    fun toggleTaskCompletion(taskId: String) {
        if (!isLoggedIn) return
        tasks = tasks.map { task ->
            if (task.id == taskId) {
                task.copy(isCompleted = !task.isCompleted)
            } else {
                task
            }
        }
    }

    //Update user profile information
    fun updateUserProfile(updated: UserProfile, context: Context? = null){
        if (!isLoggedIn) return

        userProfile = updated
        context?.let { persistUserProfile(it) }
    }

    //Update technical specs for a car spot
    fun updateSpotDetails(spotId: String, newEngine: String, newBody: String, newHp: String, newNote: String) {
        spots = spots.map { spot ->
            if(spot.id == spotId) {
                spot.copy(
                    engineType = newEngine,
                    bodyType = newBody,
                    horsepower = newHp,
                    note = newNote
                )
            } else {
                spot
            }
        }
        if (spotOfTheDay.id == spotId) {
            spotOfTheDay = spotOfTheDay.copy(
                engineType = newEngine,
                bodyType = newBody,
                horsepower = newHp,
                note = newNote
            )
        }

        activeDetailSpot = activeDetailSpot?.copy(
            engineType = newEngine,
            bodyType = newBody,
            horsepower = newHp,
            note = newNote
        )
    }

    // Add a new captured car spot
    fun addNewSpot(spot: CarSpot) {
        if (!isLoggedIn) return

        spots = listOf(spot) + spots
        userProfile = userProfile.copy(
            streakCount = userProfile.streakCount + 1,
            totalSpots = userProfile.totalSpots + 1
        )
    }

    // Update profile avatar image
    fun setProfileAvatar(uri: String, context: Context? = null) {
        if (!isLoggedIn) return

        userProfile = userProfile.copy(avatarUri = uri)
        context?.let { persistUserProfile(it)}
    }
}

