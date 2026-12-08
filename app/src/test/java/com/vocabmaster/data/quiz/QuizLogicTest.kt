package com.vocabmaster.data.quiz

import com.vocabmaster.data.vocab.Word
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLogicTest {

    private fun word(id: Int, en: String, vi: String) = Word(
        id = id,
        english = en,
        phonetic = "/$en/",
        vietnamese = vi,
        example = "ex",
        level = "A1"
    )

    @Test
    fun `tao du 4 lua chon khong trung lap tu kho tu vung`() {
        val pool = listOf(
            word(1, "apple", "quả táo"),
            word(2, "book", "quyển sách"),
            word(3, "cat", "con mèo"),
            word(4, "dog", "con chó"),
            word(5, "home", "nhà"),
            word(6, "duplicate", "quả táo") // trung nghia voi apple
        )

        val choices = QuizLogic.generateChoices(
            allWords = pool,
            currentWord = pool[0],
            reverseDirection = false
        )

        assertEquals(4, choices.size)
        assertEquals(4, choices.distinct().size)
        assertTrue(choices.contains("quả táo"))
    }

    @Test
    fun `tao lua chon chieu nguoc Viet sang Anh`() {
        val pool = listOf(
            word(1, "apple", "quả táo"),
            word(2, "book", "quyển sách"),
            word(3, "cat", "con mèo"),
            word(4, "dog", "con chó")
        )

        val choices = QuizLogic.generateChoices(
            allWords = pool,
            currentWord = pool[1],
            reverseDirection = true
        )

        assertEquals(4, choices.size)
        assertTrue(choices.contains("book"))
    }

    @Test
    fun `xep loai diem dung theo muc`() {
        assertEquals("Giỏi", QuizLogic.rankScore(4, 5))
        assertEquals("Khá", QuizLogic.rankScore(7, 10))
        assertEquals("Trung bình", QuizLogic.rankScore(5, 10))
        assertEquals("Yếu", QuizLogic.rankScore(2, 5))
        assertEquals("Yếu", QuizLogic.rankScore(0, 0))
    }
}
