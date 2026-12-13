// Radu Lupu 3130999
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
            tasks = tasks.map { it.copy(isCompleted = false) }

        } else if (currentTime - lastActiveTime > FOURTEEN_DAYS_MS) {
            //Inactive for more than 14 days will disconnect the user and reset all tasks
            isLoggedIn = false
            tasks = tasks.map { it.copy(isCompleted = false) }
            shakeFeedbackMessage = "Session expired due to 14 days of inactivity. Please sign in again."

        } else {
            // Maintain login state if within 14 days
            isLoggedIn = prefs.getBoolean("is_logged_in", false)

            if (isLoggedIn){
                prefs.edit().putLong("last_active_time", currentTime).apply()

            }
        }

        val activeEmail = prefs.getString("active_user_email", "default@exotichunt.com") ?: "default@exotichunt.com"
        loadUserProfileForEmail(context, activeEmail)
    }

    // Load account data isolated per user email
    private fun loadUserProfileForEmail(context: Context, email: String) {
        val cleanEmail = email.trim().lowercase()
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)

        val savedName = prefs.getString("user_acc_${cleanEmail}_name", null)
        val savedAge = prefs.getInt("user_acc_${cleanEmail}_age", -1)
        val savedCountry = prefs.getString("user_acc_${cleanEmail}_country", null)
        val savedCity = prefs.getString("user_acc_${cleanEmail}_city", null)
        val savedAvatar = prefs.getString("user_acc_${cleanEmail}_avatar", null)
        val savedFavCar = prefs.getString("user_acc_${cleanEmail}_favorite_car", null)
        val savedStreak = prefs.getInt("user_acc_${cleanEmail}_streak", 1)
        val savedTotalSpots = prefs.getInt("user_acc_${cleanEmail}_total_spots", 0)
        val savedTasksCompleted = prefs.getInt("user_acc_${cleanEmail}_tasks_completed", 0)

        if (savedName != null){
            userProfile = UserProfile(
                name = savedName,
                email = email,
                age = if (savedAge != -1) savedAge else 24,
                country = savedCountry ?: "Ireland",
                city = savedCity ?: "Dublin",
                streakCount = savedStreak,
                totalSpots = savedTotalSpots,
                tasksCompleted = savedTasksCompleted,
                favoriteCarSpotId = savedFavCar ?: "lambo_huracan",
                avatarUri = savedAvatar

            )
        } else{
            userProfile = UserProfile(
                name = if (email.contains("@")) email.substringBefore("@") else "Hunter",
                email = email,
                age = 24,
                country = "Ireland",
                city = "Dublin",
                streakCount = 1,
                totalSpots = 0,
                tasksCompleted = 0

            )

        }

        // Restore task completion progress for active user
        tasks = tasks.map { task ->
            val isComp = if (isLoggedIn) prefs.getBoolean("task_comp_${cleanEmail}_${task.id}", false) else false
            task.copy(isCompleted = isComp)

        }

        // Restore custom added car spots for active user
        val savedSpotsCount = prefs.getInt("custom_spots_${cleanEmail}_count", 0)
        val restoredSpots = mutableListOf<CarSpot>()
        for (i in 0 until savedSpotsCount){
            val id = prefs.getString("spot_${cleanEmail}_${i}_id", null) ?: continue
            val brand = prefs.getString("spot_${cleanEmail}_${i}_brand", "Custom") ?: "Custom"
            val model = prefs.getString("spot_${cleanEmail}_${i}_model", "Vehicle") ?: "Vehicle"
            val rarityName = prefs.getString("spot_${cleanEmail}_${i}_rarity", "EXOTIC") ?: "EXOTIC"
            val location = prefs.getString("spot_${cleanEmail}_${i}_location", "Dublin, Ireland") ?: "Dublin, Ireland"
            val timestamp = prefs.getString("spot_${cleanEmail}_${i}_time", "Just now") ?: "Just now"
            val weatherDesc = prefs.getString("spot_${cleanEmail}_${i}_weather", "Clear · 18°C") ?: "Clear · 18°C"
            val imageUriStr = prefs.getString("spot_${cleanEmail}_${i}_uri", null)
            val engine = prefs.getString("spot_${cleanEmail}_${i}_engine", "V8") ?: "V8"
            val body = prefs.getString("spot_${cleanEmail}_${i}_body", "Coupe") ?: "Coupe"
            val hp = prefs.getString("spot_${cleanEmail}_${i}_hp", "600 HP") ?: "600 HP"
            val note = prefs.getString("spot_${cleanEmail}_${i}_note", "Saved in personal Dublin collection.") ?: "Saved in personal Dublin collection."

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

        val isExoticHuntStaff = cleanEmail.endsWith("@exotichunt.com", ignoreCase = true)
        spots = if (restoredSpots.isNotEmpty()){
            if (isExoticHuntStaff) restoredSpots + SampleData.latestCaptures else restoredSpots
        } else {
            if (isExoticHuntStaff) SampleData.latestCaptures else emptyList()
        }
    }

    //user profile details to SharedPreferences
    fun persistUserProfile(context: Context){
        val cleanEmail = userProfile.email.trim().lowercase()
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_logged_in", isLoggedIn)
            .putString("active_user_email", cleanEmail)
            .putLong("last_active_time", System.currentTimeMillis())
            .putString("user_acc_${cleanEmail}_name", userProfile.name)
            .putString("user_acc_${cleanEmail}_email", userProfile.email)
            .putInt("user_acc_${cleanEmail}_age", userProfile.age)
            .putString("user_acc_${cleanEmail}_country", userProfile.country)
            .putString("user_acc_${cleanEmail}_city", userProfile.city)
            .putString("user_acc_${cleanEmail}_avatar", userProfile.avatarUri)
            .putString("user_acc_${cleanEmail}_favorite_car", userProfile.favoriteCarSpotId)
            .putInt("user_acc_${cleanEmail}_streak", userProfile.streakCount)
            .putInt("user_acc_${cleanEmail}_total_spots", userProfile.totalSpots)
            .putInt("user_acc_${cleanEmail}_tasks_completed", userProfile.tasksCompleted)
            .apply()

    }

    //daily task completion state
    private fun persistTaskState(context: Context){
        val cleanEmail = userProfile.email.trim().lowercase()
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val editor = prefs.edit()

        tasks.forEach { task ->
            editor.putBoolean("task_comp_${cleanEmail}_${task.id}", task.isCompleted)
        }

        editor.apply()

    }

    //custom added car spots and spec updates
    fun persistSpots(context: Context){
        val cleanEmail = userProfile.email.trim().lowercase()
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val customSpots = spots.filter { !it.id.startsWith("porsche_") && !it.id.startsWith("lambo_") && !it.id.startsWith("mclaren_") && !it.id.startsWith("ferrari_") && !it.id.startsWith("bmw_") }
        val editor = prefs.edit()
        editor.putInt("custom_spots_${cleanEmail}_count", customSpots.size)
        customSpots.forEachIndexed { i, spot ->
            editor.putString("spot_${cleanEmail}_${i}_id", spot.id)
            editor.putString("spot_${cleanEmail}_${i}_brand", spot.brand)
            editor.putString("spot_${cleanEmail}_${i}_model", spot.model)
            editor.putString("spot_${cleanEmail}_${i}_rarity", spot.rarity.name)
            editor.putString("spot_${cleanEmail}_${i}_location", spot.location)
            editor.putString("spot_${cleanEmail}_${i}_time", spot.timestamp)
            editor.putString("spot_${cleanEmail}_${i}_weather", spot.weatherDescription)
            editor.putString("spot_${cleanEmail}_${i}_uri", spot.imageUri)
            editor.putString("spot_${cleanEmail}_${i}_engine", spot.engineType)
            editor.putString("spot_${cleanEmail}_${i}_body", spot.bodyType)
            editor.putString("spot_${cleanEmail}_${i}_hp", spot.horsepower)
            editor.putString("spot_${cleanEmail}_${i}_note", spot.note)

        }

        // Spec edits for default spots
        spots.filter { it.id.startsWith("porsche_") || it.id.startsWith("lambo_") || it.id.startsWith("mclaren_") || it.id.startsWith("ferrari_") || it.id.startsWith("bmw_") }.forEach { spot ->
            editor.putString("spec_${spot.id}_engine", spot.engineType)
            editor.putString("spec_${spot.id}_body", spot.bodyType)
            editor.putString("spec_${spot.id}_hp", spot.horsepower)
            editor.putString("spec_${spot.id}_note", spot.note)

        }

        editor.apply()
    }

    // Simulate 14 day inactivity timeout for testing
    fun simulateInactivityTimeout(context: Context) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val fifteenDaysAgo = System.currentTimeMillis() - (15 * 24 * 60 * 60 * 1000L)
        prefs.edit().putLong("last_active_time", fifteenDaysAgo).putBoolean("is_logged_in", false).apply()

        isLoggedIn = false
        // Reset active daily task progress to 0/3 while keeping lifetime total tasks count
        tasks = tasks.map { it.copy(isCompleted = false) }
        shakeFeedbackMessage = "Simulated 14 day inactivity timeout. Session expired!"
    }

    // Sign in existing user account with email and name validation
    fun loginUser(email: String, name: String, context: Context? = null): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()
        val prefs = context?.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)

        val isRegistered = prefs?.getBoolean("user_reg_${cleanEmail}", false) ?: false
        val isDefaultUser = cleanEmail == "alex.bimbim@exotichunt.com" || cleanEmail == "default@exotichunt.com"

        if (!isRegistered && !isDefaultUser) {
            shakeFeedbackMessage = "❌ No account found for $cleanEmail. Please register first!"

            return false
        }

        val savedName = prefs?.getString("user_acc_${cleanEmail}_name", cleanName) ?: cleanName
        if (!savedName.equals(cleanName, ignoreCase = true) && !isDefaultUser) {
            shakeFeedbackMessage = "❌ Incorrect name for this email address. Please check your credentials!"
            return false
        }

        isLoggedIn = true

        context?.let { loadUserProfileForEmail(it, cleanEmail) }
        context?.let { persistUserProfile(it) }

        shakeFeedbackMessage = "✓ Welcome back, ${userProfile.name}!"

        return true

    }

    // Register a new user account with isolated user data
    fun registerUser(name: String, email: String, age: Int, country: String, city: String, context: Context? = null): Boolean {
        val cleanEmail = email.trim().lowercase()
        val prefs = context?.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val isRegistered = prefs?.getBoolean("user_reg_${cleanEmail}", false) ?: false

        if (isRegistered && cleanEmail != "alex.bimbim@exotichunt.com") {
            shakeFeedbackMessage = "❌ An account with this email already exists. Please sign in instead!"
            return false
        }

        isLoggedIn = true
        val isExoticHuntStaff = cleanEmail.endsWith("@exotichunt.com", ignoreCase = true)

        userProfile = UserProfile(
            name = name,
            email = email,
            age = age,
            country = country,
            city = city,
            streakCount = 0,
            totalSpots = 0,
            tasksCompleted = 0

        )

        // New incompleted tasks for new registered user
        tasks = SampleData.sampleTasks.map { task -> task.copy(isCompleted = false) }

        //External users start with an empty album; @exotichunt.com (admin) accounts get the 5 demo cars
        spots = if (isExoticHuntStaff) SampleData.latestCaptures else emptyList()

        context?.let {
            prefs?.edit()
                ?.putBoolean("user_reg_${cleanEmail}", true)
                ?.putString("user_acc_${cleanEmail}_name", name)
                ?.putString("user_acc_${cleanEmail}_email", email)
                ?.putInt("user_acc_${cleanEmail}_age", age)
                ?.putString("user_acc_${cleanEmail}_country", country)
                ?.putString("user_acc_${cleanEmail}_city", city)
                ?.putInt("user_acc_${cleanEmail}_tasks_completed", 0)
                ?.apply()

            persistUserProfile(it)
            persistTaskState(it)
            persistSpots(it)
        }

        shakeFeedbackMessage = "✓ Account registered successfully for $name!"
        return true
    }

    // Sign out user account
    fun logoutUser(context: Context? = null) {
        isLoggedIn = false
        userProfile = SampleData.defaultProfile
        tasks = tasks.map { it.copy(isCompleted = false) }
        context?.let {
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
    fun onPhoneShakeDetected(){

        shakeCount++

        val pool = (spots + SampleData.latestCaptures).distinctBy { it.id }
        if (pool.isNotEmpty()) {
            val randomSpot = pool.filter { it.id != spotOfTheDay.id }.randomOrNull() ?: pool.random()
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
        if (!isLoggedIn) {
            tasks = tasks.map { it.copy(isCompleted = false) }
        }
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
        val currentCompCount = tasks.count { it.isCompleted }

        tasks = tasks.map { task ->
            if (task.id == taskId){
                task.copy(isCompleted = !task.isCompleted)
            } else {
                task
            }
        }
        val newCompCount = tasks.count { it.isCompleted }
        userProfile = userProfile.copy(tasksCompleted = userProfile.tasksCompleted + (newCompCount - currentCompCount))

        context?.let {
            persistTaskState(it)
            persistUserProfile(it)

        }
    }

    // Update user profile information and update spotter name across all spots
    fun updateUserProfile(updated: UserProfile, context: Context? = null) {
        if (!isLoggedIn) return

        val oldName = userProfile.name
        userProfile = updated

        if (oldName != updated.name) {
            spots = spots.map { spot ->
                if (spot.spotterName == oldName) {
                    spot.copy(
                        spotterName = updated.name,
                        spotterInitials = if (updated.name.length >= 2) updated.name.substring(0, 2).uppercase() else "AC"
                    )
                } else {
                    spot
                }
            }
        }

        context?.let {
            persistUserProfile(it)
            persistSpots(it)
        }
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
            totalSpots = userProfile.totalSpots + 1
        )

        context?.let {
            persistSpots(it)
            persistUserProfile(it)
            persistGlobalCommunitySpot(it, updatedSpot)
        }
    }

    private fun persistGlobalCommunitySpot(context: Context, spot: CarSpot) {
        val prefs = context.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
        val count = prefs.getInt("global_community_spots_count", 0)
        val editor = prefs.edit()
        editor.putInt("global_community_spots_count", count + 1)
        editor.putString("global_spot_${count}_id", spot.id)
        editor.putString("global_spot_${count}_brand", spot.brand)
        editor.putString("global_spot_${count}_model", spot.model)
        editor.putString("global_spot_${count}_rarity", spot.rarity.name)
        editor.putString("global_spot_${count}_location", spot.location)
        editor.putString("global_spot_${count}_time", spot.timestamp)
        editor.putString("global_spot_${count}_weather", spot.weatherDescription)
        editor.putString("global_spot_${count}_uri", spot.imageUri)
        editor.putString("global_spot_${count}_spotter", spot.spotterName)
        editor.apply()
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

    // Delete current user account and data permanently
    fun deleteUserAccount(context: Context? = null) {
        val cleanEmail = userProfile.email.trim().lowercase()
        isLoggedIn = false
        userProfile = SampleData.defaultProfile
        tasks = tasks.map { it.copy(isCompleted = false) }
        spots = SampleData.latestCaptures

        context?.let {
            val prefs = it.getSharedPreferences("ExoticHuntPrefs", Context.MODE_PRIVATE)
            prefs.edit()
                .remove("user_reg_${cleanEmail}")
                .remove("user_acc_${cleanEmail}_name")
                .remove("user_acc_${cleanEmail}_email")
                .remove("user_acc_${cleanEmail}_age")
                .remove("user_acc_${cleanEmail}_country")
                .remove("user_acc_${cleanEmail}_city")
                .remove("user_acc_${cleanEmail}_avatar")
                .remove("user_acc_${cleanEmail}_favorite_car")
                .remove("user_acc_${cleanEmail}_streak")
                .remove("user_acc_${cleanEmail}_total_spots")
                .remove("user_acc_${cleanEmail}_tasks_completed")
                .putBoolean("is_logged_in", false)
                .apply()
        }
        shakeFeedbackMessage = "🗑️ Account deleted successfully."
    }
}
