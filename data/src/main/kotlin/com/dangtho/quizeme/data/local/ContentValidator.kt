package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.ContentBundleDto
import com.dangtho.quizeme.data.local.model.ProfileSetDto
import com.dangtho.quizeme.data.local.model.QuizDto
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizStatus
import java.time.Instant

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val errors: List<ContentValidationError>) : ValidationResult
}

data class ContentValidationError(
    val contentId: String,
    val location: String,
    val errorCode: ContentValidationErrorCode,
    val message: String,
)

enum class ContentValidationErrorCode {
    UNSUPPORTED_SCHEMA,
    INVALID_VERSION,
    MALFORMED_ID,
    MISSING_REQUIRED_FIELD,
    DUPLICATE_ID,
    DUPLICATE_ORDER,
    DUPLICATE_TEXT,
    INVALID_REFERENCE,
    INVALID_RANGE,
    INVALID_STATUS,
    INVALID_QUESTION_COUNT,
    INVALID_ANSWER_COUNT,
    INVALID_SCORE_COVERAGE,
    MANIFEST_MISMATCH,
}

class ContentValidator {
    fun validate(content: ContentBundleDto): ValidationResult {
        val errors = buildList {
            validateManifest(content, this)
            validateCategories(content, this)
            validateProfileSets(content, this)
            validateQuizzes(content, this)
        }
        return if (errors.isEmpty()) ValidationResult.Valid else ValidationResult.Invalid(errors)
    }

    private fun validateManifest(content: ContentBundleDto, errors: MutableList<ContentValidationError>) {
        val manifest = content.manifest
        if (manifest.schemaVersion != SUPPORTED_SCHEMA_VERSION) {
            errors.add("manifest", "schemaVersion", ContentValidationErrorCode.UNSUPPORTED_SCHEMA, "Unsupported schema version")
        }
        if (!manifest.contentVersion.isSemanticVersion()) {
            errors.add("manifest", "contentVersion", ContentValidationErrorCode.INVALID_VERSION, "Content version must use MAJOR.MINOR.PATCH")
        }
        if (manifest.locale.isBlank()) errors.required("manifest", "locale")
        errors.duplicates("manifest", "quizzes.id", manifest.quizzes.map { it.id })
        errors.duplicates("manifest", "quizzes.file", manifest.quizzes.map { it.file })
        val quizzesById = content.quizzes.associateBy { it.id }
        manifest.quizzes.forEachIndexed { index, entry ->
            val location = "quizzes[$index]"
            if (entry.id.isBlank()) errors.required("manifest", "$location.id")
            else if (!entry.id.isStableId()) errors.id(entry.id, "$location.id")
            if (entry.file.isBlank() || entry.file.startsWith('/') || ".." in entry.file.split('/')) {
                errors.add(entry.id, "$location.file", ContentValidationErrorCode.INVALID_REFERENCE, "Quiz file must be a relative content path")
            }
            if (!entry.version.isSemanticVersion()) errors.version(entry.id, "$location.version")
            if (entry.status !in PUBLICATION_STATUSES) errors.status(entry.id, "$location.status")
            val quiz = quizzesById[entry.id]
            if (quiz == null || quiz.contentVersion != entry.version || quiz.status != entry.status) {
                errors.add(entry.id, location, ContentValidationErrorCode.MANIFEST_MISMATCH, "Manifest metadata must match the loaded quiz")
            }
        }
        if (manifest.quizzes.map { it.id }.toSet() != content.quizzes.map { it.id }.toSet()) {
            errors.add("manifest", "quizzes", ContentValidationErrorCode.MANIFEST_MISMATCH, "Manifest must list every quiz exactly once")
        }
    }

