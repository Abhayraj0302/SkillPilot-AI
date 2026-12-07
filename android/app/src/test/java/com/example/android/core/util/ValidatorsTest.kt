package com.example.android.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {

    @Test
    fun testIsValidEmail() {
        assertTrue(Validators.isValidEmail("user@example.com"))
        assertTrue(Validators.isValidEmail("USER.NAME@CAMPUS.EDU"))
        assertFalse(Validators.isValidEmail(""))
        assertFalse(Validators.isValidEmail("invalid-email"))
        assertFalse(Validators.isValidEmail("user@com"))
    }

    @Test
    fun testIsValidPassword() {
        assertTrue(Validators.isValidPassword("password123"))
        assertTrue(Validators.isValidPassword("Secret1234"))
        assertFalse(Validators.isValidPassword("short1"))
        assertFalse(Validators.isValidPassword("nopassworddigits"))
        assertFalse(Validators.isValidPassword("12345678"))
        assertTrue(Validators.isValidPassword("A1" + "é".repeat(35)))
        assertFalse(Validators.isValidPassword("A1" + "é".repeat(36)))
        assertFalse(Validators.isValidPassword("A1😀😀😀"))
    }

    @Test
    fun testIsValidFullName() {
        assertTrue(Validators.isValidFullName("Abhay Raj"))
        assertTrue(Validators.isValidFullName("Aarav"))
        assertFalse(Validators.isValidFullName("A"))
        assertFalse(Validators.isValidFullName("😀"))
        assertTrue(Validators.isValidFullName("😀".repeat(80)))
        assertFalse(Validators.isValidFullName("😀".repeat(81)))
        assertFalse(Validators.isValidFullName("   "))
    }
}
