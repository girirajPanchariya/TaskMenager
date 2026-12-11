
package com.cscorner.taskmenager.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "team_members")
data class TeamMember(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val teamId: Int,
    val userId: Int,

    val joinedAt: Long = System.currentTimeMillis()
)
