//Radu Lupu 3130999

package com.griffith.androidproject3130999.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.griffith.androidproject3130999.db.entities.UserEntity


//Data access for user accounts in database
@Dao
interface UserDao {

    //Find a user account by their email address
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    //Find a user account by their unique user ID
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: String): UserEntity?

    // to get the most recently logged in user based on timestamp
    @Query("SELECT * FROM users ORDER BY lastActiveTimestamp DESC LIMIT 1")
    suspend fun getMostRecentUser(): UserEntity?

    // to add a new user account to the database ( replaces if user already exists )
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    // Update user's details
    @Update
    suspend fun updateUser(user: UserEntity)

    // Delete a user account
    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteUser(id: String)



}
