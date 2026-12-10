package com.sofiia.luxuryboutique.presentation.home

internal sealed interface HomeEvent {
    data object OpenCatalog : HomeEvent
    data object SignedOut : HomeEvent
    data class ShowProfileError(val errorMessage: String) : HomeEvent
}
