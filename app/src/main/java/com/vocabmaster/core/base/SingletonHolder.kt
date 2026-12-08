package com.vocabmaster.core.base

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

/**
 * Lop ho tro tao Singleton an toan da luong (Double-Checked Locking) dung chung cho
 * cac Database va Manager trong ung dung, tranh lap lai code synchronized/@Volatile.
 */
open class SingletonHolder<out T : Any, in A>(creator: (A) -> T) {
    private var creator: ((A) -> T)? = creator

    @Volatile
    private var instance: T? = null

    fun getInstance(arg: A): T =
        instance ?: synchronized(this) {
            instance ?: creator!!(arg).also {
                instance = it
                creator = null
            }
        }
}

/**
 * Helper dung chung de khoi tao RoomDatabase rieng biet cho tung module (User, Vocab, Quiz, Challenge).
 */
object DatabaseFactory {
    fun <T : RoomDatabase> build(
        context: Context,
        dbClass: Class<T>,
        dbName: String,
        vararg migrations: Migration
    ): T {
        val builder = Room.databaseBuilder(
            context.applicationContext,
            dbClass,
            dbName
        )
        if (migrations.isNotEmpty()) {
            builder.addMigrations(*migrations)
        }
        return builder.build()
    }
}
