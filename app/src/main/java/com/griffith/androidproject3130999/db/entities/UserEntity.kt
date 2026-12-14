//Radu Lupu 3130999

package com.griffith.androidproject3130999.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// Database for User accounts and session Timestamps
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String ="",
    val age: Int = 24,
    val country: String ="Ireland",
    val city: String = "Dublin",
    val streakCount: Int =12,
    val totalSpots: Int =42,
    val tasksCompleted: Int =18,
    val favoriteCarSpotId: String = "lambo_huracan",
    val avatarUri: String? = null,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val lastCatchTimestamp: Long = 0L


)
