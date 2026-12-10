package com.sofiia.luxuryboutique.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import co.touchlab.kermit.Logger
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.presentation.catalog.CatalogScreen
import com.sofiia.luxuryboutique.presentation.home.HomeScreen
import com.sofiia.luxuryboutique.presentation.login.LoginScreen
import com.sofiia.luxuryboutique.presentation.navigation.Catalog
import com.sofiia.luxuryboutique.presentation.navigation.Home
import com.sofiia.luxuryboutique.presentation.navigation.Login
import com.sofiia.luxuryboutique.presentation.navigation.Onboarding
import com.sofiia.luxuryboutique.presentation.navigation.navConfig
import com.sofiia.luxuryboutique.presentation.onboarding.OnboardingScreen
import com.sofiia.luxuryboutique.presentation.theme.BoutiqueTheme

@Composable
fun App() {
    BoutiqueTheme {
        val appViewModel = koinViewModel<AppViewModel>()
        val startDestination by appViewModel.startDestination.collectAsStateWithLifecycle()

        // Поки визначаємо стартовий екран — показуємо порожній фон
        when (val start = startDestination) {
            null -> Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
            else -> AppNavigation(appViewModel = appViewModel, startDestination = start)
        }
    }
}

@Composable
private fun AppNavigation(
    appViewModel: AppViewModel,
    startDestination: NavKey,
) {
    // Стек екранів: останній у списку — той, що зараз на екрані
    val backStack = rememberNavBackStack(navConfig, startDestination)

    // Якщо оновити токени не вдалося — сесію завершено, повертаємо на вхід
    LaunchedEffect(Unit) {
        appViewModel.sessionExpired.collect {
            Logger.withTag("App").w { "Session expired, navigating to Login" }
            backStack.replaceAllWith(Login)
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // кожен екран отримує власні ViewModel, які знищуються разом з ним
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<Onboarding> {
                OnboardingScreen(
                    // Замінюємо знайомство на вхід, щоб «Назад» не повертав до слайдів
                    onFinishOnboarding = { backStack.replaceAllWith(Login) }
                )
            }
            entry<Login> {
                LoginScreen(
                    // Після успішного входу — на домашню сторінку, вхід зі стеку прибираємо
                    onSignedIn = { backStack.replaceAllWith(Home) }
                )
            }
            entry<Home> {
                HomeScreen(
                    onOpenCatalog = { backStack.add(Catalog) },
                    onSignedOut = { backStack.replaceAllWith(Login) },
                )
            }
            entry<Catalog> {
                CatalogScreen(
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        },
    )
}

/** Робить [key] єдиним екраном у стеку (кнопка «Назад» після цього закриє застосунок). */
private fun MutableList<NavKey>.replaceAllWith(key: NavKey) {
    if (size == 1 && first() == key) return
    // Обидві зміни відбуваються до наступного перемальовування, тож стек не буває порожнім на екрані
    clear()
    add(key)
}
