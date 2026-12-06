package com.sofiia.luxurywine.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxurywine.data.wines.model.responses.Wine
import com.sofiia.luxurywine.presentation.ui.ObserveEvents
import kotlin.math.roundToLong

private val Burgundy = Color(0xFF6B1426)
private val Gold = Color(0xFFD4AF6A)
private val DarkWine = Color(0xFF1C0F13)
private val CardWine = Color(0xFF2A161C)

private val WineColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = DarkWine,
    secondary = Burgundy,
    onSecondary = Color.White,
    background = DarkWine,
    onBackground = Color(0xFFF3E9DC),
    surface = CardWine,
    onSurface = Color(0xFFF3E9DC),
    error = Color(0xFFFF8A80),
)

@Composable
fun App(
    viewModel: AppViewModel = koinViewModel(),
) {
    MaterialTheme(colorScheme = WineColorScheme) {

        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        val state by viewModel.state.collectAsStateWithLifecycle()

        ObserveEvents(viewModel.events) { event ->
            val message = when (event) {
                is AppEvent.ShowGetErrorSnackbar -> "Не вдалося завантажити каталог. ${event.errorMessage}"
                is AppEvent.ShowPostErrorSnackbar -> "Не вдалося додати вино. ${event.errorMessage}"
                is AppEvent.ShowPutErrorSnackbar -> "Не вдалося оновити вино. ${event.errorMessage}"
                is AppEvent.ShowDeleteErrorSnackbar -> "Не вдалося видалити вино. ${event.errorMessage}"
                is AppEvent.ShowSuccessSnackbar -> event.message
            }
            showSnackbar(coroutineScope, snackbarHostState, message)
        }

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { paddingValues ->
            AppContent(
                modifier = Modifier.padding(paddingValues),
                state = state,
                onRefresh = { viewModel.onAction(AppAction.OnFetchWines) },
                onAdd = { viewModel.onAction(AppAction.OnCreateWine) },
                onEdit = { viewModel.onAction(AppAction.OnUpdateWine(it)) },
                onDelete = { viewModel.onAction(AppAction.OnDeleteWine(it)) }
            )
        }
    }
}

private fun showSnackbar(
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    message: String
) {
    scope.launch {
        snackbarHostState.showSnackbar(
            message = message,
            duration = SnackbarDuration.Short
        )
    }
}

@Composable
private fun AppContent(
    state: AppState,
    onRefresh: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (Wine) -> Unit,
    onDelete: (Wine) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Luxury Wine",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Колекційні вина та елітні міцні напої",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onRefresh
            ) {
                Text("Оновити каталог")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                modifier = Modifier.weight(1f),
                onClick = onAdd
            ) {
                Text("Додати вино")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (state.isProgressVisible) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else {
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.wines, key = { it.id }) { wine ->
                WineCard(
                    wine = wine,
                    onEdit = { onEdit(wine) },
                    onDelete = { onDelete(wine) }
                )
            }
        }
    }
}

@Composable
private fun WineCard(
    wine: Wine,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wine.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = wine.producer,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatPrice(wine.price),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = listOf(
                    wine.category,
                    wine.country,
                    if (wine.vintage > 0) wine.vintage.toString() else "без року",
                    "${wine.volumeMl} мл",
                    "${wine.alcohol}%"
                ).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall
            )

            if (wine.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = wine.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = "★ ${wine.rating}   ·   На складі: ${wine.stock}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = onEdit) {
                    Text("+10% ціна")
                }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Видалити")
                }
            }
        }
    }
}

/** 1250.0 -> "$1 250", 1375.5 -> "$1 375.50" */
private fun formatPrice(price: Double): String {
    val cents = (price * 100).roundToLong()
    val whole = (cents / 100).toString()
        .reversed()
        .chunked(3)
        .joinToString(" ")
        .reversed()
    val fraction = (cents % 100).toInt()
    return if (fraction == 0) "\$$whole" else "\$$whole.${fraction.toString().padStart(2, '0')}"
}

@Preview
@Composable
private fun AppContentPreview() {
    MaterialTheme(colorScheme = WineColorScheme) {
        AppContent(
            state = AppState(
                wines = listOf(
                    Wine(
                        id = 1,
                        name = "Château Margaux",
                        producer = "Château Margaux",
                        category = "Червоне вино",
                        country = "Франція",
                        vintage = 2015,
                        alcohol = 13.5,
                        price = 1250.0,
                        rating = 4.9,
                        stock = 6
                    )
                )
            ),
            onRefresh = {}, onAdd = {}, onEdit = {}, onDelete = {}
        )
    }
}
