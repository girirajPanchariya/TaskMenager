package com.cscorner.teamtask.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import com.cscorner.taskmenager.data.local.dao.TaskDao
import com.cscorner.taskmenager.data.local.dao.TeamDao
import com.cscorner.taskmenager.data.local.dao.TeamMemberDao
import com.cscorner.taskmenager.data.local.dao.UserDao

import com.cscorner.taskmenager.data.local.entity.Task
import com.cscorner.taskmenager.data.local.entity.Team
import com.cscorner.taskmenager.data.local.entity.TeamMember
import com.cscorner.taskmenager.data.local.entity.User

@Database(
    entities = [
        User::class,
        Team::class,
        TeamMember::class,
        Task::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun teamDao(): TeamDao
    abstract fun TeamMemberDao(): TeamMemberDao
    abstract fun TaskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "team_task_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}