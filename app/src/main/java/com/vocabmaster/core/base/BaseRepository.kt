package com.vocabmaster.core.base

import androidx.room.RoomDatabase
import androidx.room.withTransaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lop co so cho tang Repository.
 * Cung cap transaction, dispatcher nen va xu ly ngoai le an toan dung chung cho moi module.
 */
abstract class BaseRepository(
    protected val database: RoomDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    protected suspend fun <R> runInTransaction(block: suspend () -> R): R =
        database.withTransaction(block)

    protected suspend fun <R> runOnIo(block: suspend () -> R): R =
        withContext(ioDispatcher) { block() }

    protected suspend fun <R> safeDbCall(block: suspend () -> R): Result<R> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

/**
 * Lop co so CRUD cho Repository gan voi mot BaseDao<T> cu the.
 */
abstract class BaseCrudRepository<T, D : BaseDao<T>>(
    database: RoomDatabase,
    protected val dao: D,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : BaseRepository(database, ioDispatcher) {

    open suspend fun insert(item: T): Long = dao.insert(item)

    open suspend fun insertOrReplace(item: T): Long = dao.insertOrReplace(item)

    open suspend fun insertAll(items: List<T>) = dao.insertAll(items)

    open suspend fun update(item: T) = dao.update(item)

    open suspend fun delete(item: T) = dao.delete(item)
}
