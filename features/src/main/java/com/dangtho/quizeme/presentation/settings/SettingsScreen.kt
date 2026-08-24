package com.dangtho.quizeme.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.features.R

enum class SupportedLanguage(
    val languageTag: String,
    @param:StringRes val labelRes: Int,
) {
    Vietnamese("vi", R.string.language_vietnamese),
    English("en", R.string.language_english),
    ;

    companion object {
        fun fromLanguageTag(languageTag: String): SupportedLanguage =
            entries.firstOrNull { it.languageTag == languageTag } ?: Vietnamese
    }
}

@Composable
fun SettingsRoute(
    selectedLanguageTag: String,
    onLanguageSelected: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsScreen(
        selectedLanguage = SupportedLanguage.fromLanguageTag(selectedLanguageTag),
        onLanguageSelected = { onLanguageSelected(it.languageTag) },
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun SettingsScreen(
    selectedLanguage: SupportedLanguage,
    onLanguageSelected: (SupportedLanguage) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 720.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
        ) {
            VibeIconButton(
                icon = VibeIcons.Back,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
            )
            Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = stringResource(R.string.settings_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
                Text(
                    text = stringResource(R.string.settings_language_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.settings_language_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(modifier = Modifier.selectableGroup()) {
                    SupportedLanguage.entries.forEachIndexed { index, language ->
                        LanguageRow(
                            language = language,
                            selected = language == selectedLanguage,
                            onClick = { onLanguageSelected(language) },
                        )
                        if (index != SupportedLanguage.entries.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = VibeSpacing.lg),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageRow(
    language: SupportedLanguage,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(horizontal = VibeSpacing.lg, vertical = VibeSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = stringResource(language.labelRes),
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@VibePreview
@Composable
private fun SettingsScreenPreview() {
    VibeCheckTheme {
        SettingsScreen(
            selectedLanguage = SupportedLanguage.Vietnamese,
            onLanguageSelected = {},
            onBack = {},
        )
    }
}
