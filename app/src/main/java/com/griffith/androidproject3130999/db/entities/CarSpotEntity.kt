//Radu Lupu 3130999

package com.griffith.androidproject3130999.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


//database Car Spot records
@Entity(tableName = "car_spots")
data class CarSpotEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val brand: String,
    val model: String,
    val trim: String = "Performance",
    val rarityName: String = "EXOTIC",
    val location: String = "Grafton Street, Dublin",
    val timestamp: String = "Just now",
    val weatherDescription: String = "Light rain · 14°C",
    val spotterName: String = "Alex BimBIm",
    val spotterInitials: String = "AC",
    val note: String = "Saved in personal Dublin collection.",
    val engineType: String = "V8",
    val bodyType: String = "Coupe",
    val horsepower: String = "600 HP",
    val topSpeed: String = "320 km/h",
    val year: String = "2023",
    val latitude: Double = 53.3418,
    val longitude: Double = -6.2599,
    val imageResId: Int? = null,
    val imageUri: String? = null

)
