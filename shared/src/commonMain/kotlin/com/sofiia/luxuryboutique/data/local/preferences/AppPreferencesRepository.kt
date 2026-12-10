package com.sofiia.luxuryboutique.data.local.preferences

import com.russhwolf.settings.Settings
import com.sofiia.luxuryboutique.domain.preferences.PreferencesRepository

/**
 * Зберігає налаштування за допомогою multiplatform-settings.
 * Сховище обирається під платформу: SharedPreferences (Android), NSUserDefaults (iOS),
 * java.util.prefs (Desktop), localStorage (Web).
 */
internal class AppPreferencesRepository(
    private val settings: Settings,
) : PreferencesRepository {

    override fun isOnboardingPassed(): Boolean {
        return settings.getBoolean(PreferenceKey.IS_ONBOARDING_PASSED.key, false)
    }

    override fun setOnboardingPassed(passed: Boolean) {
        settings.putBoolean(PreferenceKey.IS_ONBOARDING_PASSED.key, passed)
    }

    override fun getSelectedCategory(): String? {
        return settings.getStringOrNull(PreferenceKey.SELECTED_CATEGORY.key)
    }

    override fun setSelectedCategory(slug: String?) {
        if (slug == null) {
            settings.remove(PreferenceKey.SELECTED_CATEGORY.key)
        } else {
            settings.putString(PreferenceKey.SELECTED_CATEGORY.key, slug)
        }
    }

    override fun getVisitCount(): Int {
        return settings.getInt(PreferenceKey.VISIT_COUNT.key, 0)
    }

    override fun setVisitCount(count: Int) {
        settings.putInt(PreferenceKey.VISIT_COUNT.key, count)
    }
}
