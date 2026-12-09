package com.vocabmaster.data.vocab

import androidx.room.Dao
import androidx.room.Query
import com.vocabmaster.core.base.BaseDao
import kotlinx.coroutines.flow.Flow

/**
 * DAO quan ly kho tu vung, ke thua BaseDao<Word> cho cac thao tac CRUD co ban.
 */
@Dao
interface WordDao : BaseDao<Word> {

    @Query("SELECT * FROM words ORDER BY id DESC")
    fun getAllWords(): Flow<List<Word>>

    @Query("SELECT * FROM words")
    suspend fun getAllWordsOnce(): List<Word>

    @Query("SELECT * FROM words WHERE LOWER(TRIM(english)) = :normalizedEnglish")
    suspend fun findByNormalizedEnglish(normalizedEnglish: String): List<Word>

    @Query(
        """
        SELECT * FROM words
        WHERE (:keyword = ''
               OR english LIKE :pattern ESCAPE '\'
               OR vietnamese LIKE :pattern ESCAPE '\')
          AND (:filter = 'TAT_CA'
               OR (:filter = 'DA_HOC' AND learned = 1)
               OR (:filter = 'CHUA_HOC' AND learned = 0)
               OR (:filter = 'YEU_THICH' AND favorite = 1)
               OR (:filter = 'A1' AND level = 'A1')
               OR (:filter = 'A2' AND level = 'A2'))
        ORDER BY CASE WHEN :sort = 0 THEN id END DESC,
                 CASE WHEN :sort = 1 THEN english END ASC,
                 CASE WHEN :sort = 2 THEN english END DESC,
                 id DESC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getWordsPage(
        keyword: String,
        pattern: String,
        filter: String,
        sort: Int,
        limit: Int,
        offset: Int
    ): List<Word>

    @Query("DELETE FROM words")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query(
        """
        SELECT COUNT(*) AS total,
               COALESCE(SUM(CASE WHEN learned = 1 THEN 1 ELSE 0 END), 0) AS learned,
               COALESCE(SUM(CASE WHEN favorite = 1 THEN 1 ELSE 0 END), 0) AS favorite
        FROM words
        """
    )
    fun observeStats(): Flow<WordStats>

    @Query(
        """
        SELECT level AS level,
               COUNT(*) AS total,
               COALESCE(SUM(CASE WHEN learned = 1 THEN 1 ELSE 0 END), 0) AS learned
        FROM words
        GROUP BY level
        ORDER BY level
        """
    )
    fun observeLevelStats(): Flow<List<LevelStat>>
}
