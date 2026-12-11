package com.cscorner.taskmenager.data.reposetory

import com.cscorner.taskmenager.data.local.dao.UserDao
import com.cscorner.taskmenager.data.local.entity.User

class AuthRepository(
    private val userDao: UserDao
) {
    suspend fun registerUser(
        name: String,
        email: String,
        password: String,
        role: String
    ): Result<Long>{
        return try {
            val existingUser = userDao.getuserByEmail(email)
            if(existingUser != null){
                Result.failure(
                    Exception("Email already registerd")
                )
            }else{
                val user = User(
                    name = name,
                    email = email,
                    password = password,
                    role = role

                )
                val userId = userDao.insertUser(user)
                Result.success(userId)
            }

        }catch (e: Exception){
            Result.failure(e)
        }
    }

    suspend fun loginUser(
        email: String,
        password: String
    ): Result<User>{
            return try {
                val user = userDao.login(
                    email = email,
                    password = password
                )
                if(user != null){
                    Result.success(user)
                }else{
                    Result.failure(
                        Exception("Invalid email and password")
                    )
                }
            }catch (e: Exception){
                Result.failure(e)
            }
    }

}