package com.vocabmaster.data.vocab

import com.vocabmaster.core.base.BaseCrudRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repository quan ly Kho tu vung, ke thua BaseCrudRepository<Word, WordDao>.
 */
class WordRepository(
    database: VocabDatabase
) : BaseCrudRepository<Word, WordDao>(database, database.wordDao()) {

    val stats: Flow<WordStats> = dao.observeStats()
    val levelStats: Flow<List<LevelStat>> = dao.observeLevelStats()
    private val seedMutex = Mutex()

    suspend fun getPage(query: WordQuery, limit: Int, offset: Int): PageResult<Word> {
        val keyword = query.keyword.trim()
        val fetched = dao.getWordsPage(
            keyword = keyword,
            pattern = WordPaging.patternOf(keyword),
            filter = query.filter.toSqlFilter(),
            sort = query.sort.toSqlSort(),
            limit = limit + 1,
            offset = offset
        )
        return WordPaging.slicePage(fetched, limit)
    }

    suspend fun getAllWordsOnce(): List<Word> = dao.getAllWordsOnce()

    suspend fun countWords(): Int = dao.countWords()

    suspend fun addWord(
        english: String,
        phonetic: String,
        vietnamese: String,
        example: String,
        level: String
    ): Long = insert(
        Word(
            english = english,
            phonetic = phonetic,
            vietnamese = vietnamese,
            example = example,
            level = level
        )
    )

    suspend fun findDuplicateWord(
        english: String,
        vietnamese: String,
        excludeId: Int? = null
    ): Word? {
        val normalizedEnglish = english.trim().lowercase()
        val normalizedVietnamese = vietnamese.trim().lowercase()
        if (normalizedEnglish.isBlank() || normalizedVietnamese.isBlank()) return null

        // Kiểm tra nhanh theo từ tiếng Anh trước; chưa có thì trả về null ngay
        val sameEnglishWords = dao.findByNormalizedEnglish(normalizedEnglish)
        if (sameEnglishWords.isEmpty()) return null

        // Nếu từ tiếng Anh đã tồn tại, xét tiếp nghĩa tiếng Việt (bỏ qua từ đang sửa nếu có)
        return findDuplicateWord(sameEnglishWords, english, vietnamese, excludeId)
    }

    companion object {
        /**
         * Tìm từ trùng cả từ tiếng Anh lẫn nghĩa tiếng Việt (không phân biệt hoa/thường, bỏ khoảng trắng đầu/cuối).
         * Nếu chỉ trùng từ tiếng Anh nhưng khác nghĩa thì trả về null để cho phép thêm nghĩa mới.
         */
        fun findDuplicateWord(
            words: List<Word>,
            english: String,
            vietnamese: String,
            excludeId: Int? = null
        ): Word? {
            val normalizedEnglish = english.trim().lowercase()
            val normalizedVietnamese = vietnamese.trim().lowercase()
            if (normalizedEnglish.isBlank() || normalizedVietnamese.isBlank()) return null

            return words.firstOrNull { item ->
                (excludeId == null || item.id != excludeId) &&
                    item.english.trim().lowercase() == normalizedEnglish &&
                    item.vietnamese.trim().lowercase() == normalizedVietnamese
            }
        }
    }

    suspend fun deleteAllWords() = dao.deleteAll()

    suspend fun seedIfEmpty() = seedMutex.withLock {
        if (dao.countWords() == 0) {
            runInTransaction { dao.insertAll(danhSachTuMau()) }
        }
    }

    suspend fun restoreSampleData() {
        runInTransaction {
            dao.deleteAll()
            dao.insertAll(danhSachTuMau())
        }
    }

    private fun WordFilter.toSqlFilter(): String = when (this) {
        WordFilter.ALL -> "TAT_CA"
        WordFilter.LEARNED -> "DA_HOC"
        WordFilter.UNLEARNED -> "CHUA_HOC"
        WordFilter.FAVORITE -> "YEU_THICH"
        WordFilter.LEVEL_A1 -> "A1"
        WordFilter.LEVEL_A2 -> "A2"
    }

    private fun WordSort.toSqlSort(): Int = when (this) {
        WordSort.NEWEST -> 0
        WordSort.A_TO_Z -> 1
        WordSort.Z_TO_A -> 2
    }
}
