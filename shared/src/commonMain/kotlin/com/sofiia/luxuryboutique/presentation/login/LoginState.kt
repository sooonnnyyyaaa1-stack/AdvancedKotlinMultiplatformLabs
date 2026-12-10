package com.sofiia.luxuryboutique.presentation.login

import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.StringResource

@Immutable
internal data class LoginState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val usernameError: StringResource? = null,
    val passwordError: StringResource? = null,
)
