//Radu Lupu 3130999
package com.griffith.androidproject3130999.data

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.io.FileOutputStream

//State manager for the app
object AppRepository {

    //Check if user is logged in ( default false on new device until signed in)
    var isLoggedIn by mutableStateOf(false)
        private set

    //Current User Profile
    var userProfile by mutableStateOf(SampleData.defaultProfile)
        private set

    //Active Navigation Screen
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

    //Currently selected car spot for the detail popup
    var activeDetailSpot by mutableStateOf<CarSpot?>(null)
        private set

    //Picked gallery image URI for AI Review Screen
    var pickedGalleryUri by mutableStateOf<String?>(null)
        private set

    //Selected car spot on the Map page
    var selectedMapSpot by mutableStateOf<CarSpot?>(null)
        private set

    //Light sensor reading (in Lux units)
    var currentLux by mutableStateOf(300f)
        private set

    // Night spotting mode (lux < 40 lux)
    val isNightMode: Boolean
        get() = currentLux < 40f

    // Total phone shake triggers count
    var shakeCount by mutableStateOf(0)
        private set

    // Shake notification banner
    var shakeFeedbackMessage by mutableStateOf<String?>(null)
        private set

    //14 days in milliseconds (14 days * 24h * 60m * 60s * 1000ms)
    private const val FOURTEEN_DAYS_MS = 14 * 24 * 60 * 60 * 1000L

