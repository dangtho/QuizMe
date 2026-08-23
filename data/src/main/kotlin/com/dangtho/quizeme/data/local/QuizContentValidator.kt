package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.data.local.model.QuizDto
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizStatus

class QuizContentValidator {
    fun isValid(catalog: QuizCatalogDto): Boolean {
        if (catalog.profileSets.isEmpty() || catalog.profileSets.map { it.id }.hasDuplicates()) {
            return false
        }
        if (catalog.quizzes.map { it.id }.hasDuplicates()) return false
        if (catalog.quizzes.flatMap { it.questions }.map { it.id }.hasDuplicates()) return false
        if (!catalog.profileSets.all(::isValidProfileSet)) return false
        val profileSets = catalog.profileSets.associateBy { it.id }
        return catalog.quizzes.all { quiz ->
            val profileSet = profileSets[quiz.scoring.profileSetId] ?: return@all false
            isValidQuiz(quiz, profileSet.dimensions.map { it.id }.toSet())
        }
    }

    private fun isValidProfileSet(
        profileSet: com.dangtho.quizeme.data.local.model.ProfileSetDto,
    ): Boolean {
        if (profileSet.id.isBlank() || profileSet.dimensions.isEmpty()) return false
        if (profileSet.dimensions.map { it.id }.hasDuplicates()) return false
        if (profileSet.dimensions.any { it.id.isBlank() || it.name.isBlank() || it.emoji.isBlank() }) {
            return false
        }
        if (profileSet.profiles.size < 2 || profileSet.profiles.map { it.id }.hasDuplicates()) {
            return false
        }
        val dimensionIds = profileSet.dimensions.map { it.id }.toSet()
        val fallbackProfiles = profileSet.profiles.filter { it.isFallback }
        if (
            fallbackProfiles.size != 1 ||
            fallbackProfiles.single().id != profileSet.fallbackProfileId
        ) {
            return false
        }
        return profileSet.profiles.all { profile ->
            profile.id.isNotBlank() && profile.name.isNotBlank() && profile.emoji.isNotBlank() &&
                profile.shortDescription.isNotBlank() && profile.longDescription.isNotBlank() &&
                profile.strengths.isNotEmpty() && profile.strengths.none(String::isBlank) &&
                profile.weaknesses.isNotEmpty() && profile.weaknesses.none(String::isBlank) &&
                profile.tags.none(String::isBlank) && profile.matchRules.isNotEmpty() &&
                profile.matchRules.map { it.dimension }.let { !it.hasDuplicates() } &&
                profile.matchRules.all { rule ->
                    rule.dimension in dimensionIds &&
                        rule.minPercentage in 0..100 &&
                        rule.maxPercentage in 0..100 &&
                        rule.minPercentage <= rule.maxPercentage &&
                        rule.targetPercentage in rule.minPercentage..rule.maxPercentage &&
                        rule.weight > 0
                }
        }
    }

    private fun isValidQuiz(quiz: QuizDto, profileDimensionIds: Set<String>): Boolean {
        if (quiz.id.isBlank() || quiz.title.isBlank() || quiz.description.isBlank()) return false
        if (quiz.thumbnailKey.isBlank() || quiz.estimatedTimeSeconds <= 0) return false
        if (quiz.popularityScore < 0 || quiz.trendingScore < 0) return false
        if (runCatching { java.time.Instant.parse(quiz.createdAt) }.isFailure) return false
        if (quiz.tags.any(String::isBlank)) return false
        if (quiz.category.toQuizCategory() == null || quiz.status.toQuizStatus() == null) return false
        if (quiz.questions.isEmpty() || quiz.questions.map { it.id }.hasDuplicates()) return false
        val ranges = quiz.scoring.dimensionRanges
        if (
            quiz.scoring.profileSetId.isBlank() ||
            ranges.map { it.dimension }.hasDuplicates() ||
            ranges.map { it.dimension }.toSet() != profileDimensionIds ||
            ranges.any { it.minScore >= it.maxScore }
        ) {
            return false
        }

        val orders = quiz.questions.map { it.order }
        if (orders.any { it <= 0 } || orders.hasDuplicates()) return false
        if (orders.sorted() != (1..orders.size).toList()) return false

        return quiz.questions.all { question ->
            question.id.isNotBlank() &&
                question.text.isNotBlank() &&
                question.options.size >= 2 &&
                !question.options.map { it.id }.hasDuplicates() &&
                question.options.all { option ->
                    option.id.isNotBlank() && option.text.isNotBlank() &&
                        option.scores.isNotEmpty() &&
                        !option.scores.map { it.dimension }.hasDuplicates() &&
                        option.scores.all { it.dimension in profileDimensionIds }
                }
        }
    }
}

internal fun String.toQuizCategory(): QuizCategory? = when (uppercase()) {
    "PERSONALITY" -> QuizCategory.Personality
    "LOVE" -> QuizCategory.Love
    "DEVELOPER" -> QuizCategory.Developer
    "SURVIVAL" -> QuizCategory.Survival
    "MONEY" -> QuizCategory.Money
    "FUNNY" -> QuizCategory.Funny
    else -> null
}

internal fun String.toQuizStatus(): QuizStatus? = when (uppercase()) {
    "FEATURED" -> QuizStatus.Featured
    "PUBLISHED" -> QuizStatus.Published
    "HIDDEN" -> QuizStatus.Hidden
    else -> null
}

private fun <T> List<T>.hasDuplicates(): Boolean = size != toSet().size
