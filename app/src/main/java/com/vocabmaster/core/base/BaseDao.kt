package com.vocabmaster.core.base

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update

/**
 * Interface co so dung chung cho tat ca Room DAO (OOP Inheritance).
 * Cac DAO (WordDao, UserDao, QuizDao, ChallengeDao) chi can ke thua BaseDao<Entity>
 * de tai su dung insert / update / delete ma khong phai viet lai nhieu lan.
 */
interface BaseDao<T> {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: T): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(item: T): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<T>)

    @Update
    suspend fun update(item: T)

    @Delete
    suspend fun delete(item: T)
}
