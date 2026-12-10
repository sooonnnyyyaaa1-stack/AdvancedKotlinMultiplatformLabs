package com.sofiia.luxuryboutique.data.common.preferences

import com.russhwolf.settings.Settings

class AppPreferences(
    private val settings: Settings
) : Preferences {

    override var isOnboardingCompleted: Boolean
        get() = settings.getBoolean(PreferenceKey.ONBOARDING_COMPLETED.key, false)
        set(value) {
            settings.putBoolean(PreferenceKey.ONBOARDING_COMPLETED.key, value)
        }

    override var selectedCategory: String?
        get() = settings.getStringOrNull(PreferenceKey.SELECTED_CATEGORY.key)
        set(value) {
            if (value == null) {
                settings.remove(PreferenceKey.SELECTED_CATEGORY.key)
            } else {
                settings.putString(PreferenceKey.SELECTED_CATEGORY.key, value)
            }
        }

    override var launchCount: Int
        get() = settings.getInt(PreferenceKey.LAUNCH_COUNT.key, 0)
        set(value) {
            settings.putInt(PreferenceKey.LAUNCH_COUNT.key, value)
        }

    override fun cleanStorage() {
        settings.clear()
    }
}
