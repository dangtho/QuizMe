package com.dangtho.quizeme.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource

@Immutable
sealed interface UiText {
    data class Dynamic(val value: String) : UiText

    data class Resource(
        @param:StringRes val id: Int,
        val formatArgs: List<Any> = emptyList(),
    ) : UiText
}

@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Dynamic -> value
    is UiText.Resource -> stringResource(id, *formatArgs.toTypedArray())
}