    private fun validateCategories(content: ContentBundleDto, errors: MutableList<ContentValidationError>) {
        errors.duplicates("categories", "id", content.categories.map { it.id })
        errors.duplicateOrders("categories", content.categories.map { it.order })
        content.categories.forEachIndexed { index, category ->
            val location = "categories[$index]"
            if (category.id.isBlank()) errors.required("categories", "$location.id")
            else if (!category.id.isStableId()) errors.id(category.id, "$location.id")
            if (category.name.isBlank()) errors.required(category.id, "$location.name")
            if (category.icon.isBlank()) errors.required(category.id, "$location.icon")
            else if (!category.icon.isStableId()) errors.id(category.id, "$location.icon")
            if (category.description.isBlank()) errors.required(category.id, "$location.description")
            if (category.order <= 0) errors.add(category.id, "$location.order", ContentValidationErrorCode.INVALID_RANGE, "Category order must be positive")
            if (category.id.toQuizCategory() == null) errors.add(category.id, location, ContentValidationErrorCode.INVALID_REFERENCE, "Category has no supported domain identifier")
        }
    }

    private fun validateProfileSets(content: ContentBundleDto, errors: MutableList<ContentValidationError>) {
        errors.duplicates("profileSets", "id", content.profileSets.map { it.id })
        content.profileSets.forEach { profileSet -> validateProfileSet(profileSet, errors) }
    }

    private fun validateProfileSet(profileSet: ProfileSetDto, errors: MutableList<ContentValidationError>) {
        if (profileSet.id.isBlank()) errors.required("profileSets", "id")
        else if (!profileSet.id.isStableId()) errors.id(profileSet.id, "id")
        errors.duplicates(profileSet.id, "dimensions.id", profileSet.dimensions.map { it.id })
        errors.duplicates(profileSet.id, "profiles.id", profileSet.profiles.map { it.id })
        if (profileSet.dimensions.isEmpty()) errors.required(profileSet.id, "dimensions")
        if (profileSet.profiles.size < 2) errors.add(profileSet.id, "profiles", ContentValidationErrorCode.INVALID_SCORE_COVERAGE, "Profile set requires at least one result profile and one fallback")
        val dimensionIds = profileSet.dimensions.map { it.id }.toSet()
        profileSet.dimensions.forEachIndexed { index, dimension ->
            val location = "dimensions[$index]"
            if (dimension.id.isBlank()) errors.required(profileSet.id, "$location.id")
            else if (!dimension.id.isStableId()) errors.id(profileSet.id, "$location.id")
            if (dimension.name.isBlank()) errors.required(profileSet.id, "$location.name")
            if (dimension.emoji.isBlank()) errors.required(profileSet.id, "$location.emoji")
        }
        val fallbacks = profileSet.profiles.filter { it.isFallback }
        if (fallbacks.size != 1 || fallbacks.singleOrNull()?.id != profileSet.fallbackProfileId) {
            errors.add(profileSet.id, "fallbackProfileId", ContentValidationErrorCode.INVALID_REFERENCE, "Exactly one configured fallback profile is required")
        } else {
            val fallbackRules = fallbacks.single().matchRules.associateBy { it.dimension }
            if (fallbackRules.keys != dimensionIds || fallbackRules.values.any { it.minPercentage != 0 || it.maxPercentage != 100 }) {
                errors.add(profileSet.id, "fallbackProfileId", ContentValidationErrorCode.INVALID_SCORE_COVERAGE, "Fallback profile must cover 0-100 for every dimension")
            }
        }
        profileSet.profiles.forEachIndexed { index, profile ->
            val location = "profiles[$index]"
            if (profile.id.isBlank()) errors.required(profileSet.id, "$location.id")
            else if (!profile.id.isStableId()) errors.id(profile.id, "$location.id")
            if (profile.name.isBlank()) errors.required(profile.id, "$location.name")
            if (profile.shortDescription.isBlank()) errors.required(profile.id, "$location.shortDescription")
            if (profile.longDescription.isBlank()) errors.required(profile.id, "$location.longDescription")
            if (profile.strengths.isEmpty() || profile.strengths.any(String::isBlank)) errors.required(profile.id, "$location.strengths")
            if (profile.weaknesses.isEmpty() || profile.weaknesses.any(String::isBlank)) errors.required(profile.id, "$location.weaknesses")
            if (profile.tags.any(String::isBlank)) errors.required(profile.id, "$location.tags")
            if (profile.matchRules.isEmpty()) errors.required(profile.id, "$location.matchRules")
            errors.duplicates(profile.id, "$location.matchRules.dimension", profile.matchRules.map { it.dimension })
            profile.matchRules.forEachIndexed { ruleIndex, rule ->
                val ruleLocation = "$location.matchRules[$ruleIndex]"
                if (rule.dimension !in dimensionIds) errors.reference(profile.id, "$ruleLocation.dimension", rule.dimension)
                if (rule.minPercentage !in 0..100 || rule.maxPercentage !in 0..100 ||
                    rule.minPercentage > rule.maxPercentage || rule.targetPercentage !in rule.minPercentage..rule.maxPercentage || rule.weight <= 0
                ) errors.range(profile.id, ruleLocation)
            }
        }
    }

