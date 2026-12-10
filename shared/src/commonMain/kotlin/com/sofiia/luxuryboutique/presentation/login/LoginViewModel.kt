package com.sofiia.luxuryboutique.presentation.login

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import com.sofiia.luxuryboutique.data.common.Result
import com.sofiia.luxuryboutique.domain.auth.login.LoginUseCase

@Stable
internal class LoginViewModel(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val log = Logger.withTag("LoginViewModel")

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(capacity = Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            // Поки помилку вже показано, перевіряємо поле наново при кожній зміні,
            // щоб помилка зникла одразу, щойно значення стане правильним
            is LoginAction.ChangeUsername -> _state.update {
                it.copy(
                    username = action.username,
                    usernameError = it.usernameError?.let { LoginValidator.validateUsername(action.username) },
                )
            }
            is LoginAction.ChangePassword -> _state.update {
                it.copy(
                    password = action.password,
                    passwordError = it.passwordError?.let { LoginValidator.validatePassword(action.password) },
                )
            }
            LoginAction.TogglePasswordVisibility -> _state.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }
            LoginAction.SignIn -> signIn()
        }
    }

    private fun signIn() {
        if (_state.value.isLoading) return

        val state = _state.updateAndGet {
            it.copy(
                usernameError = LoginValidator.validateUsername(it.username),
                passwordError = LoginValidator.validatePassword(it.password),
            )
        }
        if (state.usernameError != null || state.passwordError != null) {
            log.w { "Sign in: validation failed" }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when (val result = loginUseCase(state.username, state.password)) {
                is Result.Success -> {
                    log.i { "Sign in: success" }
                    _events.trySend(LoginEvent.OnSignedIn)
                }
                is Result.Failure -> {
                    val error = LoginError.fromHttpCode(result.code)
                    log.w { "Sign in: $error (${result.errorMessage})" }
                    _events.trySend(LoginEvent.ShowError(error))
                }
            }
            _state.update { it.copy(isLoading = false) }
        }
    }
}
