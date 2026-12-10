package com.sofiia.luxuryboutique.presentation.login

internal sealed interface LoginEvent {
    data object OnSignedIn : LoginEvent
    data class ShowError(val error: LoginError) : LoginEvent
}
