package com.vocabmaster.data.quiz

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
import com.vocabmaster.core.base.DatabaseFactory
import com.vocabmaster.core.base.SingletonHolder

/**
 * Room Database doc lap chi quan ly lich su va thong ke bai kiem tra Quiz (vocab_quiz.db).
 */
@Database(
    entities = [QuizResult::class],
    version = 1,
    exportSchema = false
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao

    companion object : SingletonHolder<QuizDatabase, Context>({ context ->
        DatabaseFactory.build(context, QuizDatabase::class.java, "vocab_quiz.db")
    })
}
