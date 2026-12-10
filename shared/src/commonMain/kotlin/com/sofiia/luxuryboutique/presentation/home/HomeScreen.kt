package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.layout.PaneAdaptedValue
import androidx.compose.material3.adaptive.navigation.NavigableListDetailPaneScaffold
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.presentation.home.paging.ProductsLoadException
import com.sofiia.luxuryboutique.presentation.ui.CategoryChips
import com.sofiia.luxuryboutique.presentation.ui.Monogram
import com.sofiia.luxuryboutique.presentation.ui.ObserveEvents
import com.sofiia.luxuryboutique.presentation.ui.categoryTitle
import com.sofiia.luxuryboutique.presentation.ui.formatPrice
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.action_manage
import com.sofiia.luxuryboutique.resources.action_refresh
import com.sofiia.luxuryboutique.resources.action_retry
import com.sofiia.luxuryboutique.resources.action_sign_out
import com.sofiia.luxuryboutique.resources.brand_label
import com.sofiia.luxuryboutique.resources.home_end_of_list
import com.sofiia.luxuryboutique.resources.home_error_load
import com.sofiia.luxuryboutique.resources.home_error_no_connection
import com.sofiia.luxuryboutique.resources.home_error_profile
import com.sofiia.luxuryboutique.resources.home_loading_more
import com.sofiia.luxuryboutique.resources.home_title
import com.sofiia.luxuryboutique.resources.home_title_anonymous
import com.sofiia.luxuryboutique.resources.product_rating

