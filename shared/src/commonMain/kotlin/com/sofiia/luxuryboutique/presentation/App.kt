package com.sofiia.luxuryboutique.presentation

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import co.touchlab.kermit.Logger
import org.koin.compose.koinInject
import com.sofiia.luxuryboutique.data.common.preferences.Preferences
import com.sofiia.luxuryboutique.presentation.catalog.CatalogScreen
import com.sofiia.luxuryboutique.presentation.onboarding.OnboardingScreen
import com.sofiia.luxuryboutique.presentation.theme.BoutiqueTheme

@Composable
fun App() {
    BoutiqueTheme {
        val preferences = koinInject<Preferences>()
        // Знайомство показуємо лише при першому запуску — прапорець зберігається в налаштуваннях
        var showOnboarding by remember { mutableStateOf(!preferences.isOnboardingCompleted) }

        Crossfade(targetState = showOnboarding) { isOnboarding ->
            if (isOnboarding) {
                OnboardingScreen(
                    onFinished = {
                        preferences.isOnboardingCompleted = true
                        showOnboarding = false
                    }
                )
            } else {
                CatalogScreen(
                    onShowIntro = {
                        Logger.withTag("App").i { "Intro requested from catalog" }
                        showOnboarding = true
                    }
                )
            }
        }
    }
}