    private fun validateQuizzes(content: ContentBundleDto, errors: MutableList<ContentValidationError>) {
        errors.duplicates("quizzes", "id", content.quizzes.map { it.id })
        errors.duplicateOrders("quizzes", "displayOrder", content.quizzes.map { it.displayOrder })
        errors.duplicates("quizzes", "questions.id", content.quizzes.flatMap { it.questions }.map { it.id })
        errors.duplicates("quizzes", "answers.id", content.quizzes.flatMap { it.questions }.flatMap { it.options }.map { it.id })
        val normalizedQuestions = content.quizzes.flatMap { quiz -> quiz.questions.map { quiz.id to normalizeText(it.text) } }
        normalizedQuestions.groupBy { it.second }.filter { it.key.isNotEmpty() && it.value.size > 1 }.forEach { (_, duplicates) ->
            duplicates.forEach { (quizId, _) -> errors.add(quizId, "questions.text", ContentValidationErrorCode.DUPLICATE_TEXT, "Likely duplicate question text") }
        }
        val categories = content.categories.map { it.id }.toSet()
        val profileSets = content.profileSets.associateBy { it.id }
        content.quizzes.forEach { quiz ->
            val profileSet = profileSets[quiz.scoring.profileSetId]
            validateQuiz(quiz, categories, profileSet, errors)
        }
    }

