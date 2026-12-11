//Radu Lupu 3130999
package com.griffith.androidproject3130999.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


//SQLite database for Daily Task
@Entity(tableName = "daily_tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false,
    val carMakeHint: String =""

)
