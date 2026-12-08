package com.vocabmaster.data.user

import androidx.room.Dao
import androidx.room.Query
import com.vocabmaster.core.base.BaseDao

/**
 * DAO rieng cho module User, ke thua insert/update/delete tu BaseDao<User>.
 */
@Dao
interface UserDao : BaseDao<User> {

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): User?
}
