package com.dangtho.quizeme.presentation.catalog.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.dangtho.quizeme.features.R

@Composable
fun quizMetadata(questionCount: Int, estimatedMinutes: Int): String {
    val questions = pluralStringResource(
        R.plurals.quiz_question_count,
        questionCount,
        questionCount,
    )
    val duration = pluralStringResource(
        R.plurals.quiz_minute_count,
        estimatedMinutes,
        estimatedMinutes,
    )
    return stringResource(R.string.quiz_metadata, questions, duration)
}
