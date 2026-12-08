package com.vocabmaster.data.vocab

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import com.vocabmaster.core.base.DatabaseFactory
import com.vocabmaster.core.base.SingletonHolder

/**
 * Room Database doc lap chi quan ly kho tu vung (vocab_words.db).
 */
@Database(
    entities = [Word::class],
    version = 1,
    exportSchema = false
)
abstract class VocabDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object : SingletonHolder<VocabDatabase, Context>({ context ->
        DatabaseFactory.build(context, VocabDatabase::class.java, "vocab_words.db")
    })
}
