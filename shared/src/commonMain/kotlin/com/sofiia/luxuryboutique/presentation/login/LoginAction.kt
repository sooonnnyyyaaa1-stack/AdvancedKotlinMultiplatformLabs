package com.sofiia.luxuryboutique.presentation.login

internal sealed interface LoginAction {
    data class ChangeUsername(val username: String) : LoginAction
    data class ChangePassword(val password: String) : LoginAction
    data object TogglePasswordVisibility : LoginAction
    data object SignIn : LoginAction
}
