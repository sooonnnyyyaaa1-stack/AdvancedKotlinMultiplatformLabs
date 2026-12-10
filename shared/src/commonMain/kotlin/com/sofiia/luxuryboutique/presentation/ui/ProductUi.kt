package com.sofiia.luxuryboutique.presentation.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.sofiia.luxuryboutique.domain.products.BoutiqueCategory
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.category_all
import com.sofiia.luxuryboutique.resources.category_fragrances
import com.sofiia.luxuryboutique.resources.category_mens_watches
import com.sofiia.luxuryboutique.resources.category_sunglasses
import com.sofiia.luxuryboutique.resources.category_womens_bags
import com.sofiia.luxuryboutique.resources.category_womens_jewellery
import com.sofiia.luxuryboutique.resources.category_womens_watches
import kotlin.math.roundToLong

// Спільні елементи інтерфейсу для товарів: назви категорій, чипи-фільтри, монограма, ціна.

internal val categoryTitles: Map<BoutiqueCategory, StringResource> = mapOf(
    BoutiqueCategory.FRAGRANCES to Res.string.category_fragrances,
    BoutiqueCategory.MENS_WATCHES to Res.string.category_mens_watches,
    BoutiqueCategory.WOMENS_WATCHES to Res.string.category_womens_watches,
    BoutiqueCategory.WOMENS_JEWELLERY to Res.string.category_womens_jewellery,
    BoutiqueCategory.WOMENS_BAGS to Res.string.category_womens_bags,
    BoutiqueCategory.SUNGLASSES to Res.string.category_sunglasses,
)

@Composable
internal fun categoryTitle(slug: String): String {
    val category = BoutiqueCategory.fromSlug(slug) ?: return slug
    return stringResource(categoryTitles.getValue(category))
}

@Composable
internal fun CategoryChips(
    selected: BoutiqueCategory?,
    onSelect: (BoutiqueCategory?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options: List<BoutiqueCategory?> = listOf(null) + BoutiqueCategory.entries
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.padding(bottom = 12.dp),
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

/** Квадратна монограма бренду в тонкій золотій рамці (замість фото товару). */
@Composable
internal fun Monogram(text: String, size: Dp = 56.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .border(1.dp, MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.small),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = if (size > 80.dp) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

/** 1250.0 -> "$1,250", 89.99 -> "$89.99" */
internal fun formatPrice(price: Double): String {
    val cents = (price * 100).roundToLong()
    val whole = (cents / 100).toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
    val fraction = (cents % 100).toInt()
    return if (fraction == 0) "\$$whole" else "\$$whole.${fraction.toString().padStart(2, '0')}"
}
