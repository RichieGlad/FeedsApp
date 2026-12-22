package com.example.postsapp.ui.login

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.postsapp.FakeSessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val session = FakeSessionStore()
    private val viewModel = LoginViewModel(session)

    @Test
    fun `untouched form shows no errors and cannot be submitted`() {
        assertEquals(LoginFormState(), viewModel.formState.value)
        assertFalse(viewModel.submit())
        assertNull(session.userEmail)
    }

    @Test
    fun `cannot submit while the password is too short`() {
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("short")

        assertEquals(LoginFormState(showPasswordError = true), viewModel.formState.value)
        assertFalse(viewModel.submit())
    }

    @Test
    fun `submitting a valid form caches the login`() {
        viewModel.onEmailChanged(" User@Example.com ")
        viewModel.onPasswordChanged("password1")

        assertTrue(viewModel.submit())
        assertEquals("user@example.com", session.userEmail)
        assertTrue(viewModel.isLoggedIn)
    }
}