    private fun validateQuiz(
        quiz: QuizDto,
        categories: Set<String>,
        profileSet: ProfileSetDto?,
        errors: MutableList<ContentValidationError>,
    ) {
        if (quiz.id.isBlank()) errors.required("quiz", "id")
        else if (!quiz.id.isStableId()) errors.id(quiz.id, "id")
        if (quiz.title.isBlank()) errors.required(quiz.id, "title")
        if (quiz.description.isBlank()) errors.required(quiz.id, "description")
        if (quiz.categoryId !in categories) errors.reference(quiz.id, "categoryId", quiz.categoryId)
        if (quiz.thumbnailKey.isBlank()) errors.required(quiz.id, "thumbnailKey")
        else if (!quiz.thumbnailKey.isStableId()) errors.id(quiz.id, "thumbnailKey")
        if (quiz.themeId !in THEME_IDS) errors.reference(quiz.id, "themeId", quiz.themeId)
        if (quiz.estimatedTimeSeconds <= 0 || quiz.displayOrder <= 0 || quiz.popularityScore < 0 || quiz.trendingScore < 0) errors.range(quiz.id, "metadata")
        if (!quiz.contentVersion.isSemanticVersion()) errors.version(quiz.id, "contentVersion")
        if (quiz.status !in PUBLICATION_STATUSES) errors.status(quiz.id, "status")
        if (runCatching { Instant.parse(quiz.createdAt) }.isFailure) errors.add(quiz.id, "createdAt", ContentValidationErrorCode.INVALID_RANGE, "createdAt must be an ISO-8601 instant")
        if (quiz.tags.any(String::isBlank)) errors.required(quiz.id, "tags")
        if (quiz.questions.size < MIN_QUESTIONS) errors.add(quiz.id, "questions", ContentValidationErrorCode.INVALID_QUESTION_COUNT, "Quiz must contain at least $MIN_QUESTIONS questions")
        errors.duplicates(quiz.id, "questions.order", quiz.questions.map { it.order })
        if (quiz.questions.map { it.order }.sorted() != (1..quiz.questions.size).toList()) errors.duplicateOrders(quiz.id, quiz.questions.map { it.order })
        if (profileSet == null) {
            errors.reference(quiz.id, "scoring.profileSetId", quiz.scoring.profileSetId)
            return
        }
        val dimensionIds = profileSet.dimensions.map { it.id }.toSet()
        val ranges = quiz.scoring.dimensionRanges
        errors.duplicates(quiz.id, "scoring.dimensionRanges.dimension", ranges.map { it.dimension })
        if (ranges.map { it.dimension }.toSet() != dimensionIds) errors.add(quiz.id, "scoring.dimensionRanges", ContentValidationErrorCode.INVALID_REFERENCE, "Every profile dimension requires exactly one score range")
        ranges.filter { it.minScore >= it.maxScore }.forEach { errors.range(quiz.id, "scoring.${it.dimension}") }

        quiz.questions.forEachIndexed { questionIndex, question ->
            val location = "questions[$questionIndex]"
            if (question.id.isBlank()) errors.required(quiz.id, "$location.id")
            else if (!question.id.isStableId()) errors.id(quiz.id, "$location.id")
            if (question.text.isBlank()) errors.required(quiz.id, "$location.text")
            if (question.options.size !in MIN_ANSWERS..MAX_ANSWERS) errors.add(quiz.id, "$location.answers", ContentValidationErrorCode.INVALID_ANSWER_COUNT, "Question must contain $MIN_ANSWERS-$MAX_ANSWERS answers")
            errors.duplicates(quiz.id, "$location.answers.id", question.options.map { it.id })
            errors.duplicateOrders(quiz.id, question.options.map { it.order })
            if (question.options.map { it.order }.sorted() != (1..question.options.size).toList()) errors.duplicateOrders(quiz.id, "$location.answers.order", question.options.map { it.order })
            val answerTexts = question.options.map { normalizeText(it.text) }
            if (answerTexts.size != answerTexts.toSet().size) errors.add(quiz.id, "$location.answers.text", ContentValidationErrorCode.DUPLICATE_TEXT, "Answers must be meaningfully distinct")
            question.options.forEachIndexed { answerIndex, answer ->
                val answerLocation = "$location.answers[$answerIndex]"
                if (answer.id.isBlank()) errors.required(quiz.id, "$answerLocation.id")
                else if (!answer.id.isStableId()) errors.id(quiz.id, "$answerLocation.id")
                if (answer.text.isBlank()) errors.required(quiz.id, "$answerLocation.text")
                if (answer.scores.isEmpty()) errors.required(quiz.id, "$answerLocation.scores")
                errors.duplicates(quiz.id, "$answerLocation.scores.dimension", answer.scores.map { it.dimension })
                answer.scores.filter { it.dimension !in dimensionIds }.forEach { errors.reference(quiz.id, "$answerLocation.scores.dimension", it.dimension) }
            }
        }
        validateScoreCoverage(quiz, dimensionIds, errors)
    }

    private fun validateScoreCoverage(quiz: QuizDto, dimensionIds: Set<String>, errors: MutableList<ContentValidationError>) {
        val configured = quiz.scoring.dimensionRanges.associateBy { it.dimension }
        dimensionIds.forEach { dimension ->
            val theoreticalMin = quiz.questions.sumOf { question -> question.options.minOfOrNull { option -> option.scores.firstOrNull { it.dimension == dimension }?.points ?: 0 } ?: 0 }
            val theoreticalMax = quiz.questions.sumOf { question -> question.options.maxOfOrNull { option -> option.scores.firstOrNull { it.dimension == dimension }?.points ?: 0 } ?: 0 }
            val range = configured[dimension]
            if (range == null || range.minScore > theoreticalMin || range.maxScore < theoreticalMax) {
                errors.add(quiz.id, "scoring.$dimension", ContentValidationErrorCode.INVALID_SCORE_COVERAGE, "Configured range must cover reachable scores $theoreticalMin..$theoreticalMax")
            }
        }
    }

