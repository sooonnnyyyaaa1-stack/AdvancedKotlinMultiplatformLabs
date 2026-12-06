package com.sofiia.luxurywine

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.sofiia.luxurywine.di.initKoin
import com.sofiia.luxurywine.presentation.App

fun main() = application {
    initKoin { printLogger() }
    Window(
        onCloseRequest = ::exitApplication,
        title = "LuxuryWine",
    ) {
        App()
    }
}
