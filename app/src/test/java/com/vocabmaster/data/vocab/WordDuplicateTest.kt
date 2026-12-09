package com.vocabmaster.data.vocab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WordDuplicateTest {

    private val existing = listOf(
        Word(
            id = 1,
            english = "apple",
            phonetic = "/ˈæp.əl/",
            vietnamese = "quả táo",
            example = "I eat an apple.",
            level = "A1"
        ),
        Word(
            id = 2,
            english = "book",
            phonetic = "/bʊk/",
            vietnamese = "quyển sách",
            example = "Read a book.",
            level = "A1"
        )
    )

    @Test
    fun `cho phep them tu tieng Anh moi hoan toan`() {
        val dup = WordRepository.findDuplicateWord(existing, "orange", "quả cam")
        assertNull(dup)
    }

    @Test
    fun `cho phep them tu khac tieng Anh du cung nghia tieng Viet`() {
        val dup = WordRepository.findDuplicateWord(existing, "fruit", "quả táo")
        assertNull(dup)
    }

    @Test
    fun `cho phep them khi trung tu tieng Anh nhung khac nghia tieng Viet`() {
        val dup = WordRepository.findDuplicateWord(existing, "book", "đặt chỗ")
        assertNull(dup)
    }

    @Test
    fun `phat hien trung khi trung ca tu tieng Anh lan nghia khong phan biet hoa thuong va khoang trang`() {
        val dup = WordRepository.findDuplicateWord(existing, "  Apple ", "  QUẢ TÁO  ")
        assertEquals(1, dup?.id)
    }

    @Test
    fun `bo qua chinh tu dang chinh sua theo excludeId`() {
        val self = WordRepository.findDuplicateWord(existing, "apple", "quả táo", excludeId = 1)
        assertNull(self)

        val conflictWithOther = WordRepository.findDuplicateWord(existing, "book", "quyển sách", excludeId = 1)
        assertEquals(2, conflictWithOther?.id)
    }

    @Test
    fun `dau vao rong khong bao trung`() {
        assertNull(WordRepository.findDuplicateWord(existing, "   ", "quả táo"))
        assertNull(WordRepository.findDuplicateWord(existing, "apple", "   "))
    }
}
