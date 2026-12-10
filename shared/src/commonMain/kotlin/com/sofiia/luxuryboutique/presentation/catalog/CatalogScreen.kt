package com.sofiia.luxuryboutique.presentation.catalog

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.presentation.ui.ObserveEvents
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.action_add
import com.sofiia.luxuryboutique.resources.action_delete
import com.sofiia.luxuryboutique.resources.action_raise_price
import com.sofiia.luxuryboutique.resources.action_refresh
import com.sofiia.luxuryboutique.resources.action_show_intro
import com.sofiia.luxuryboutique.resources.brand_label
import com.sofiia.luxuryboutique.resources.catalog_empty
import com.sofiia.luxuryboutique.resources.catalog_items_count
import com.sofiia.luxuryboutique.resources.catalog_title
import com.sofiia.luxuryboutique.resources.catalog_visit
import com.sofiia.luxuryboutique.resources.category_all
import com.sofiia.luxuryboutique.resources.category_fragrances
import com.sofiia.luxuryboutique.resources.category_mens_watches
import com.sofiia.luxuryboutique.resources.category_sunglasses
import com.sofiia.luxuryboutique.resources.category_womens_bags
import com.sofiia.luxuryboutique.resources.category_womens_jewellery
import com.sofiia.luxuryboutique.resources.category_womens_watches
import com.sofiia.luxuryboutique.resources.error_add
import com.sofiia.luxuryboutique.resources.error_delete
import com.sofiia.luxuryboutique.resources.error_load
import com.sofiia.luxuryboutique.resources.error_update
import com.sofiia.luxuryboutique.resources.message_added
import com.sofiia.luxuryboutique.resources.message_deleted
import com.sofiia.luxuryboutique.resources.message_updated
import com.sofiia.luxuryboutique.resources.new_product_description
import com.sofiia.luxuryboutique.resources.new_product_title
import com.sofiia.luxuryboutique.resources.product_in_stock
import com.sofiia.luxuryboutique.resources.product_rating
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun CatalogScreen(
    onShowIntro: () -> Unit,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val state by viewModel.state.collectAsStateWithLifecycle()

    val newProductTitle = stringResource(Res.string.new_product_title)
    val newProductDescription = stringResource(Res.string.new_product_description)

    ObserveEvents(viewModel.events) { event ->
        coroutineScope.launch {
            val message = when (event) {
                is CatalogEvent.ShowLoadError -> getString(Res.string.error_load, event.errorMessage)
                is CatalogEvent.ShowAddError -> getString(Res.string.error_add, event.errorMessage)
                is CatalogEvent.ShowUpdateError -> getString(Res.string.error_update, event.errorMessage)
                is CatalogEvent.ShowDeleteError -> getString(Res.string.error_delete, event.errorMessage)
                is CatalogEvent.ProductAdded -> getString(Res.string.message_added, event.title)
                is CatalogEvent.ProductUpdated -> getString(Res.string.message_updated, event.title)
                is CatalogEvent.ProductDeleted -> getString(Res.string.message_deleted, event.title)
            }
            snackbarHostState.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.onAction(CatalogAction.OnAddProduct(newProductTitle, newProductDescription))
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Text(stringResource(Res.string.action_add))
            }
        },
    ) { paddingValues ->
        CatalogContent(
            state = state,
            modifier = Modifier.padding(paddingValues),
            onAction = viewModel::onAction,
            onShowIntro = onShowIntro,
        )
    }
}

@Composable
private fun CatalogContent(
    state: CatalogState,
    onAction: (CatalogAction) -> Unit,
    onShowIntro: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        CatalogHeader(
            itemsCount = state.products.size,
            visitNumber = state.visitNumber,
            onRefresh = { onAction(CatalogAction.OnRefresh) },
            onShowIntro = onShowIntro,
        )

        CategoryChips(
            selected = state.selectedCategory,
            onSelect = { onAction(CatalogAction.OnSelectCategory(it)) },
        )

        if (state.isProgressVisible) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.outline,
            )
        } else {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        }

        if (state.products.isEmpty() && !state.isProgressVisible) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(Res.string.catalog_empty),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(state.products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onRaisePrice = { onAction(CatalogAction.OnRaisePrice(product)) },
                        onDelete = { onAction(CatalogAction.OnDeleteProduct(product)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(
    itemsCount: Int,
    visitNumber: Int,
    onRefresh: () -> Unit,
    onShowIntro: () -> Unit,
) {
    Column(modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.brand_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onShowIntro) {
                Text(stringResource(Res.string.action_show_intro))
            }
            TextButton(onClick = onRefresh) {
                Text(stringResource(Res.string.action_refresh))
            }
        }
        Text(
            text = stringResource(Res.string.catalog_title),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(Res.string.catalog_items_count, itemsCount) +
                "  ·  " + stringResource(Res.string.catalog_visit, visitNumber),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private val categoryTitles: Map<BoutiqueCategory, StringResource> = mapOf(
    BoutiqueCategory.FRAGRANCES to Res.string.category_fragrances,
    BoutiqueCategory.MENS_WATCHES to Res.string.category_mens_watches,
    BoutiqueCategory.WOMENS_WATCHES to Res.string.category_womens_watches,
    BoutiqueCategory.WOMENS_JEWELLERY to Res.string.category_womens_jewellery,
    BoutiqueCategory.WOMENS_BAGS to Res.string.category_womens_bags,
    BoutiqueCategory.SUNGLASSES to Res.string.category_sunglasses,
)

@Composable
private fun categoryTitle(slug: String): String {
    val category = BoutiqueCategory.fromSlug(slug) ?: return slug
    return stringResource(categoryTitles.getValue(category))
}

@Composable
private fun CategoryChips(
    selected: BoutiqueCategory?,
    onSelect: (BoutiqueCategory?) -> Unit,
) {
    val options: List<BoutiqueCategory?> = listOf(null) + BoutiqueCategory.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 12.dp),
    ) {
        items(options) { category ->
            val isSelected = category == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(category) },
                label = {
                    Text(
                        text = if (category == null) stringResource(Res.string.category_all)
                        else stringResource(categoryTitles.getValue(category))
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onRaisePrice: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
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
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = product.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = categoryTitle(product.category),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatPrice(product.price),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (product.discountPercentage >= 1.0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            shape = MaterialTheme.shapes.small,
                        ) {
                            Text(
                                text = "−${product.discountPercentage.roundToInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            if (product.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.product_rating, product.rating.toString()) +
                        "   " + stringResource(Res.string.product_in_stock, product.stock),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRaisePrice) {
                    Text(stringResource(Res.string.action_raise_price))
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(stringResource(Res.string.action_delete))
                }
            }
        }
    }
}

/** Квадратна монограма бренду в тонкій золотій рамці (замість фото товару). */
@Composable
private fun Monogram(text: String) {
    Box(
        modifier = Modifier
            .size(56.dp)
            .border(1.dp, MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/** 1250.0 -> "$1,250", 89.99 -> "$89.99" */
private fun formatPrice(price: Double): String {
    val cents = (price * 100).roundToLong()
    val whole = (cents / 100).toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    val fraction = (cents % 100).toInt()
    return if (fraction == 0) "\$$whole" else "\$$whole.${fraction.toString().padStart(2, '0')}"
}
