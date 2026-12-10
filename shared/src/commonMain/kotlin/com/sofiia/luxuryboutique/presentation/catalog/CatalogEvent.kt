package com.sofiia.luxuryboutique.presentation.catalog

sealed class CatalogEvent {
    data class ShowLoadError(val errorMessage: String) : CatalogEvent()
    data class ShowAddError(val errorMessage: String) : CatalogEvent()
    data class ShowUpdateError(val errorMessage: String) : CatalogEvent()
    data class ShowDeleteError(val errorMessage: String) : CatalogEvent()
    data class ProductAdded(val title: String) : CatalogEvent()
    data class ProductUpdated(val title: String) : CatalogEvent()
    data class ProductDeleted(val title: String) : CatalogEvent()
}
