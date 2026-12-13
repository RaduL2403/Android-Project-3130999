// Radu Lupu 3130999
package com.griffith.androidproject3130999.data

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.griffith.androidproject3130999.db.AppDatabase
import com.griffith.androidproject3130999.db.entities.CarSpotEntity
import com.griffith.androidproject3130999.db.entities.TaskEntity
import com.griffith.androidproject3130999.db.entities.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

//State manager for the app
object AppRepository {

    private val dbScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Active UserEntity primary key in SQLite
    private var currentUserId: String? = null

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

    // Convert SQLite UserEntity to UI UserProfile
    private fun UserEntity.toUserProfile(): UserProfile {
        return UserProfile(
            name = name,
            email = email,
            age = age,
            country = country,
            city = city,
            streakCount = streakCount,
            totalSpots = totalSpots,
            tasksCompleted = tasksCompleted,
            favoriteCarSpotId = favoriteCarSpotId,
            avatarUri = avatarUri
        )
    }

    // Convert UI UserProfile to SQLite UserEntity
    private fun UserProfile.toUserEntity(id: String, lastActiveTimestamp: Long = System.currentTimeMillis()): UserEntity {
        return UserEntity(
            id = id,
            name = name,
            email = email,
            age = age,
            country = country,
            city = city,
            streakCount = streakCount,
            totalSpots = totalSpots,
            tasksCompleted = tasksCompleted,
            favoriteCarSpotId = favoriteCarSpotId,
            avatarUri = avatarUri,
            lastActiveTimestamp = lastActiveTimestamp
        )
    }

    // Convert SQLite CarSpotEntity to UI CarSpot
    private fun CarSpotEntity.toCarSpot(): CarSpot {
        val rarityEnum = try { CarRarity.valueOf(rarityName) } catch (_: Exception) { CarRarity.EXOTIC }
        return CarSpot(
            id = id,
            brand = brand,
            model = model,
            trim = trim,
            rarity = rarityEnum,
            location = location,
            timestamp = timestamp,
            weatherDescription = weatherDescription,
            spotterName = spotterName,
            spotterInitials = spotterInitials,
            note = note,
            engineType = engineType,
            bodyType = bodyType,
            horsepower = horsepower,
            topSpeed = topSpeed,
            year = year,
            latitude = latitude,
            longitude = longitude,
            imageResId = imageResId,
            imageUri = imageUri
        )
    }

    // Convert UI CarSpot to SQLite CarSpotEntity
    private fun CarSpot.toCarSpotEntity(userId: String): CarSpotEntity {
        return CarSpotEntity(
            id = id,
            userId = userId,
            brand = brand,
            model = model,
            trim = trim,
            rarityName = rarity.name,
            location = location,
            timestamp = timestamp,
            weatherDescription = weatherDescription,
            spotterName = spotterName,
            spotterInitials = spotterInitials,
            note = note,
            engineType = engineType,
            bodyType = bodyType,
            horsepower = horsepower,
            topSpeed = topSpeed,
            year = year,
            latitude = latitude,
            longitude = longitude,
            imageResId = imageResId,
            imageUri = imageUri
        )
    }

    // Convert SQLite TaskEntity to UI DailyTask
    private fun TaskEntity.toDailyTask(): DailyTask {
        return DailyTask(
            id = id,
            title = title,
            description = description,
            isCompleted = isCompleted,
            carMakeHint = carMakeHint
        )
    }

    // Convert UI DailyTask to SQLite TaskEntity
    private fun DailyTask.toTaskEntity(userId: String): TaskEntity {
        return TaskEntity(
            id = id,
            userId = userId,
            title = title,
            description = description,
            isCompleted = isCompleted,
            carMakeHint = carMakeHint
        )
    }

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

