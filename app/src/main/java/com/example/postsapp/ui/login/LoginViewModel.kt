package com.example.postsapp.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.postsapp.data.session.SessionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class LoginFormState(
    val showEmailError: Boolean = false,
    val showPasswordError: Boolean = false,
    val canSubmit: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val sessionStore: SessionStore,
) : ViewModel() {

    private var email = ""
    private var password = ""

    private val _formState = MutableLiveData(LoginFormState())
    val formState: LiveData<LoginFormState> = _formState

    val isLoggedIn: Boolean
        get() = sessionStore.userEmail != null

    fun onEmailChanged(value: String) {
        email = value.trim()
        validate()
    }

    fun onPasswordChanged(value: String) {
        password = value
        validate()
    }

    /** Caches the login and returns true, or returns false if the form is not valid. */
    fun submit(): Boolean {
        if (_formState.value?.canSubmit != true) return false
        sessionStore.logIn(email.lowercase())
        return true
    }

    private fun validate() {
        val emailValid = CredentialsValidator.isValidEmail(email)
        val passwordValid = CredentialsValidator.isValidPassword(password)
        _formState.value = LoginFormState(
            // An empty field is incomplete rather than wrong, so it shows no error.
            showEmailError = email.isNotEmpty() && !emailValid,
            showPasswordError = password.isNotEmpty() && !passwordValid,
            canSubmit = emailValid && passwordValid,
        )
    }
}
