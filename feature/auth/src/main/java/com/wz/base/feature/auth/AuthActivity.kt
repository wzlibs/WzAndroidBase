package com.wz.base.feature.auth

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.wz.base.common.UiEvent
import com.wz.base.feature.auth.databinding.ActivityAuthBinding
import com.wz.base.ui.BaseActivity
import com.wz.base.ui.SnackbarHelper
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class AuthActivity : BaseActivity<ActivityAuthBinding>() {
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateBinding(inflater: android.view.LayoutInflater): ActivityAuthBinding = ActivityAuthBinding.inflate(inflater)

    override fun onViewCreated(savedInstanceState: Bundle?) {
        super.onViewCreated(savedInstanceState)

        binding.etEmail.addTextChangedListener(onTextChanged = viewModel::onEmailChange)
        binding.etPassword.addTextChangedListener(onTextChanged = viewModel::onPasswordChange)
        binding.etName.addTextChangedListener(onTextChanged = viewModel::onNameChange)
        binding.etConfirmPassword.addTextChangedListener(onTextChanged = viewModel::onConfirmPasswordChange)

        binding.btnSubmit.setOnClickListener { viewModel.submit() }

        binding.tvSwitchMode.setOnClickListener {
            viewModel.switchMode(
                if (viewModel.isLogin) AuthViewModel.Mode.REGISTER else AuthViewModel.Mode.LOGIN,
            )
        }

        lifecycleScope.launch {
            viewModel.fieldErrors.collect { errors ->
                binding.tilEmail.error = errors.email
                binding.tilPassword.error = errors.password
                binding.tilName.error = errors.name
                binding.tilConfirm.error = errors.confirmPassword
            }
        }

        lifecycleScope.launch {
            viewModel.mode.collect { mode -> bindMode(mode) }
        }

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.btnSubmit.isEnabled = !state.isLoading
            }
        }

        lifecycleScope.launch {
            viewModel.events.collect { event ->
                if (event is UiEvent.ShowError) {
                    SnackbarHelper.show(this@AuthActivity, event.message)
                }
            }
        }
    }

    private fun bindMode(mode: AuthViewModel.Mode) {
        val isLogin = mode == AuthViewModel.Mode.LOGIN
        binding.tvTitle.setText(if (isLogin) R.string.auth_title_login else R.string.auth_title_register)
        binding.btnSubmit.setText(if (isLogin) R.string.auth_login else R.string.auth_register)
        binding.tvSwitchMode.setText(if (isLogin) R.string.auth_go_register else R.string.auth_go_login)
        binding.tilName.visibility = if (isLogin) View.GONE else View.VISIBLE
        binding.tilConfirm.visibility = if (isLogin) View.GONE else View.VISIBLE
    }
}

private fun android.widget.EditText.addTextChangedListener(onTextChanged: (String) -> Unit) {
    addTextChangedListener(
        object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int,
            ) = Unit

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int,
            ) {
                onTextChanged(s?.toString() ?: "")
            }

            override fun afterTextChanged(s: Editable?) = Unit
        },
    )
}
