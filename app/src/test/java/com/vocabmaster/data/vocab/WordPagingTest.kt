package com.vocabmaster.data.vocab

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordPagingTest {

    private fun tu(id: Int): Word = Word(
        id = id,
        english = "word$id",
        phonetic = "/w/",
        vietnamese = "nghia$id",
        example = "example $id",
        level = "A1"
    )

    @Test
    fun `batch day du thi con du lieu`() {
        val page = (1..WordPaging.PAGE_SIZE).map { tu(it) }
        assertTrue(WordPaging.hasMoreAfter(page))
    }

    @Test
    fun `batch ngan hon page size thi het du lieu`() {
        val page = (1..3).map { tu(it) }
        assertFalse(WordPaging.hasMoreAfter(page))
    }

    @Test
    fun `batch rong thi het du lieu`() {
        assertFalse(WordPaging.hasMoreAfter(emptyList()))
    }

    @Test
    fun `slicePage phat hien chinh xac khi so phan tu bang limit`() {
        val exactLimit = (1..15).map { tu(it) }
        val resultExact = WordPaging.slicePage(exactLimit, requestedLimit = 15)
        assertFalse(resultExact.hasMore)
        assertEquals(15, resultExact.items.size)

        val withExtra = (1..16).map { tu(it) }
        val resultMore = WordPaging.slicePage(withExtra, requestedLimit = 15)
        assertTrue(resultMore.hasMore)
        assertEquals(15, resultMore.items.size)
    }

    @Test
    fun `gop batch khong trung id`() {
        val hienTai = listOf(tu(1), tu(2), tu(3))
        val trangMoi = listOf(tu(3), tu(4), tu(5))

        val ketQua = WordPaging.mergeLoaded(hienTai, trangMoi)

        assertEquals(listOf(1, 2, 3, 4, 5), ketQua.map { it.id })
    }

    @Test
    fun `gop batch rong giu nguyen danh sach`() {
        val hienTai = listOf(tu(1), tu(2))
        assertEquals(hienTai, WordPaging.mergeLoaded(hienTai, emptyList()))
    }

    @Test
    fun `tu khoa rong thi khong tao pattern LIKE`() {
        assertEquals("", WordPaging.patternOf(""))
        assertEquals("", WordPaging.patternOf("   "))
    }

    @Test
    fun `tu khoa thuong duoc bao bang dau phan tram`() {
        assertEquals("%apple%", WordPaging.patternOf("apple"))
        assertEquals("%apple%", WordPaging.patternOf("  apple  "))
    }

    @Test
    fun `ky tu wildcard cua LIKE duoc escape`() {
        assertEquals("100\\%", WordPaging.escapeLike("100%"))
        assertEquals("a\\_b", WordPaging.escapeLike("a_b"))
        assertEquals("c\\\\d", WordPaging.escapeLike("c\\d"))
        assertEquals("%100\\%\\_off%", WordPaging.patternOf("100%_off"))
    }
}
