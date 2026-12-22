package com.example.postsapp.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.example.postsapp.R
import com.example.postsapp.databinding.ActivityLoginBinding
import com.example.postsapp.ui.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (viewModel.isLoggedIn) {
            openHome()
            return
        }

        val binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.emailInput.doAfterTextChanged { viewModel.onEmailChanged(it.toString()) }
        binding.passwordInput.doAfterTextChanged { viewModel.onPasswordChanged(it.toString()) }
        binding.passwordInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) submit()
            false
        }
        binding.submitButton.setOnClickListener { submit() }

        viewModel.formState.observe(this) { state ->
            binding.emailLayout.error =
                if (state.showEmailError) getString(R.string.error_email) else null
            binding.passwordLayout.error =
                if (state.showPasswordError) getString(R.string.error_password) else null
            binding.submitButton.isEnabled = state.canSubmit
        }
    }

    private fun submit() {
        if (viewModel.submit()) openHome()
    }

    private fun openHome() {
        startActivity(Intent(this, HomeActivity::class.java))
        finish()
    }
}
