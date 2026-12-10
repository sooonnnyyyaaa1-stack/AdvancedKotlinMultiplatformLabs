package com.sofiia.luxuryboutique.presentation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import org.koin.compose.viewmodel.koinViewModel
import com.sofiia.luxuryboutique.presentation.catalog.CatalogScreen
import com.sofiia.luxuryboutique.presentation.login.LoginScreen
import com.sofiia.luxuryboutique.presentation.navigation.Catalog
import com.sofiia.luxuryboutique.presentation.navigation.Login
import com.sofiia.luxuryboutique.presentation.navigation.Onboarding
import com.sofiia.luxuryboutique.presentation.navigation.navConfig
import com.sofiia.luxuryboutique.presentation.onboarding.OnboardingScreen
import com.sofiia.luxuryboutique.presentation.theme.BoutiqueTheme

@Composable
fun App() {
    BoutiqueTheme {
        val appViewModel = koinViewModel<AppViewModel>()
        // Стек екранів: останній у списку — той, що зараз на екрані
        val backStack = rememberNavBackStack(navConfig, appViewModel.startDestination)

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
                        onFinishOnboarding = {
                            // Замінюємо знайомство на вхід, щоб «Назад» не повертав до слайдів
                            backStack.add(Login)
                            backStack.remove(Onboarding)
                        }
                    )
                }
                entry<Login> {
                    LoginScreen(
                        onSignedIn = {
                            backStack.add(Catalog)
                            backStack.remove(Login)
                        }
                    )
                }
                entry<Catalog> {
                    CatalogScreen(
                        onSignOut = {
                            backStack.add(Login)
                            backStack.remove(Catalog)
                        }
                    )
                }
            },
        )
    }
}