    //Loading user profile details, custom spots, tasks, and 14-day inactivity session timeout from SQLite
    fun loadPersistedData(context: Context){
        dbScope.launch {
            val db = AppDatabase.getInstance(context)
            val recentUser = db.userDao().getMostRecentUser()
            val currentTime = System.currentTimeMillis()

            if (recentUser == null || recentUser.lastActiveTimestamp <= 0L){
                // First time running the app or signed out, the user starts disconnected
                withContext(Dispatchers.Main) {
                    currentUserId = null
                    isLoggedIn = false
                    tasks = tasks.map { it.copy(isCompleted = false) }
                }

            } else if (currentTime - recentUser.lastActiveTimestamp > FOURTEEN_DAYS_MS) {
                //Inactive for more than 14 days will disconnect the user and reset all tasks
                db.userDao().updateUser(recentUser.copy(lastActiveTimestamp = 0L))
                withContext(Dispatchers.Main) {
                    currentUserId = null
                    isLoggedIn = false
                    tasks = tasks.map { it.copy(isCompleted = false) }
                    shakeFeedbackMessage = "Session expired due to 14 days of inactivity. Please sign in again."
                }

            } else {
                // Maintain login state if within 14 days
                val refreshedUser = recentUser.copy(lastActiveTimestamp = currentTime)
                db.userDao().updateUser(refreshedUser)

                val savedTasks = db.taskDao().getTasksForUser(refreshedUser.id)
                val restoredTasks = if (savedTasks.isNotEmpty()){
                    savedTasks.map { it.toDailyTask() }
                } else {
                    val defaults = SampleData.sampleTasks.map { it.copy(isCompleted = false) }
                    db.taskDao().insertTasks(defaults.map { it.toTaskEntity(refreshedUser.id) })
                    defaults
                }

                val savedSpots = db.carSpotDao().getSpotsForUser(refreshedUser.id)
                val isExoticHuntStaff = refreshedUser.email.trim().endsWith("@exotichunt.com", ignoreCase = true)
                val restoredSpots = if (savedSpots.isNotEmpty()){
                    savedSpots.map { it.toCarSpot() }
                } else {
                    if (isExoticHuntStaff) SampleData.latestCaptures else emptyList()
                }

                withContext(Dispatchers.Main) {
                    currentUserId = refreshedUser.id
                    isLoggedIn = true
                    userProfile = refreshedUser.toUserProfile()
                    tasks = restoredTasks
                    spots = restoredSpots
                }
            }
        }
    }

    //user profile details to SQLite
    fun persistUserProfile(context: Context){
        val uid = currentUserId ?: return
        val entity = userProfile.toUserEntity(
            id = uid,
            lastActiveTimestamp = if (isLoggedIn) System.currentTimeMillis() else 0L
        )
        dbScope.launch {
            AppDatabase.getInstance(context).userDao().updateUser(entity)
        }

    }

    //daily task completion state to SQLite
    private fun persistTaskState(context: Context){
        val uid = currentUserId ?: return
        val taskEntities = tasks.map { it.toTaskEntity(uid) }
        dbScope.launch {
            AppDatabase.getInstance(context).taskDao().insertTasks(taskEntities)
        }

    }

    //car spots and spec updates to SQLite
    fun persistSpots(context: Context){
        val uid = currentUserId ?: return
        val spotEntities = spots.map { it.toCarSpotEntity(uid) }
        dbScope.launch {
            val dao = AppDatabase.getInstance(context).carSpotDao()
            dao.deleteSpotsForUser(uid)
            if (spotEntities.isNotEmpty()){
                dao.insertAllSpots(spotEntities)
            }
        }
    }

    // Simulate 14 day inactivity timeout for testing
    fun simulateInactivityTimeout(context: Context) {
        val uid = currentUserId
        val fifteenDaysAgo = System.currentTimeMillis() - (15 * 24 * 60 * 60 * 1000L)

        isLoggedIn = false
        currentUserId = null
        // Reset active daily task progress to 0/3 while keeping lifetime total tasks count
        tasks = tasks.map { it.copy(isCompleted = false) }
        shakeFeedbackMessage = "Simulated 14 day inactivity timeout. Session expired!"

        if (uid != null){
            dbScope.launch {
                val dao = AppDatabase.getInstance(context).userDao()
                dao.getUserById(uid)?.let { user ->
                    dao.updateUser(user.copy(lastActiveTimestamp = fifteenDaysAgo))
                }
            }
        }
    }

