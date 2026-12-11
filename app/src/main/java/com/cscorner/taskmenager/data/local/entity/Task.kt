package com.cscorner.taskmenager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks"
)
data class Task(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val teamId: Int,

    val title: String,

    val description: String,

    val assignedTo: Int,

    val createdBy: Int,

    val priority: String,

    val frequency: String,

    val dueDate: Long? = null,

    val createdAt: Long = System.currentTimeMillis(),

    val status: String = "TODO"
)