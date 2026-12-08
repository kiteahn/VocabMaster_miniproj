package com.vocabmaster.data.challenge

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import com.vocabmaster.core.base.DatabaseFactory
import com.vocabmaster.core.base.SingletonHolder

/**
 * Room Database doc lap chi quan ly cac thu thach / nhiem vu hoc tap (vocab_challenge.db).
 */
@Database(
    entities = [Challenge::class],
    version = 1,
    exportSchema = false
)
abstract class ChallengeDatabase : RoomDatabase() {
    abstract fun challengeDao(): ChallengeDao

    companion object : SingletonHolder<ChallengeDatabase, Context>({ context ->
        DatabaseFactory.build(context, ChallengeDatabase::class.java, "vocab_challenge.db")
    })
}
