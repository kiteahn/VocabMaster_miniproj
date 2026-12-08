package com.vocabmaster.data.user

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tai khoan dang nhap luu tren may (offline).
 * username duoc chuan hoa ve chu thuong va co rang buoc UNIQUE.
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val displayName: String,
    val passwordHash: String
)
