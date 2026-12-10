package com.sofiia.luxuryboutique.data.common.preferences

/** Налаштування користувача, які зберігаються між запусками (multiplatform-settings). */
interface Preferences {
    var isOnboardingCompleted: Boolean
    var selectedCategory: String?
    var launchCount: Int
    fun cleanStorage()
}
