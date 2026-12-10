package com.sofiia.luxuryboutique.presentation.home

import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

internal sealed interface HomeAction {
    data object OnRefreshProfile : HomeAction
    data class OnSelectCategory(val category: BoutiqueCategory?) : HomeAction
    data object OnOpenCatalog : HomeAction
    data object OnSignOut : HomeAction
}
