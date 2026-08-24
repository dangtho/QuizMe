package com.dangtho.quizeme.locale

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

object AppLocaleManager {
    const val VIETNAMESE = "vi"
    const val ENGLISH = "en"

    private val supportedLanguages = setOf(VIETNAMESE, ENGLISH)

    fun currentLanguageTag(context: Context): String {
        val requestedLanguage = AppCompatDelegate.getApplicationLocales()
            .takeUnless(LocaleListCompat::isEmpty)
            ?.get(0)
            ?.language
        val resolvedLanguage = requestedLanguage
            ?: context.resources.configuration.locales.get(0).language
        return resolvedLanguage.takeIf(supportedLanguages::contains) ?: VIETNAMESE
    }

    fun setLanguage(languageTag: String) {
        require(languageTag in supportedLanguages) { "Unsupported app language" }
        if (AppCompatDelegate.getApplicationLocales().toLanguageTags() == languageTag) return
        AppCompatDelegate.setApplicationLocales(
            LocaleListCompat.forLanguageTags(languageTag),
        )
    }
}
