package com.vocabmaster.data.user

import android.database.sqlite.SQLiteConstraintException
import com.vocabmaster.core.base.BaseCrudRepository
import com.vocabmaster.core.security.AuthValidation
import com.vocabmaster.core.security.PasswordHasher
import com.vocabmaster.core.security.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface AuthResult {
    data class Success(val displayName: String) : AuthResult
    data class Failure(val message: String) : AuthResult
}

/**
 * Repository quan ly User: ke thua BaseCrudRepository<User, UserDao>.
 * Xu ly dang ky, dang nhap, dang xuat va luu phien.
 */
class UserRepository(
    database: UserDatabase,
    private val sessionStore: SessionStore
) : BaseCrudRepository<User, UserDao>(database, database.userDao()) {

    fun isLoggedIn(): Boolean = sessionStore.isLoggedIn()

    fun currentUserId(): Long = sessionStore.userId()

    fun displayName(): String = sessionStore.displayName()

    suspend fun register(username: String, displayName: String, password: String): AuthResult {
        val normalized = AuthValidation.normalizeUsername(username)
        val tenHienThi = displayName.trim()

        if (dao.findByUsername(normalized) != null) {
            return AuthResult.Failure("Tên đăng nhập đã tồn tại")
        }

        return try {
            val passwordHash = withContext(Dispatchers.Default) {
                PasswordHasher.hash(password)
            }
            val userId = insert(
                User(
                    username = normalized,
                    displayName = tenHienThi,
                    passwordHash = passwordHash
                )
            )
            sessionStore.save(userId, tenHienThi)
            AuthResult.Success(tenHienThi)
        } catch (e: SQLiteConstraintException) {
            AuthResult.Failure("Tên đăng nhập đã tồn tại")
        }
    }

    suspend fun login(username: String, password: String): AuthResult {
        val user = dao.findByUsername(AuthValidation.normalizeUsername(username))
            ?: return AuthResult.Failure("Tên đăng nhập hoặc mật khẩu không đúng")

        val hopLe = withContext(Dispatchers.Default) {
            PasswordHasher.verify(password, user.passwordHash)
        }
        if (!hopLe) {
            return AuthResult.Failure("Tên đăng nhập hoặc mật khẩu không đúng")
        }

        sessionStore.save(user.id, user.displayName)
        return AuthResult.Success(user.displayName)
    }

    fun logout() {
        sessionStore.clear()
    }
}
