package com.example.postsapp.ui.login

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CredentialsValidatorTest {

    @Test
    fun `accepts valid emails`() {
        listOf("a@b.co", "first.last+tag@mail.example.com", "user_1@my-site.org").forEach {
            assertTrue(it, CredentialsValidator.isValidEmail(it))
        }
    }

    @Test
    fun `rejects invalid emails`() {
        listOf(
            "", "plain", "@example.com", "user@", "user@example", "user@example.c",
            "user@@example.com", "user name@example.com", "user..name@example.com",
            ".user@example.com", "user@-example.com", "user@example..com",
        ).forEach {
            assertFalse(it, CredentialsValidator.isValidEmail(it))
        }
    }

    @Test
    fun `password must be 8 to 15 characters`() {
        assertFalse(CredentialsValidator.isValidPassword("a".repeat(7)))
        assertTrue(CredentialsValidator.isValidPassword("a".repeat(8)))
        assertTrue(CredentialsValidator.isValidPassword("a".repeat(15)))
        assertFalse(CredentialsValidator.isValidPassword("a".repeat(16)))
    }
}
