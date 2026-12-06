package com.sofiia.luxurywine.presentation

import com.sofiia.luxurywine.data.wines.model.responses.Wine

internal sealed class AppAction {
    data object OnFetchWines : AppAction()
    data object OnCreateWine : AppAction()
    data class OnUpdateWine(val wine: Wine) : AppAction()
    data class OnDeleteWine(val wine: Wine) : AppAction()
}
