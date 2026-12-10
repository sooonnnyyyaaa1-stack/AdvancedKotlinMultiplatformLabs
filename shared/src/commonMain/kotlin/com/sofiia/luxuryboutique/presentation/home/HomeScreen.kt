package com.sofiia.luxuryboutique.presentation.home

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.presentation.ui.ObserveEvents
import com.sofiia.luxuryboutique.resources.Res
import com.sofiia.luxuryboutique.resources.action_sign_out
import com.sofiia.luxuryboutique.resources.brand_label
import com.sofiia.luxuryboutique.resources.home_error_profile
import com.sofiia.luxuryboutique.resources.home_open_catalog
import com.sofiia.luxuryboutique.resources.home_refresh_profile
import com.sofiia.luxuryboutique.resources.home_subtitle
import com.sofiia.luxuryboutique.resources.home_title
import com.sofiia.luxuryboutique.resources.home_title_anonymous

/** Домашня сторінка, на яку потрапляє користувач після успішного входу. */
@Composable
internal fun HomeScreen(
    onOpenCatalog: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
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
            onAction = viewModel::onAction,
            modifier = Modifier
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues),
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gold = MaterialTheme.colorScheme.secondary
    Box(modifier = modifier.fillMaxSize()) {
        if (state.isProfileLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                color = gold,
                trackColor = MaterialTheme.colorScheme.outline,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .border(1.dp, gold, CircleShape)
                    .padding(6.dp)
                    .border(1.dp, gold.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = state.user?.firstName?.take(1)?.uppercase() ?: "LB",
                    style = MaterialTheme.typography.headlineLarge,
                    color = gold,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(Res.string.brand_label),
                style = MaterialTheme.typography.labelSmall,
                color = gold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = state.user?.firstName
                    ?.takeIf { it.isNotBlank() }
                    ?.let { stringResource(Res.string.home_title, it) }
                    ?: stringResource(Res.string.home_title_anonymous),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(modifier = Modifier.width(48.dp), thickness = 1.dp, color = gold)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(Res.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(36.dp))
            Button(
                onClick = { onAction(HomeAction.OnOpenCatalog) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(stringResource(Res.string.home_open_catalog).uppercase(), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = { onAction(HomeAction.OnRefreshProfile) },
                enabled = !state.isProfileLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(stringResource(Res.string.home_refresh_profile).uppercase(), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(onClick = { onAction(HomeAction.OnSignOut) }) {
                Text(
                    text = stringResource(Res.string.action_sign_out),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
