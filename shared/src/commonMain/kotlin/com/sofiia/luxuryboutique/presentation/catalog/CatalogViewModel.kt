package com.sofiia.luxuryboutique.presentation.catalog

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sofiia.luxuryboutique.data.common.onFailure
import com.sofiia.luxuryboutique.data.common.onSuccess
import com.sofiia.luxuryboutique.data.products.model.requests.NewProduct
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.create.CreateProductUseCase
import com.sofiia.luxuryboutique.domain.products.edit.EditProductUseCase
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsUseCase
import com.sofiia.luxuryboutique.domain.products.remove.RemoveProductUseCase
import com.sofiia.luxuryboutique.domain.settings.ObtainSelectedCategoryUseCase
import com.sofiia.luxuryboutique.domain.settings.RegisterVisitUseCase
import com.sofiia.luxuryboutique.domain.settings.SaveSelectedCategoryUseCase
import kotlin.math.roundToInt

@Stable
class CatalogViewModel internal constructor(
    private val obtainProductsUseCase: ObtainProductsUseCase,
    private val createProductUseCase: CreateProductUseCase,
    private val editProductUseCase: EditProductUseCase,
    private val removeProductUseCase: RemoveProductUseCase,
    private val obtainSelectedCategoryUseCase: ObtainSelectedCategoryUseCase,
    private val saveSelectedCategoryUseCase: SaveSelectedCategoryUseCase,
    private val registerVisitUseCase: RegisterVisitUseCase,
) : ViewModel() {

    private val log = Logger.withTag("CatalogViewModel")

    private val _state = MutableStateFlow(CatalogState())
    internal val state: StateFlow<CatalogState> = _state.asStateFlow()

    private val _events = Channel<CatalogEvent>(capacity = Channel.BUFFERED)
    val events: Flow<CatalogEvent> = _events.receiveAsFlow()

    init {
        // Налаштування користувача: лічильник візитів і остання вибрана категорія
        val visit = registerVisitUseCase()
        val savedCategory = obtainSelectedCategoryUseCase()
        log.i { "Visit #$visit, saved category: ${savedCategory?.slug ?: "all"}" }
        _state.update {
            it.copy(selectedCategory = savedCategory, visitNumber = visit)
        }
        loadProducts()
    }

    internal fun onAction(action: CatalogAction) {
        log.d { "Action: $action" }
        when (action) {
            CatalogAction.OnRefresh -> loadProducts()
            is CatalogAction.OnSelectCategory -> selectCategory(action.category)
            is CatalogAction.OnAddProduct -> addProduct(action.title, action.description)
            is CatalogAction.OnRaisePrice -> raisePrice(action.product)
            is CatalogAction.OnDeleteProduct -> deleteProduct(action.product)
        }
    }

    private fun selectCategory(category: BoutiqueCategory?) {
        if (category == _state.value.selectedCategory) return
        saveSelectedCategoryUseCase(category)
        _state.update { it.copy(selectedCategory = category) }
        loadProducts()
    }

    private fun loadProducts() {
        viewModelScope.launch {
            showProgress(true)
            obtainProductsUseCase(_state.value.selectedCategory)
                .onSuccess { products ->
                    _state.update { it.copy(products = products) }
                }
                .onFailure { errorMessage ->
                    log.e { "Load failed: $errorMessage" }
                    _events.trySend(CatalogEvent.ShowLoadError(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun addProduct(title: String, description: String) {
        viewModelScope.launch {
            showProgress(true)
            val newProduct = NewProduct(
                title = title,
                description = description,
                category = (_state.value.selectedCategory ?: BoutiqueCategory.FRAGRANCES).slug,
                brand = "Maison Sofiia",
                price = 420.0,
                rating = 5.0,
                stock = 7,
            )
            createProductUseCase(newProduct)
                .onSuccess { product ->
                    _state.update { it.copy(products = listOf(product) + it.products) }
                    _events.trySend(CatalogEvent.ProductAdded(product.title))
                }
                .onFailure { errorMessage ->
                    log.e { "Add failed: $errorMessage" }
                    _events.trySend(CatalogEvent.ShowAddError(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun raisePrice(product: Product) {
        viewModelScope.launch {
            showProgress(true)
            val updated = product.copy(price = (product.price * 1.1 * 100).roundToInt() / 100.0)
            editProductUseCase(updated)
                .onSuccess { saved ->
                    _state.update { state ->
                        state.copy(products = state.products.map { if (it.id == saved.id) saved else it })
                    }
                    _events.trySend(CatalogEvent.ProductUpdated(saved.title))
                }
                .onFailure { errorMessage ->
                    log.e { "Update failed: $errorMessage" }
                    _events.trySend(CatalogEvent.ShowUpdateError(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun deleteProduct(product: Product) {
        viewModelScope.launch {
            showProgress(true)
            removeProductUseCase(product.id)
                .onSuccess { deletedId ->
                    _state.update { state ->
                        state.copy(products = state.products.filterNot { it.id == deletedId })
                    }
                    _events.trySend(CatalogEvent.ProductDeleted(product.title))
                }
                .onFailure { errorMessage ->
                    log.e { "Delete failed: $errorMessage" }
                    _events.trySend(CatalogEvent.ShowDeleteError(errorMessage))
                }
            showProgress(false)
        }
    }

    private fun showProgress(isVisible: Boolean) {
        _state.update { it.copy(isProgressVisible = isVisible) }
    }
}
