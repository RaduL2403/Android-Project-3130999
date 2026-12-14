//Radu Lupu 3130999

package com.griffith.androidproject3130999.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.griffith.androidproject3130999.db.entities.CarSpotEntity

// Data Access for Car Spots ind atabase
@Dao
interface CarSpotDao{

    //Get all car spots created by a user
    @Query("SELECT * FROM car_spots WHERE userId = :userId")
    suspend fun getSpotsForUser(userId: String): List<CarSpotEntity>

    // Get all community car spots across all users
    @Query("SELECT * FROM car_spots")
    suspend fun getAllSpots(): List<CarSpotEntity>


    //Save a new car spot to the user's album
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpot(spot: CarSpotEntity)

    //To save a list of initial sample car spots to the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSpots(spots: List<CarSpotEntity>)



    // To update edited specs for a car spot
    @Update
    suspend fun updateSpot(spot: CarSpotEntity)

    // To remove a car spot from the db
    @Query("DELETE FROM car_spots WHERE id = :spotId")
    suspend fun deleteSpot(spotId: String)

    //To remove all car spots belonging to a user
    @Query("DELETE FROM car_spots WHERE userId = :userId")
    suspend fun deleteSpotsForUser(userId: String)


}
