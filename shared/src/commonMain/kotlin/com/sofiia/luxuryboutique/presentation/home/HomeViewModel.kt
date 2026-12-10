package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import co.touchlab.kermit.Logger
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.sofiia.luxuryboutique.data.common.onFailure
import com.sofiia.luxuryboutique.data.common.onSuccess
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.auth.logout.LogoutUseCase
import com.sofiia.luxuryboutique.domain.auth.user.ObtainCurrentUserUseCase
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.domain.products.obtain.ObtainProductsPageUseCase
import com.sofiia.luxuryboutique.domain.settings.ObtainSelectedCategoryUseCase
import com.sofiia.luxuryboutique.domain.settings.SaveSelectedCategoryUseCase
import com.sofiia.luxuryboutique.presentation.home.paging.ProductsPagingSource

/**
 * Розмір сторінки навмисно малий (у кожній категорії dummyjson лише 3–6 товарів),
 * щоб під час гортання було видно, як підвантажуються нові сторінки.
 */
private const val PAGE_SIZE = 4

@Stable
internal class HomeViewModel(
    private val obtainCurrentUserUseCase: ObtainCurrentUserUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val obtainProductsPageUseCase: ObtainProductsPageUseCase,
    obtainSelectedCategoryUseCase: ObtainSelectedCategoryUseCase,
    private val saveSelectedCategoryUseCase: SaveSelectedCategoryUseCase,
) : ViewModel() {

    private val log = Logger.withTag("HomeViewModel")

    private val _state = MutableStateFlow(HomeState(selectedCategory = obtainSelectedCategoryUseCase()))
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(capacity = Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    /**
     * Потік сторінок товарів. Для кожної вибраної категорії створюється новий Pager,
     * а фабрика щоразу створює новий PagingSource (так вимагає Paging після refresh()).
     * cachedIn(viewModelScope) зберігає завантажені сторінки, поки живе ViewModel
     * (наприклад, при повороті екрана список не завантажується заново).
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val products: Flow<PagingData<Product>> = _state
        .map { it.selectedCategory }
        .distinctUntilChanged()
        .flatMapLatest { category -> createPager(category).flow }
        .cachedIn(viewModelScope)

    init {
        loadProfile()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnRefreshProfile -> loadProfile()
            is HomeAction.OnSelectCategory -> selectCategory(action.category)
            HomeAction.OnOpenCatalog -> _events.trySend(HomeEvent.OpenCatalog)
            HomeAction.OnSignOut -> signOut()
        }
    }

    private fun createPager(category: BoutiqueCategory?): Pager<*, Product> {
        log.i { "New pager for ${category?.slug ?: "all categories"}" }
        val categories = category?.let { listOf(it) } ?: BoutiqueCategory.entries
        return Pager(
            config = PagingConfig(
                pageSize = PAGE_SIZE,
                initialLoadSize = PAGE_SIZE,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = { ProductsPagingSource(categories, obtainProductsPageUseCase) },
        )
    }

    private fun selectCategory(category: BoutiqueCategory?) {
        if (category == _state.value.selectedCategory) return
        saveSelectedCategoryUseCase(category)
        _state.update { it.copy(selectedCategory = category) }
    }

    /** Авторизований запит GET /auth/me — якщо токен прострочено, Ktor сам його оновить. */
    private fun loadProfile() {
        viewModelScope.launch {
            _state.update { it.copy(isProfileLoading = true) }
            obtainCurrentUserUseCase()
                .onSuccess { user ->
                    log.i { "Profile loaded: ${user.username}" }
                    _state.update { it.copy(user = user) }
                }
                .onFailure { errorMessage ->
                    log.w { "Profile failed: $errorMessage" }
                    _events.trySend(HomeEvent.ShowProfileError(errorMessage))
                }
            _state.update { it.copy(isProfileLoading = false) }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            logoutUseCase()
            _events.trySend(HomeEvent.SignedOut)
        }
    }
}
