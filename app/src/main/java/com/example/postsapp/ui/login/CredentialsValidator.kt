package com.example.postsapp.ui.login

object CredentialsValidator {

    private val PASSWORD_LENGTH = 8..15

    // android.util.Patterns is not available in local unit tests, hence our own pattern:
    // local part, "@", then dot-separated domain labels ending in a TLD of 2+ letters.
    private val EMAIL = Regex(
        "[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*" +
            "@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}"
    )

    fun isValidEmail(email: String): Boolean = EMAIL.matches(email)

    fun isValidPassword(password: String): Boolean = password.length in PASSWORD_LENGTH
}
