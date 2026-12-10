package com.sofiia.luxuryboutique.presentation.catalog

import androidx.compose.runtime.Immutable
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory

@Immutable
internal data class CatalogState(
    val isProgressVisible: Boolean = false,
    val products: List<Product> = emptyList(),
    val selectedCategory: BoutiqueCategory? = null,
    val visitNumber: Int = 0,
)
