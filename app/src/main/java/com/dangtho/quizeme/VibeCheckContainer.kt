package com.dangtho.quizeme

import android.content.Context
import com.dangtho.quizeme.data.local.AssetQuizContentReader
import com.dangtho.quizeme.data.local.JsonQuizLocalDataSource
import com.dangtho.quizeme.data.repository.QuizRepositoryImpl
import com.dangtho.quizeme.domain.usecase.FilterQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase

class VibeCheckContainer(context: Context) {
    private val repository = QuizRepositoryImpl(
        localDataSource = JsonQuizLocalDataSource(
            contentReader = AssetQuizContentReader(context.assets),
        ),
    )

    val getQuizzes = GetQuizzesUseCase(repository)
    val getQuizById = GetQuizByIdUseCase(repository)
    val filterQuizzesByCategory = FilterQuizzesByCategoryUseCase()
    val searchQuizzes = SearchQuizzesUseCase()
    val generatePersonalityResult = GeneratePersonalityResultUseCase(repository)
}