    // Copies a temporary gallery URI into a permanent local app picture file
    fun copyUriToLocalFile(context: Context, uriString: String?): String? {
        if (uriString.isNullOrEmpty()) return null
        if (uriString.startsWith("file://")) return uriString
        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val filesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            val localFile = File(filesDir, "imported_${System.currentTimeMillis()}.png")
            val outputStream = FileOutputStream(localFile)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.flush()
            outputStream.close()
            Uri.fromFile(localFile).toString()
        } catch (_: Exception) {
            uriString
        }

    }

    //Loading user profile details, custom spots, tasks, and 14-day inactivity session timeout
    fun loadPersistedData(context: Context){
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)

        // 14-Day Inactivity Session Expiration Check
        val lastActiveTime = prefs.getLong("last_active_time", -1L)
        val currentTime = System.currentTimeMillis()

        if (lastActiveTime == -1L){
            // First time running the app, the user starts disconnected
            isLoggedIn = false

        } else if(currentTime-lastActiveTime > FOURTEEN_DAYS_MS){
            //Inactive for more than 14 days will disconnect the user from their account
            isLoggedIn = false
            shakeFeedbackMessage = "🔒 Session expired due to 14 days of inactivity. Please sign in again."

        } else{
            //If the user connects to an account it will stay logged in
            isLoggedIn = prefs.getBoolean("is_logged_in", true)
            prefs.edit().putLong("last_active_time", currentTime).apply()

        }

        val savedName = prefs.getString("user_name", null)
        val savedEmail = prefs.getString("user_email", null)
        val savedAge = prefs.getInt("user_age", -1)
        val savedCountry = prefs.getString("user_country", null)
        val savedCity = prefs.getString("user_city", null)
        val savedAvatar = prefs.getString("user_avatar", null)
        val savedFavCar = prefs.getString("user_favorite_car", null)

        if(savedName != null || savedAvatar != null){
            userProfile = userProfile.copy(
                name = savedName ?: userProfile.name,
                email = savedEmail ?: userProfile.email,
                age = if (savedAge != -1) savedAge else userProfile.age,
                country = savedCountry ?: userProfile.country,
                city = savedCity ?: userProfile.city,
                avatarUri = savedAvatar ?: userProfile.avatarUri,
                favoriteCarSpotId = savedFavCar ?: userProfile.favoriteCarSpotId

            )
        }

        //restore task completion progress
        tasks = tasks.map { task ->
            val isComp = prefs.getBoolean("task_comp_${task.id}", task.isCompleted)
            task.copy(isCompleted = isComp)

        }

        // Restore custom added car spots
        val savedSpotsCount = prefs.getInt("custom_spots_count", 0)
        val restoredSpots = mutableListOf<CarSpot>()
        for (i in 0 until savedSpotsCount) {
            val id = prefs.getString("spot_${i}_id", null) ?: continue
            val brand = prefs.getString("spot_${i}_brand", "Custom") ?: "Custom"
            val model = prefs.getString("spot_${i}_model", "Vehicle") ?: "Vehicle"
            val rarityName = prefs.getString("spot_${i}_rarity", "EXOTIC") ?: "EXOTIC"
            val location = prefs.getString("spot_${i}_location", "Dublin, Ireland") ?: "Dublin, Ireland"
            val timestamp = prefs.getString("spot_${i}_time", "Just now") ?: "Just now"
            val weatherDesc = prefs.getString("spot_${i}_weather", "Clear · 18°C") ?: "Clear · 18°C"
            val imageUriStr = prefs.getString("spot_${i}_uri", null)
            val engine = prefs.getString("spot_${i}_engine", "V8") ?: "V8"
            val body = prefs.getString("spot_${i}_body", "Coupe") ?: "Coupe"
            val hp = prefs.getString("spot_${i}_hp", "600 HP") ?: "600 HP"
            val note = prefs.getString("spot_${i}_note", "Saved in personal Dublin collection.") ?: "Saved in personal Dublin collection."

            val rarityEnum = try { CarRarity.valueOf(rarityName) } catch (_: Exception) { CarRarity.EXOTIC }

            restoredSpots.add(
                CarSpot(
                    id = id,
                    brand = brand,
                    model = model,
                    trim = "Performance",
                    rarity = rarityEnum,
                    location = location,
                    timestamp = timestamp,
                    weatherDescription = weatherDesc,
                    spotterName = userProfile.name,
                    spotterInitials = if (userProfile.name.length >= 2) userProfile.name.substring(0, 2).uppercase() else "AC",
                    note = note,
                    engineType = engine,
                    bodyType = body,
                    horsepower = hp,
                    imageUri = imageUriStr

                )
            )
        }

        // Apply spec overrides for default spots
        val baseSpots = SampleData.latestCaptures.map { spot ->
            val engine = prefs.getString("spec_${spot.id}_engine", spot.engineType) ?: spot.engineType
            val body = prefs.getString("spec_${spot.id}_body", spot.bodyType) ?: spot.bodyType
            val hp = prefs.getString("spec_${spot.id}_hp", spot.horsepower) ?: spot.horsepower
            val note = prefs.getString("spec_${spot.id}_note", spot.note) ?: spot.note
            spot.copy(engineType = engine, bodyType = body, horsepower = hp, note = note)
        }

        spots = restoredSpots + baseSpots
    }

    // user profile details to SharedPreferences
    fun persistUserProfile(context: Context) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_logged_in", isLoggedIn)
            .putLong("last_active_time", System.currentTimeMillis())
            .putString("user_name", userProfile.name)
            .putString("user_email", userProfile.email)
            .putInt("user_age", userProfile.age)
            .putString("user_country", userProfile.country)
            .putString("user_city", userProfile.city)
            .putString("user_avatar", userProfile.avatarUri)
            .putString("user_favorite_car", userProfile.favoriteCarSpotId)
            .apply()

    }

    // daily task completion state
    private fun persistTaskState(context: Context) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        tasks.forEach { task ->
            editor.putBoolean("task_comp_${task.id}", task.isCompleted)
        }
        editor.apply()

    }

    // custom added car spots and spec updates
    fun persistSpots(context: Context) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val customSpots = spots.filter { !it.id.startsWith("porsche_") && !it.id.startsWith("lambo_") && !it.id.startsWith("mclaren_") && !it.id.startsWith("ferrari_") && !it.id.startsWith("bmw_") }
        val editor = prefs.edit()
        editor.putInt("custom_spots_count", customSpots.size)
        customSpots.forEachIndexed { i, spot ->
            editor.putString("spot_${i}_id", spot.id)
            editor.putString("spot_${i}_brand", spot.brand)
            editor.putString("spot_${i}_model", spot.model)
            editor.putString("spot_${i}_rarity", spot.rarity.name)
            editor.putString("spot_${i}_location", spot.location)
            editor.putString("spot_${i}_time", spot.timestamp)
            editor.putString("spot_${i}_weather", spot.weatherDescription)
            editor.putString("spot_${i}_uri", spot.imageUri)
            editor.putString("spot_${i}_engine", spot.engineType)
            editor.putString("spot_${i}_body", spot.bodyType)
            editor.putString("spot_${i}_hp", spot.horsepower)
            editor.putString("spot_${i}_note", spot.note)
        }

        // spec edits for default spots
        spots.filter { it.id.startsWith("porsche_") || it.id.startsWith("lambo_") || it.id.startsWith("mclaren_") || it.id.startsWith("ferrari_") || it.id.startsWith("bmw_") }.forEach { spot ->
            editor.putString("spec_${spot.id}_engine", spot.engineType)
            editor.putString("spec_${spot.id}_body", spot.bodyType)
            editor.putString("spec_${spot.id}_hp", spot.horsepower)
            editor.putString("spec_${spot.id}_note", spot.note)
        }

        editor.apply()
    }

    //This will simulate a 14 day inactivity timeout for testing
    fun simulateInactivityTimeout(context: Context){

        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val fifteenDaysAgo = System.currentTimeMillis() - (15*24*60*60 * 1000L)
        prefs.edit().putLong("last_active_time", fifteenDaysAgo).putBoolean("is_logged_in", false).apply()

        isLoggedIn = false
        shakeFeedbackMessage = "Simulated 14 day inactivity timeout. Session expired!"

    }

    // Sign in existing user account with account validation
    fun loginUser(email: String, name: String = "Hunter", context: Context? = null): Boolean {
        val cleanEmail = email.trim()
        val prefs = context?.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)

        val isRegistered = prefs?.getBoolean("user_reg_${cleanEmail.lowercase()}", false) ?: false
        val isDefaultUser = cleanEmail.equals("alex.bimbim@exotichunt.com", ignoreCase = true) || cleanEmail.equals("default@exotichunt.com", ignoreCase = true)

        if (!isRegistered && !isDefaultUser){
            shakeFeedbackMessage = "❌ No account found for $cleanEmail. Please register first!"

            return false

        }

        val savedName = prefs?.getString("user_acc_${cleanEmail.lowercase()}_name", name) ?: name
        val savedAge = prefs?.getInt("user_acc_${cleanEmail.lowercase()}_age", 24) ?: 24
        val savedCountry = prefs?.getString("user_acc_${cleanEmail.lowercase()}_country", "Ireland") ?: "Ireland"
        val savedCity = prefs?.getString("user_acc_${cleanEmail.lowercase()}_city", "Dublin") ?: "Dublin"

        isLoggedIn = true
        userProfile = UserProfile(
            name = savedName,
            email = cleanEmail,
            age = savedAge,
            country = savedCountry,
            city = savedCity

        )

        context?.let { persistUserProfile(it) }
        shakeFeedbackMessage = "✓ Welcome back, $savedName!"

        return true

    }

    //Register a new user account
    fun registerUser(name: String, email: String, age: Int, country: String, city: String, context: Context? = null) {
        val cleanEmail = email.trim()
        isLoggedIn = true
        userProfile = UserProfile(
            name = name,
            email = cleanEmail,
            age = age,
            country = country,
            city = city,
            streakCount = 1,
            totalSpots = 0,
            tasksCompleted = 0
        )

        // Clear spots for new registered account so they start with their own clean album
        spots = emptyList()

        context?.let {
            val prefs = it.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean("user_reg_${cleanEmail.lowercase()}", true)
                .putString("user_acc_${cleanEmail.lowercase()}_name", name)
                .putString("user_acc_${cleanEmail.lowercase()}_email", cleanEmail)
                .putInt("user_acc_${cleanEmail.lowercase()}_age", age)
                .putString("user_acc_${cleanEmail.lowercase()}_country", country)
                .putString("user_acc_${cleanEmail.lowercase()}_city", city)
                .apply()

            persistUserProfile(it)
        }

        shakeFeedbackMessage = "✓ Account registered successfully for $name!"
    }

    //Sign out user account
    fun logoutUser(context: Context? = null){
        isLoggedIn = false
        context?.let{
            val prefs = it.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("is_logged_in", false).apply()

        }

    }

    // Updating light sensor value and weather status
    fun updateLightSensor(lux: Float) {
        currentLux = lux
        if (lux < 40f) {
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

    // Updating temperature sensor reading
    fun updateTemperatureSensor(tempC: Float) {
        weather = weather.copy(tempC = tempC.toInt())
    }

    // Shake event (refreshes Spot of the Day)
    fun onPhoneShakeDetected() {
        shakeCount++

        if(spots.isNotEmpty()) {
            val randomSpot = spots.filter { it.id != spotOfTheDay.id }.randomOrNull() ?: spots.random()
            spotOfTheDay = randomSpot
            shakeFeedbackMessage = "👋 Shake Motion Detected! Refreshed Spot of the Day & Daily Tasks"

        }

        //Tasks generation based on weather and more car brands
        tasks = if (isNightMode){
            listOf(
                DailyTask("task_1", "McLaren 720S", "Capture headlamp glow in light Dublin rain", false, "McLaren"),
                DailyTask("task_2", "Aston Martin DBS", "Find a supercar reflected on a wet street", false, "Aston Martin"),
                DailyTask("task_3", "Audi RS6", "Spot wet street reflections near Docklands", false, "Audi")
            )
        } else {
            listOf(
                DailyTask("task_1", "Bugatti Chiron", "Capture a hypercar under clear Dublin sky", false, "Bugatti"),
                DailyTask("task_2", "Lexus LFA", "Spot V10 engine sound reflection near Grafton St", false, "Lexus"),
                DailyTask("task_3", "Mercedes-AMG GT", "Capture a coupe contrasting overcast sky", false, "Mercedes")
            )

        }
    }

    // Dismiss shake notification banner
    fun dismissShakeFeedback() {
        shakeFeedbackMessage = null
    }

    // Select a car spot on the Map screen
    fun selectMapSpot(spot: CarSpot?) {
        selectedMapSpot = spot
    }

    // Gallery URI for AI review
    fun updatePickedGalleryUri(uri: String?) {
        pickedGalleryUri = uri
    }

    //toggle authentication state
    fun toggleAuth() {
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

    // Close the active car detail popup
    fun closeSpotDetail() {
        activeDetailSpot = null
    }

    // Delete a car spot from the collection
    fun deleteSpot(spotId: String, context: Context? = null) {
        spots = spots.filter { it.id != spotId }
        if (activeDetailSpot?.id == spotId) {
            activeDetailSpot = null
        }
        if (selectedMapSpot?.id == spotId) {
            selectedMapSpot = null
        }
        context?.let { persistSpots(it) }
    }

    // Toggle completion status of a daily task
    fun toggleTaskCompletion(taskId: String, context: Context? = null) {
        if (!isLoggedIn) return
        tasks = tasks.map { task ->
            if (task.id == taskId) {
                task.copy(isCompleted = !task.isCompleted)
            } else {
                task
            }
        }
        context?.let { persistTaskState(it) }
    }

    // Update user profile information
    fun updateUserProfile(updated: UserProfile, context: Context? = null) {
        if (!isLoggedIn) return

        userProfile = updated
        context?.let { persistUserProfile(it) }
    }

    // Update technical specs for a car spot
    fun updateSpotDetails(spotId: String, newEngine: String, newBody: String, newHp: String, newNote: String, context: Context? = null) {
        spots = spots.map { spot ->
            if (spot.id == spotId) {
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

        context?.let { persistSpots(it) }
    }

    // Add a new captured car spot
    fun addNewSpot(spot: CarSpot, context: Context? = null) {
        if (!isLoggedIn) return

        val permanentUri = if (context != null && !spot.imageUri.isNullOrEmpty()) {
            copyUriToLocalFile(context, spot.imageUri) ?: spot.imageUri
        } else {
            spot.imageUri
        }

        val updatedSpot = spot.copy(imageUri = permanentUri)

        spots = listOf(updatedSpot) + spots
        userProfile = userProfile.copy(
            streakCount = userProfile.streakCount + 1,
            totalSpots = userProfile.totalSpots + 1
        )

        context?.let{
            persistSpots(it)
            persistUserProfile(it)

        }
    }

    // Update profile avatar image
    fun setProfileAvatar(uri: String, context: Context? = null) {
        if (!isLoggedIn) return

        val permanentUri = if (context != null) {
            copyUriToLocalFile(context, uri) ?: uri
        } else {
            uri
        }

        userProfile = userProfile.copy(avatarUri = permanentUri)
        context?.let { persistUserProfile(it) }

    }
}
