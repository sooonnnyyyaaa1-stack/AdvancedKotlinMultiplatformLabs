package com.sofiia.luxuryboutique.presentation.ui

import androidx.compose.ui.tooling.preview.Preview

/**
 * Прев'ю одного екрана в чотирьох розмірах вікна, щоб у Android Studio
 * одразу бачити всі варіанти адаптивної розмітки.
 */
@Preview(name = "1. Телефон", widthDp = 393, heightDp = 852)
@Preview(name = "2. Телефон у ландшафті", widthDp = 852, heightDp = 393)
@Preview(name = "3. Планшет у портреті", widthDp = 800, heightDp = 1280)
@Preview(name = "4. Планшет у ландшафті / ПК", widthDp = 1280, heightDp = 800)
annotation class PreviewWindowSizes
