package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.data.local.database.model.HistoricalDimensionScoreDto
import com.dangtho.quizeme.data.local.database.model.HistoricalProfileSnapshotDto
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import java.time.Instant
import kotlinx.serialization.json.Json

private val snapshotJson = Json {
    ignoreUnknownKeys = false
    explicitNulls = false
}

fun QuizResultHistory.toEntity(json: Json = snapshotJson): QuizResultEntity = QuizResultEntity(
    resultId = resultId.value,
    quizId = quizId.value,
    profileId = profile.id.value,
    quizTitle = quizTitle,
    matchPercentage = matchPercentage,
    completedAtEpochMillis = completedAt.toEpochMilli(),
    scoringVersion = scoringVersion,
    profileSnapshotJson = json.encodeToString(
        HistoricalProfileSnapshotDto(
            name = profile.name,
            emoji = profile.emoji,
            shortDescription = profile.shortDescription,
            longDescription = profile.longDescription,
            strengths = profile.strengths,
            weaknesses = profile.weaknesses,
            tags = profile.tags,
        ),
    ),
    dimensionScoresJson = json.encodeToString(
        dimensionScores.map { score ->
            HistoricalDimensionScoreDto(
                dimensionId = score.dimensionId.value,
                name = score.name,
                emoji = score.emoji,
                rawScore = score.rawScore,
                normalizedScore = score.normalizedScore,
                percentage = score.percentage,
            )
        },
    ),
)

fun QuizResultEntity.toDomain(json: Json = snapshotJson): QuizResultHistory {
    val profileDto = json.decodeFromString<HistoricalProfileSnapshotDto>(profileSnapshotJson)
    val scoreDtos = json.decodeFromString<List<HistoricalDimensionScoreDto>>(dimensionScoresJson)
    return QuizResultHistory(
        resultId = ResultId(resultId),
        quizId = QuizId(quizId),
        quizTitle = quizTitle,
        profile = HistoricalProfileSnapshot(
            id = PersonalityProfileId(profileId),
            name = profileDto.name,
            emoji = profileDto.emoji,
            shortDescription = profileDto.shortDescription,
            longDescription = profileDto.longDescription,
            strengths = profileDto.strengths,
            weaknesses = profileDto.weaknesses,
            tags = profileDto.tags,
        ),
        matchPercentage = matchPercentage,
        dimensionScores = scoreDtos.map { score ->
            HistoricalDimensionScore(
                dimensionId = PersonalityDimensionId(score.dimensionId),
                name = score.name,
                emoji = score.emoji,
                rawScore = score.rawScore,
                normalizedScore = score.normalizedScore,
                percentage = score.percentage,
            )
        },
        completedAt = Instant.ofEpochMilli(completedAtEpochMillis),
        scoringVersion = scoringVersion,
    )
}

fun FavoriteQuiz.toEntity() = FavoriteQuizEntity(quizId.value, createdAt.toEpochMilli())

fun FavoriteQuizEntity.toDomain() = FavoriteQuiz(
    quizId = QuizId(quizId),
    createdAt = Instant.ofEpochMilli(createdAtEpochMillis),
)
