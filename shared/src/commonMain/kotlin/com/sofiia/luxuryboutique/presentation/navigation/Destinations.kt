package com.sofiia.luxuryboutique.presentation.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/** Екрани застосунку — ключі для Navigation 3. */
@Serializable
internal data object Onboarding : NavKey

@Serializable
internal data object Login : NavKey

@Serializable
internal data object Home : NavKey

@Serializable
internal data object Catalog : NavKey

/** Опис ключів для збереження стеку навігації (наприклад, при повороті екрана). */
internal val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(Onboarding::class, Onboarding.serializer())
            subclass(Login::class, Login.serializer())
            subclass(Home::class, Home.serializer())
            subclass(Catalog::class, Catalog.serializer())
        }
    }
}
