package com.dangtho.quizeme.presentation.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class SupportedLanguageTest {
    @Test
    fun supportedTagsResolveToMatchingLanguage() {
        assertEquals(
            SupportedLanguage.Vietnamese,
            SupportedLanguage.fromLanguageTag("vi"),
        )
        assertEquals(
            SupportedLanguage.English,
            SupportedLanguage.fromLanguageTag("en"),
        )
    }

    @Test
    fun unsupportedTagFallsBackToVietnamese() {
        assertEquals(
            SupportedLanguage.Vietnamese,
            SupportedLanguage.fromLanguageTag("fr"),
        )
    }
}
