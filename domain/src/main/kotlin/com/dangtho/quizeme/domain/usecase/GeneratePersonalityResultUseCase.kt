package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.engine.ResultEngine
import com.dangtho.quizeme.domain.engine.ScoringEngine
import com.dangtho.quizeme.domain.model.PersonalityResultGenerationFailure
import com.dangtho.quizeme.domain.model.PersonalityResultGenerationResult
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.model.ResultEngineResult
import com.dangtho.quizeme.domain.model.ScoringEngineResult
import com.dangtho.quizeme.domain.repository.QuizRepository

class GeneratePersonalityResultUseCase(
    private val repository: QuizRepository,
    private val scoringEngine: ScoringEngine = ScoringEngine(),
    private val resultEngine: ResultEngine = ResultEngine(),
) {
    suspend operator fun invoke(completion: QuizCompleted): PersonalityResultGenerationResult {
        val quiz = when (val result = repository.getQuizById(completion.quizId)) {
            is QuizCatalogResult.Success -> result.value
            is QuizCatalogResult.Failure -> return result.error.toGenerationFailure()
        }
        val configuration =
            when (val result = repository.getScoringConfigurationByQuizId(completion.quizId)) {
                is QuizCatalogResult.Success -> result.value
                is QuizCatalogResult.Failure -> return result.error.toGenerationFailure()
            }
        val scoring = when (val result = scoringEngine.score(quiz, completion.answers, configuration)) {
            is ScoringEngineResult.Success -> result.value
            is ScoringEngineResult.Failure -> return failure(
                PersonalityResultGenerationFailure.ScoringFailed,
            )
        }
        return when (
            val result = resultEngine.match(
                scoringResult = scoring,
                profiles = configuration.profiles,
                fallbackProfileId = configuration.fallbackProfileId,
                completedAt = completion.completedAt,
            )
        ) {
            is ResultEngineResult.Success -> PersonalityResultGenerationResult.Success(result.value)
            is ResultEngineResult.Failure -> failure(
                PersonalityResultGenerationFailure.ResultMatchingFailed,
            )
        }
    }

    private fun QuizCatalogError.toGenerationFailure() = failure(
        when (this) {
            is QuizCatalogError.QuizNotFound -> PersonalityResultGenerationFailure.QuizNotFound
            QuizCatalogError.ContentUnavailable,
            QuizCatalogError.ContentParseError,
            -> PersonalityResultGenerationFailure.ContentUnavailable
            QuizCatalogError.InvalidQuizData -> PersonalityResultGenerationFailure.InvalidContent
            QuizCatalogError.Unknown -> PersonalityResultGenerationFailure.Unknown
        },
    )

    private fun failure(reason: PersonalityResultGenerationFailure) =
        PersonalityResultGenerationResult.Failure(reason)
}