    companion object {
        const val SUPPORTED_SCHEMA_VERSION = 1
        const val MIN_QUESTIONS = 5
        const val MIN_ANSWERS = 3
        const val MAX_ANSWERS = 4
        private val SEMANTIC_VERSION = Regex("^(0|[1-9]\\d*)\\.(0|[1-9]\\d*)\\.(0|[1-9]\\d*)$")
        private val STABLE_ID = Regex("^[A-Za-z0-9][A-Za-z0-9._-]*$")
        private val WHITESPACE = Regex("\\s+")
        private val PUBLICATION_STATUSES = setOf("DRAFT", "PUBLISHED", "ARCHIVED")
        private val THEME_IDS = setOf("playful", "romantic", "energetic", "calm", "bold")
        fun normalizeText(value: String): String = value.trim().lowercase().replace(WHITESPACE, " ")
        private fun String.isSemanticVersion() = matches(SEMANTIC_VERSION)
        private fun String.isStableId() = matches(STABLE_ID)
    }
}

internal fun String.toQuizCategory(): QuizCategory? = when (lowercase()) {
    "personality" -> QuizCategory.Personality
    "relationship" -> QuizCategory.Love
    "lifestyle" -> QuizCategory.Lifestyle
    "food" -> QuizCategory.Food
    "developer" -> QuizCategory.Developer
    "anime" -> QuizCategory.Anime
    "survival" -> QuizCategory.Survival
    "money" -> QuizCategory.Money
    "social" -> QuizCategory.Social
    "fun" -> QuizCategory.Funny
    else -> null
}

internal fun String.toQuizStatus(featured: Boolean): QuizStatus? = when (uppercase()) {
    "PUBLISHED" -> if (featured) QuizStatus.Featured else QuizStatus.Published
    "DRAFT", "ARCHIVED" -> QuizStatus.Hidden
    else -> null
}

private fun MutableList<ContentValidationError>.add(contentId: String, location: String, code: ContentValidationErrorCode, message: String) =
    add(ContentValidationError(contentId, location, code, message))
private fun MutableList<ContentValidationError>.required(id: String, location: String) = add(id, location, ContentValidationErrorCode.MISSING_REQUIRED_FIELD, "Required value is missing")
private fun MutableList<ContentValidationError>.reference(id: String, location: String, target: String) = add(id, location, ContentValidationErrorCode.INVALID_REFERENCE, "Unknown reference: $target")
private fun MutableList<ContentValidationError>.range(id: String, location: String) = add(id, location, ContentValidationErrorCode.INVALID_RANGE, "Value is outside the allowed range")
private fun MutableList<ContentValidationError>.version(id: String, location: String) = add(id, location, ContentValidationErrorCode.INVALID_VERSION, "Version must use MAJOR.MINOR.PATCH")
private fun MutableList<ContentValidationError>.id(id: String, location: String) = add(id, location, ContentValidationErrorCode.MALFORMED_ID, "Stable IDs may contain letters, numbers, dots, underscores, and hyphens")
private fun MutableList<ContentValidationError>.status(id: String, location: String) = add(id, location, ContentValidationErrorCode.INVALID_STATUS, "Status must be DRAFT, PUBLISHED, or ARCHIVED")
private fun <T> MutableList<ContentValidationError>.duplicates(id: String, location: String, values: List<T>) {
    if (values.size != values.toSet().size) add(id, location, ContentValidationErrorCode.DUPLICATE_ID, "Values must be unique")
}
private fun MutableList<ContentValidationError>.duplicateOrders(id: String, values: List<Int>) = duplicateOrders(id, "order", values)
private fun MutableList<ContentValidationError>.duplicateOrders(id: String, location: String, values: List<Int>) {
    if (values.any { it <= 0 } || values.size != values.toSet().size) add(id, location, ContentValidationErrorCode.DUPLICATE_ORDER, "Orders must be positive and unique")
}
