package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import com.sofiia.luxuryboutique.data.products.model.responses.Product
import com.sofiia.luxuryboutique.presentation.ui.Monogram
import com.sofiia.luxuryboutique.presentation.ui.categoryTitle
import com.sofiia.luxuryboutique.presentation.ui.formatPrice
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.action_back
import com.sofiia.luxuryboutique.resources.detail_availability
import com.sofiia.luxuryboutique.resources.detail_description
import com.sofiia.luxuryboutique.resources.detail_details
import com.sofiia.luxuryboutique.resources.detail_returns
import com.sofiia.luxuryboutique.resources.detail_select_hint
import com.sofiia.luxuryboutique.resources.detail_shipping
import com.sofiia.luxuryboutique.resources.detail_sku
import com.sofiia.luxuryboutique.resources.detail_warranty
import com.sofiia.luxuryboutique.resources.product_in_stock
import com.sofiia.luxuryboutique.resources.product_rating
import kotlin.math.roundToInt

/** Панель деталей вибраного товару. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProductDetail(
    product: Product,
    showBackButton: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gold = MaterialTheme.colorScheme.secondary
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 16.dp),
    ) {
        // На телефоні деталі відкриваються замість списку — потрібна кнопка «Назад»
        if (showBackButton) {
            TextButton(onClick = onBack) { Text("← " + stringResource(Res.string.action_back)) }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Monogram(text = (product.brand ?: product.title).take(1).uppercase(), size = 112.dp)
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = (product.brand ?: categoryTitle(product.category)).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = gold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = product.title,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = categoryTitle(product.category) + "  ·  " +
                stringResource(Res.string.product_rating, product.rating.toString()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = formatPrice(product.price),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (product.discountPercentage >= 1.0) {
                Spacer(modifier = Modifier.padding(start = 12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = "−${product.discountPercentage.roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle(stringResource(Res.string.detail_description))
        Text(
            text = product.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (product.tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                product.tags.forEach { tag ->
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        SectionTitle(stringResource(Res.string.detail_details))
        InfoRow(
            label = stringResource(Res.string.detail_availability),
            value = listOf(
                product.availabilityStatus,
                stringResource(Res.string.product_in_stock, product.stock),
            ).filter { it.isNotBlank() }.joinToString(" · "),
        )
        InfoRow(stringResource(Res.string.detail_warranty), product.warrantyInformation)
        InfoRow(stringResource(Res.string.detail_shipping), product.shippingInformation)
        InfoRow(stringResource(Res.string.detail_returns), product.returnPolicy)
        InfoRow(stringResource(Res.string.detail_sku), product.sku)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary,
    )
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun InfoRow(label: String, value: String) {
    if (value.isBlank()) return
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

/** Порожня панель деталей на широкому екрані, поки товар не вибрано. */
@Composable
internal fun EmptyDetail(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Monogram(text = "LB", size = 96.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(Res.string.detail_select_hint),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 280.dp),
            )
        }
    }
}
