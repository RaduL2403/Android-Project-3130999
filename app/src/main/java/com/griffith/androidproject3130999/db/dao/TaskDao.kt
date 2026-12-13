//Radu Lupu 3130999

package com.griffith.androidproject3130999.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.griffith.androidproject3130999.db.entities.TaskEntity


// Data access for daily Tasks in the database
@Dao
interface TaskDao {

    //Get all daily tasks for a specific user
    @Query("SELECT * FROM daily_tasks WHERE userId = :userId")
    suspend fun getTasksForUser(userId: String): List<TaskEntity>


    //Insert or replace a list of daily tasks in the database
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    // Update the completion status of a daily task
    @Update
    suspend fun updateTask(task: TaskEntity)

    //Remove all daily tasks belonging to a user
    @Query("DELETE FROM daily_tasks WHERE userId = :userId")
    suspend fun deleteTasksForUser(userId: String)


}
