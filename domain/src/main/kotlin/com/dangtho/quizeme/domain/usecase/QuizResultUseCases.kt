package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.CURRENT_SCORING_VERSION
import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.SaveQuizResultResult
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.repository.QuizResultRepository

class SaveQuizResultUseCase(private val repository: QuizResultRepository) {
    suspend operator fun invoke(
        resultId: ResultId,
        quizTitle: String,
        result: PersonalityResult,
        scoringVersion: Int = CURRENT_SCORING_VERSION,
    ): SaveQuizResultResult {
        val history = QuizResultHistory(
            resultId = resultId,
            quizId = result.quizId,
            quizTitle = quizTitle,
            profile = HistoricalProfileSnapshot(
                id = result.profile.id,
                name = result.profile.name,
                emoji = result.profile.emoji,
                shortDescription = result.profile.shortDescription,
                longDescription = result.profile.longDescription,
                strengths = result.profile.strengths,
                weaknesses = result.profile.weaknesses,
                tags = result.profile.tags,
            ),
            matchPercentage = result.matchPercentage,
            dimensionScores = result.dimensionScores.map { score ->
                HistoricalDimensionScore(
                    dimensionId = score.dimension.id,
                    name = score.dimension.name,
                    emoji = score.dimension.emoji,
                    rawScore = score.rawScore,
                    normalizedScore = score.normalizedScore,
                    percentage = score.percentage,
                )
            },
            completedAt = result.completedAt,
            scoringVersion = scoringVersion,
        )
        return when (repository.saveResult(history)) {
            PersistenceOperationResult.Success -> SaveQuizResultResult.Saved(history)
            PersistenceOperationResult.Failure -> SaveQuizResultResult.NotSaved(history)
        }
    }
}

class GetQuizHistoryUseCase(private val repository: QuizResultRepository) {
    operator fun invoke() = repository.getResults()
}

class GetQuizResultByIdUseCase(private val repository: QuizResultRepository) {
    operator fun invoke(resultId: ResultId) = repository.getResult(resultId)
}

class DeleteQuizResultUseCase(private val repository: QuizResultRepository) {
    suspend operator fun invoke(resultId: ResultId) = repository.deleteResult(resultId)
}

class ClearQuizHistoryUseCase(private val repository: QuizResultRepository) {
    suspend operator fun invoke() = repository.clearResults()
}

class GetResultCountUseCase(private val repository: QuizResultRepository) {
    operator fun invoke() = repository.getResultCount()
}

class GetPlayedQuizCountUseCase(private val repository: QuizResultRepository) {
    operator fun invoke() = repository.getPlayedQuizCount()
}