/** Домашня сторінка: динамічний список товарів, що підвантажується сторінками. */
@Composable
internal fun HomeScreen(
    onOpenCatalog: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    // Збираємо потік сторінок у LazyPagingItems — з ним працює LazyColumn
    val products = viewModel.products.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.OpenCatalog -> onOpenCatalog()
            HomeEvent.SignedOut -> onSignedOut()
            is HomeEvent.ShowProfileError -> coroutineScope.launch {
                snackbarHostState.showSnackbar(getString(Res.string.home_error_profile, event.errorMessage))
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { paddingValues ->
        HomeContent(
            state = state,
            products = products,
            onAction = viewModel::onAction,
            onRefresh = {
                // refresh() перезавантажує список з першої сторінки
                products.refresh()
                viewModel.onAction(HomeAction.OnRefreshProfile)
            },
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeState,
    products: LazyPagingItems<Product>,
    onAction: (HomeAction) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        HomeHeader(
            state = state,
            onRefresh = onRefresh,
            onManage = { onAction(HomeAction.OnOpenCatalog) },
            onSignOut = { onAction(HomeAction.OnSignOut) },
        )
        HomeListDetail(
            state = state,
            products = products,
            onAction = onAction,
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Адаптивна розмітка «список–деталі» (ListDetailPaneScaffold).
 * Скільки панелей показати, вирішує сам scaffold за розміром вікна (WindowSizeClass):
 *  - вузьке вікно (телефон): одна панель — список, а по натисканню деталі відкриваються замість нього
 *    (системна кнопка «Назад» повертає до списку);
 *  - широке вікно (планшет у ландшафті, ПК, браузер): список ліворуч, деталі праворуч.
 */
@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
private fun HomeListDetail(
    state: HomeState,
    products: LazyPagingItems<Product>,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    // contentKey навігатора — id вибраного товару
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val coroutineScope = rememberCoroutineScope()
    val selectedProductId = navigator.currentDestination?.contentKey

    // Чи видно обидві панелі одночасно (широке вікно)
    val isTwoPanes = navigator.scaffoldValue[ListDetailPaneScaffoldRole.List] == PaneAdaptedValue.Expanded &&
        navigator.scaffoldValue[ListDetailPaneScaffoldRole.Detail] == PaneAdaptedValue.Expanded

    NavigableListDetailPaneScaffold(
        navigator = navigator,
        modifier = modifier,
        listPane = {
            AnimatedPane {
                Column(modifier = Modifier.fillMaxSize()) {
                    CategoryChips(
                        selected = state.selectedCategory,
                        onSelect = { onAction(HomeAction.OnSelectCategory(it)) },
                    )
                    ProductList(
                        products = products,
                        // Підсвічуємо вибраний товар лише коли деталі видно поруч
                        selectedProductId = if (isTwoPanes) selectedProductId else null,
                        onProductClick = { product ->
                            coroutineScope.launch {
                                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, product.id)
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        detailPane = {
            AnimatedPane {
                // Товар беремо з уже завантажених сторінок — окремий запит не потрібен
                val product = selectedProductId?.let { id ->
                    products.itemSnapshotList.items.firstOrNull { it.id == id }
                }
                if (product != null) {
                    ProductDetail(
                        product = product,
                        showBackButton = !isTwoPanes,
                        onBack = { coroutineScope.launch { navigator.navigateBack() } },
                    )
                } else {
                    EmptyDetail()
                }
            }
        },
    )
}

@Composable
private fun HomeHeader(
    state: HomeState,
    onRefresh: () -> Unit,
    onManage: () -> Unit,
    onSignOut: () -> Unit,
) {
    Column(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.brand_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRefresh) { Text(stringResource(Res.string.action_refresh)) }
            TextButton(onClick = onManage) { Text(stringResource(Res.string.action_manage)) }
            TextButton(onClick = onSignOut) {
                Text(stringResource(Res.string.action_sign_out), color = MaterialTheme.colorScheme.error)
            }
        }
        Text(
            text = state.user?.firstName
                ?.takeIf { it.isNotBlank() }
                ?.let { stringResource(Res.string.home_title, it) }
                ?: stringResource(Res.string.home_title_anonymous),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

/**
 * Список товарів з обробкою станів Paging:
 *  - refresh (перше завантаження / перезавантаження): індикатор або помилка з «Спробувати ще»;
 *  - append (підвантаження наступної сторінки): індикатор або помилка з «Спробувати ще» внизу списку.
 */
@Composable
internal fun ProductList(
    products: LazyPagingItems<Product>,
    selectedProductId: Int?,
    onProductClick: (Product) -> Unit,
    modifier: Modifier = Modifier,
) {
    val refresh = products.loadState.refresh
    val append = products.loadState.append

    Box(modifier = modifier.fillMaxSize()) {
        when {
            // Перше завантаження — ще нічого показати
            refresh is LoadState.Loading && products.itemCount == 0 -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            // Перше завантаження не вдалося
            refresh is LoadState.Error && products.itemCount == 0 -> {
                LoadErrorItem(
                    error = refresh.error,
                    onRetry = products::retry,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Помилка перезавантаження, коли старі дані ще на екрані
                    if (refresh is LoadState.Error) {
                        item(key = "refresh_error") {
                            LoadErrorItem(error = refresh.error, onRetry = products::retry)
                        }
                    }

                    // Стабільні ключі — id товару
                    items(
                        count = products.itemCount,
                        key = products.itemKey { it.id },
                    ) { index ->
                        products[index]?.let { product ->
                            ProductRow(
                                product = product,
                                isSelected = product.id == selectedProductId,
                                onClick = { onProductClick(product) },
                            )
                        }
                    }

                    when (append) {
                        is LoadState.Loading -> item(key = "append_loading") {
                            AppendLoadingItem()
                        }
                        is LoadState.Error -> item(key = "append_error") {
                            LoadErrorItem(error = append.error, onRetry = products::retry)
                        }
                        is LoadState.NotLoading -> if (append.endOfPaginationReached && products.itemCount > 0) {
                            item(key = "end_of_list") { EndOfListItem() }
                        }
                    }
                }
                // Перезавантаження поверх уже показаного списку
                if (refresh is LoadState.Loading) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductRow(
    product: Product,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Monogram(text = (product.brand ?: product.title).take(1).uppercase())
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = (product.brand ?: categoryTitle(product.category)).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = categoryTitle(product.category) + "  ·  " +
                        stringResource(Res.string.product_rating, product.rating.toString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatPrice(product.price),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun AppendLoadingItem() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.padding(end = 12.dp),
            color = MaterialTheme.colorScheme.secondary,
            strokeWidth = 2.dp,
        )
        Text(
            text = stringResource(Res.string.home_loading_more),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun EndOfListItem() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalDivider(modifier = Modifier.width(48.dp), color = MaterialTheme.colorScheme.secondary)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.home_end_of_list),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Повідомлення про помилку з кнопкою «Спробувати ще» (викликає retry()). */
@Composable
private fun LoadErrorItem(
    error: Throwable,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val noConnection = error is ProductsLoadException && error.code == null
    Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(if (noConnection) Res.string.home_error_no_connection else Res.string.home_error_load),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry, shape = MaterialTheme.shapes.small) {
            Text(stringResource(Res.string.action_retry).uppercase())
        }
    }
}
