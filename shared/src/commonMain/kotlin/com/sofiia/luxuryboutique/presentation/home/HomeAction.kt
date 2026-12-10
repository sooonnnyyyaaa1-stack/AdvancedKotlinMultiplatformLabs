package com.sofiia.luxuryboutique.presentation.home

internal sealed interface HomeAction {
    data object OnRefreshProfile : HomeAction
    data object OnOpenCatalog : HomeAction
    data object OnSignOut : HomeAction
}