    // Sign in existing user account with email and name validation from SQLite
    suspend fun loginUser(email: String, name: String, context: Context? = null): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()

        if (cleanEmail.isBlank() || cleanName.isBlank()){
            shakeFeedbackMessage = "❌ Please enter both your name and email address."
            return false
        }
        if (context == null) return false

        return withContext(Dispatchers.IO) {
            val db = AppDatabase.getInstance(context)
            var user = db.userDao().getUserByEmail(cleanEmail)
            val isDefaultUser = cleanEmail == "alex.bimbim@exotichunt.com" || cleanEmail == "default@exotichunt.com"

            if (user == null && isDefaultUser){
                val defaultId = UUID.randomUUID().toString()
                val seededUser = UserEntity(
                    id = defaultId,
                    name = cleanName,
                    email = cleanEmail,
                    lastActiveTimestamp = System.currentTimeMillis()
                )
                db.userDao().insertUser(seededUser)
                db.carSpotDao().insertAllSpots(SampleData.latestCaptures.map { it.toCarSpotEntity(defaultId) })
                db.taskDao().insertTasks(SampleData.sampleTasks.map { it.toTaskEntity(defaultId) })
                user = seededUser
            }

            if (user == null) {
                withContext(Dispatchers.Main) {
                    shakeFeedbackMessage = "❌ No account found for $cleanEmail. Please register first!"
                }
                return@withContext false
            }

            if (!user.name.equals(cleanName, ignoreCase = true) && !isDefaultUser) {
                withContext(Dispatchers.Main) {
                    shakeFeedbackMessage = "❌ Incorrect name for this email address. Please check your credentials!"
                }
                return@withContext false
            }

            val updatedUser = user.copy(lastActiveTimestamp = System.currentTimeMillis())
            db.userDao().updateUser(updatedUser)

            val restoredSpots = db.carSpotDao().getSpotsForUser(updatedUser.id).map { it.toCarSpot() }
            val savedTasks = db.taskDao().getTasksForUser(updatedUser.id).map { it.toDailyTask() }
            val restoredTasks = if (savedTasks.isNotEmpty()){
                savedTasks
            } else {
                val defaults = SampleData.sampleTasks.map { it.copy(isCompleted = false) }
                db.taskDao().insertTasks(defaults.map { it.toTaskEntity(updatedUser.id) })
                defaults
            }

            withContext(Dispatchers.Main) {
                currentUserId = updatedUser.id
                isLoggedIn = true
                userProfile = updatedUser.toUserProfile()
                spots = restoredSpots
                tasks = restoredTasks
                shakeFeedbackMessage = "✓ Welcome back, ${updatedUser.name}!"
            }

            true
        }

    }

    // Register a new user account in SQLite with isolated user data
    suspend fun registerUser(name: String, email: String, age: Int, country: String, city: String, context: Context? = null): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()

        if (cleanName.isBlank() || cleanEmail.isBlank()){
            shakeFeedbackMessage = "❌ Please enter both a valid name and email address."
            return false
        }
        if (context == null) return false

        return withContext(Dispatchers.IO) {
            val db = AppDatabase.getInstance(context)
            val existingUser = db.userDao().getUserByEmail(cleanEmail)

            if (existingUser != null && cleanEmail != "alex.bimbim@exotichunt.com") {
                withContext(Dispatchers.Main) {
                    shakeFeedbackMessage = "❌ An account with this email already exists. Please sign in instead!"
                }
                return@withContext false
            }

            val newUserId = existingUser?.id ?: UUID.randomUUID().toString()
            val isExoticHuntStaff = cleanEmail.endsWith("@exotichunt.com", ignoreCase = true)

            val newUserEntity = UserEntity(
                id = newUserId,
                name = cleanName,
                email = cleanEmail,
                age = age,
                country = country,
                city = city,
                streakCount = 0,
                totalSpots = 0,
                tasksCompleted = 0,
                lastActiveTimestamp = System.currentTimeMillis()
            )
            db.userDao().insertUser(newUserEntity)

            // New incompleted tasks for new registered user
            val initialTasks = SampleData.sampleTasks.map { task -> task.copy(isCompleted = false) }
            db.taskDao().deleteTasksForUser(newUserId)
            db.taskDao().insertTasks(initialTasks.map { it.toTaskEntity(newUserId) })

            //External users start with an empty album; @exotichunt.com (admin) accounts get the 5 demo cars
            val initialSpots = if (isExoticHuntStaff) SampleData.latestCaptures else emptyList()
            db.carSpotDao().deleteSpotsForUser(newUserId)
            if (initialSpots.isNotEmpty()){
                db.carSpotDao().insertAllSpots(initialSpots.map { it.toCarSpotEntity(newUserId) })
            }

            withContext(Dispatchers.Main) {
                currentUserId = newUserId
                isLoggedIn = true
                userProfile = newUserEntity.toUserProfile()
                tasks = initialTasks
                spots = initialSpots
                shakeFeedbackMessage = "✓ Account registered successfully for $cleanName!"
            }

            true
        }
    }

    // Sign out user account
    fun logoutUser(context: Context? = null) {
        val uid = currentUserId
        isLoggedIn = false
        currentUserId = null
        userProfile = SampleData.defaultProfile
        tasks = tasks.map { it.copy(isCompleted = false) }
        spots = SampleData.latestCaptures
        if (context != null && uid != null) {
            dbScope.launch {
                val dao = AppDatabase.getInstance(context).userDao()
                dao.getUserById(uid)?.let { user ->
                    dao.updateUser(user.copy(lastActiveTimestamp = 0L))
                }
            }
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
    fun onPhoneShakeDetected(context: Context? = null){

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

        val uid = currentUserId
        val updatedTasks = tasks
        if (context != null && uid != null){
            dbScope.launch {
                val dao = AppDatabase.getInstance(context).taskDao()
                dao.deleteTasksForUser(uid)
                dao.insertTasks(updatedTasks.map { it.toTaskEntity(uid) })

            }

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
            currentUserId = null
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
        context?.let {
            dbScope.launch {
                AppDatabase.getInstance(it).carSpotDao().deleteSpot(spotId)
            }
        }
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
        var editedSpotForDb: CarSpot? = null

        spots = spots.map { spot ->
            if (spot.id == spotId) {
                val edited = spot.copy(
                    engineType = newEngine,
                    bodyType = newBody,
                    horsepower = newHp,
                    note = newNote
                )
                editedSpotForDb = edited
                edited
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

        val uid = currentUserId
        val spotToUpdate = editedSpotForDb
        if (context != null && uid != null && spotToUpdate != null){
            dbScope.launch {
                AppDatabase.getInstance(context).carSpotDao().updateSpot(spotToUpdate.toCarSpotEntity(uid))
            }
        }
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

        val uid = currentUserId
        if (context != null && uid != null){
            dbScope.launch {
                AppDatabase.getInstance(context).carSpotDao().insertSpot(updatedSpot.toCarSpotEntity(uid))
            }
            persistUserProfile(context)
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

    // Delete current user account and data permanently from SQLite
    fun deleteUserAccount(context: Context? = null) {
        val uid = currentUserId
        isLoggedIn = false
        currentUserId = null
        userProfile = SampleData.defaultProfile
        tasks = tasks.map { it.copy(isCompleted = false) }
        spots = SampleData.latestCaptures

        if (context != null && uid != null) {
            dbScope.launch {
                val db = AppDatabase.getInstance(context)
                db.carSpotDao().deleteSpotsForUser(uid)
                db.taskDao().deleteTasksForUser(uid)
                db.userDao().deleteUser(uid)
            }
        }
        shakeFeedbackMessage = "🗑️ Account deleted successfully."
    }
}
