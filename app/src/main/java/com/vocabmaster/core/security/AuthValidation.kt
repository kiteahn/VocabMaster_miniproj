package com.vocabmaster.core.security

import java.util.Locale

/**
 * Kiem tra du lieu nhap o man hinh dang nhap/dang ky.
 * Tach rieng thanh ham thuan de test duoc bang JUnit (khong phu thuoc Android).
 */
object AuthValidation {

    private const val MIN_USERNAME = 3
    private const val MAX_USERNAME = 20
    private const val MIN_PASSWORD = 6
    private val USERNAME_PATTERN = Regex("^[a-z0-9_.]+$")

    fun normalizeUsername(raw: String): String = raw.trim().lowercase(Locale.ROOT)

    fun usernameError(raw: String): String? {
        val username = normalizeUsername(raw)
        return when {
            username.isEmpty() -> "Vui lòng nhập tên đăng nhập"
            username.length < MIN_USERNAME ->
                "Tên đăng nhập phải có ít nhất $MIN_USERNAME ký tự"
            username.length > MAX_USERNAME ->
                "Tên đăng nhập tối đa $MAX_USERNAME ký tự"
            !USERNAME_PATTERN.matches(username) ->
                "Tên đăng nhập chỉ gồm chữ thường, số, dấu _ hoặc ."
            else -> null
        }
    }

    fun passwordError(password: String): String? = when {
        password.isEmpty() -> "Vui lòng nhập mật khẩu"
        password.length < MIN_PASSWORD -> "Mật khẩu phải có ít nhất $MIN_PASSWORD ký tự"
        else -> null
    }

    fun displayNameError(raw: String): String? =
        if (raw.isBlank()) "Vui lòng nhập tên hiển thị" else null
}
