// Radu Lupu 3130999

package com.griffith.androidproject3130999.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.griffith.androidproject3130999.db.dao.CarSpotDao
import com.griffith.androidproject3130999.db.dao.TaskDao
import com.griffith.androidproject3130999.db.dao.UserDao
import com.griffith.androidproject3130999.db.entities.CarSpotEntity
import com.griffith.androidproject3130999.db.entities.TaskEntity
import com.griffith.androidproject3130999.db.entities.UserEntity


// Main database class
@Database(
    entities = [UserEntity::class, CarSpotEntity::class, TaskEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    //Access to respective queries
    abstract fun userDao(): UserDao
    abstract fun carSpotDao(): CarSpotDao
    abstract fun taskDao(): TaskDao

    companion object{
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // pattern ensuring only one database instance is created
        fun getInstance(context: Context): AppDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "exotic_hunt_database").fallbackToDestructiveMigration().build()


                INSTANCE = instance
                instance

            }
        }

    }
}
