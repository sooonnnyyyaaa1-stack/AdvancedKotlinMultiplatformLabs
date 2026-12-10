package com.sofiia.luxuryboutique.presentation.catalog

import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

internal sealed class CatalogAction {
    data object OnRefresh : CatalogAction()
    data class OnSelectCategory(val category: BoutiqueCategory?) : CatalogAction()
    data class OnAddProduct(val title: String, val description: String) : CatalogAction()
    data class OnRaisePrice(val product: Product) : CatalogAction()
    data class OnDeleteProduct(val product: Product) : CatalogAction()
}
