package com.vocabmaster.data.vocab

data class PageResult<T>(
    val items: List<T>,
    val hasMore: Boolean
)

object WordPaging {
    const val PAGE_SIZE = 15

    fun escapeLike(keyword: String): String =
        keyword
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")

    fun patternOf(keyword: String): String {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return ""
        return "%${escapeLike(trimmed)}%"
    }

    fun mergeLoaded(current: List<Word>, page: List<Word>): List<Word> =
        (current + page).distinctBy { it.id }

    fun hasMoreAfter(page: List<Word>, pageSize: Int = PAGE_SIZE): Boolean =
        page.size == pageSize

    /**
     * Dung ky thuat query (limit + 1) de xac dinh chinh xac con trang tiep theo hay khong,
     * tranh tinh trang bi false-positive khi so luong item khop dung bang limit.
     */
    fun <T> slicePage(fetchedWithExtra: List<T>, requestedLimit: Int): PageResult<T> {
        val hasMore = fetchedWithExtra.size > requestedLimit
        val items = if (hasMore) fetchedWithExtra.take(requestedLimit) else fetchedWithExtra
        return PageResult(items = items, hasMore = hasMore)
    }
}
