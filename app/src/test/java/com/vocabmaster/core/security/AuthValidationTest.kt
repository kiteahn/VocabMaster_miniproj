package com.vocabmaster.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AuthValidationTest {

    @Test
    fun `chuan hoa ten dang nhap ve chu thuong va bo khoang trang`() {
        assertEquals("kiet_01", AuthValidation.normalizeUsername("  Kiet_01 "))
        assertEquals("abc.def", AuthValidation.normalizeUsername("ABC.DEF"))
    }

    @Test
    fun `ten dang nhap hop le`() {
        assertNull(AuthValidation.usernameError("kiet_01"))
        assertNull(AuthValidation.usernameError("  Kiet_01 "))
        assertNull(AuthValidation.usernameError("abc.def"))
    }

    @Test
    fun `ten dang nhap rong hoac qua ngan`() {
        assertNotNull(AuthValidation.usernameError(""))
        assertNotNull(AuthValidation.usernameError("   "))
        assertNotNull(AuthValidation.usernameError("ab"))
    }

    @Test
    fun `ten dang nhap qua dai hoac co ky tu khong hop le`() {
        assertNotNull(AuthValidation.usernameError("a".repeat(21)))
        assertNotNull(AuthValidation.usernameError("kiet 01"))
        assertNotNull(AuthValidation.usernameError("kiet-01"))
        assertNotNull(AuthValidation.usernameError("kiet@01"))
        assertNotNull(AuthValidation.usernameError("tiếngviệt"))
    }

    @Test
    fun `mat khau phai co it nhat 6 ky tu`() {
        assertNotNull(AuthValidation.passwordError(""))
        assertNotNull(AuthValidation.passwordError("12345"))
        assertNull(AuthValidation.passwordError("123456"))
    }

    @Test
    fun `ten hien thi khong duoc de trong`() {
        assertNotNull(AuthValidation.displayNameError(""))
        assertNotNull(AuthValidation.displayNameError("   "))
        assertNull(AuthValidation.displayNameError("Kiet"))
    }
}
