package com.vocabmaster.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    @Test
    fun `bam va kiem tra lai dung mat khau`() {
        val stored = PasswordHasher.hash("matkhau123")

        assertTrue(stored.startsWith("pbkdf2:"))
        assertTrue(PasswordHasher.verify("matkhau123", stored))
    }

    @Test
    fun `sai mat khau thi khong hop le`() {
        val stored = PasswordHasher.hash("matkhau123")

        assertFalse(PasswordHasher.verify("matkhau124", stored))
        assertFalse(PasswordHasher.verify("", stored))
    }

    @Test
    fun `cung mat khau nhung salt khac nhau nen hash khac nhau`() {
        val a = PasswordHasher.hash("matkhau123")
        val b = PasswordHasher.hash("matkhau123")

        assertNotEquals(a, b)
        assertTrue(PasswordHasher.verify("matkhau123", a))
        assertTrue(PasswordHasher.verify("matkhau123", b))
    }

    @Test
    fun `chuoi luu bi hong thi tra ve false`() {
        assertFalse(PasswordHasher.verify("abc", ""))
        assertFalse(PasswordHasher.verify("abc", "abc"))
        assertFalse(PasswordHasher.verify("abc", "pbkdf2:120000:zz:zz"))
        assertFalse(PasswordHasher.verify("abc", "md5:1:aa:bb"))
        assertFalse(PasswordHasher.verify("abc", "pbkdf2:0:aa:bb"))
    }
}
