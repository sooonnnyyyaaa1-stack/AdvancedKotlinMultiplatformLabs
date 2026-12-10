package com.sofiia.luxuryboutique.presentation.login

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import co.touchlab.kermit.Logger
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.updateAndGet

@Stable
internal class LoginViewModel : ViewModel() {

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
        val state = _state.updateAndGet {
            it.copy(
                usernameError = LoginValidator.validateUsername(it.username),
                passwordError = LoginValidator.validatePassword(it.password),
            )
        }
        if (state.usernameError == null && state.passwordError == null) {
            log.i { "Sign in: credentials are valid for '${state.username.trim()}'" }
            _events.trySend(LoginEvent.OnSignedIn)
        } else {
            log.w { "Sign in: validation failed" }
        }
    }
}
