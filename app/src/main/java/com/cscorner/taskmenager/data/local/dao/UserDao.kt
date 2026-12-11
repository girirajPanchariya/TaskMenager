package com.cscorner.taskmenager.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.cscorner.taskmenager.data.local.entity.User


@Dao
interface UserDao {
    @Insert
    suspend fun insertUser(user: User): Long


    @Query("SELECT * FROM users WHERE  email = :email LIMIT 1")
    suspend fun getuserByEmail(email: String):User?

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    suspend fun login(
        email: String,
        password: String
    ): User?

    @Query("SELECT * FROM users ORDER BY id DESC")
    suspend fun getAllUser(): List<User>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int


}