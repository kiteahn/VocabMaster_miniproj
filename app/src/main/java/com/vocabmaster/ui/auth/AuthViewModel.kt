package com.vocabmaster.ui.auth

import com.vocabmaster.core.base.BaseViewModel
import com.vocabmaster.core.security.AuthValidation
import com.vocabmaster.data.user.AuthResult
import com.vocabmaster.data.user.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AuthMode { LOGIN, REGISTER }

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val username: String = "",
    val displayName: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false,
    val loggedInName: String = "",
    val loggedInIsNewAccount: Boolean = false
)

class AuthViewModel(
    private val repository: UserRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) {
        _uiState.update { it.copy(username = value, error = null) }
    }

    fun onDisplayNameChange(value: String) {
        _uiState.update { it.copy(displayName = value, error = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, error = null) }
    }

    fun switchMode() {
        _uiState.update {
            it.copy(
                mode = if (it.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN,
                error = null
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val loi = kiemTraDuLieu(state)
        if (loi != null) {
            _uiState.update { it.copy(error = loi) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }

        safeLaunch(
            onError = { e ->
                _uiState.update { it.copy(isLoading = false, error = "Lỗi xác thực: ${e.describeError()}") }
            }
        ) {
            val ketQua = if (state.mode == AuthMode.REGISTER) {
                repository.register(state.username, state.displayName, state.password)
            } else {
                repository.login(state.username, state.password)
            }

            when (ketQua) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = null,
                        loggedIn = true,
                        loggedInName = ketQua.displayName,
                        loggedInIsNewAccount = state.mode == AuthMode.REGISTER
                    )
                }
                is AuthResult.Failure -> _uiState.update {
                    it.copy(isLoading = false, error = ketQua.message)
                }
            }
        }
    }

    fun quickDemoLogin() {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        safeLaunch(
            onError = { e ->
                _uiState.update { it.copy(isLoading = false, error = "Lỗi xác thực: ${e.describeError()}") }
            }
        ) {
            val result = when (val loginAttempt = repository.login("hocvien", "123456")) {
                is AuthResult.Success -> loginAttempt
                is AuthResult.Failure -> repository.register("hocvien", "Học viên PRO", "123456")
            }
            handleAuthResult(result, isNewAccount = false)
        }
    }

    fun quickSampleRegister() {
        val state = _uiState.value
        if (state.isLoading) return
        _uiState.update { it.copy(isLoading = true, error = null) }
        safeLaunch(
            onError = { e ->
                _uiState.update { it.copy(isLoading = false, error = "Lỗi xác thực: ${e.describeError()}") }
            }
        ) {
            val suffix = (100..999).random()
            val result = repository.register("learner$suffix", "Học viên #$suffix", "123456")
            handleAuthResult(result, isNewAccount = true)
        }
    }

    fun resetForLogout() {
        _uiState.value = AuthUiState()
    }

    private fun handleAuthResult(ketQua: AuthResult, isNewAccount: Boolean) {
        when (ketQua) {
            is AuthResult.Success -> _uiState.update {
                it.copy(
                    isLoading = false,
                    error = null,
                    loggedIn = true,
                    loggedInName = ketQua.displayName,
                    loggedInIsNewAccount = isNewAccount
                )
            }
            is AuthResult.Failure -> _uiState.update {
                it.copy(isLoading = false, error = ketQua.message)
            }
        }
    }

    private fun kiemTraDuLieu(state: AuthUiState): String? {
        AuthValidation.usernameError(state.username)?.let { return it }
        AuthValidation.passwordError(state.password)?.let { return it }

        if (state.mode == AuthMode.REGISTER) {
            AuthValidation.displayNameError(state.displayName)?.let { return it }
            if (state.password != state.confirmPassword) {
                return "Mật khẩu nhập lại không khớp"
            }
        }
        return null
    }
}
