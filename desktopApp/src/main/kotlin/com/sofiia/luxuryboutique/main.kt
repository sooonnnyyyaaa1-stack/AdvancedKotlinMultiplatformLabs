package com.sofiia.luxuryboutique

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.sofiia.luxuryboutique.di.initKoin
import com.sofiia.luxuryboutique.presentation.App

fun main() = application {
    initKoin { printLogger() }
    Window(
        onCloseRequest = ::exitApplication,
        title = "Luxury Boutique",
    ) {
        App()
    }
}
