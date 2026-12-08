package com.vocabmaster.data.user

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import com.vocabmaster.core.base.DatabaseFactory
import com.vocabmaster.core.base.SingletonHolder

/**
 * Room Database doc lap chi quan ly tai khoan nguoi dung (vocab_users.db).
 * Tach rieng khoi tu vung, quiz va challenge de moi phan co schema & lifecycle doc lap.
 */
@Database(
    entities = [User::class],
    version = 1,
    exportSchema = false
)
abstract class UserDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object : SingletonHolder<UserDatabase, Context>({ context ->
        DatabaseFactory.build(context, UserDatabase::class.java, "vocab_users.db")
    })
}
