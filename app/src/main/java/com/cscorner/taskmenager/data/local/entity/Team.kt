package com.cscorner.taskmenager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "teams")

data class Team(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val teamName: String,
    val teamDescription: String,
    val createdBy: Int,
    val createdAt: Long = System.currentTimeMillis()


)
