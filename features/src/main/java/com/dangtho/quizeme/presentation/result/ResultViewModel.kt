package com.dangtho.quizeme.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.DimensionScore
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.PersonalityDimension
import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.PersonalityResultGenerationResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.GamificationRewardResult
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.SaveQuizResultResult
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.SaveQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.CacheTransientShareResultUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.AwardQuizCompletionRewardUseCase
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed interface ResultSource {
    data class New(
        val completion: QuizCompleted,
        val quizTitle: String,
        val category: QuizCategory = QuizCategory.Personality,
    ) : ResultSource
    data class Historical(val resultId: ResultId) : ResultSource
}

class ResultViewModel(
    private val source: ResultSource,
    private val generateResult: GeneratePersonalityResultUseCase,
    private val saveResult: SaveQuizResultUseCase,
    private val cacheTransientShareResult: CacheTransientShareResultUseCase,
    private val getResultById: GetQuizResultByIdUseCase,
    private val deleteResult: DeleteQuizResultUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
    private val isFavorite: IsQuizFavoriteUseCase,
    private val getSimilarQuizzes: GetSimilarQuizzesUseCase,
    private val awardReward: AwardQuizCompletionRewardUseCase? = null,
    private val now: () -> Instant = Instant::now,
    resultIdFactory: () -> ResultId = { ResultId(UUID.randomUUID().toString()) },
) : ViewModel() {
    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()
    private val effectChannel = Channel<ResultEffect>(Channel.BUFFERED)
    val effects: Flow<ResultEffect> = effectChannel.receiveAsFlow()
    private var loadJob: Job? = null
    private var favoriteJob: Job? = null
    private val newResultId = resultIdFactory()

    init {
        load()
    }

    fun retry() = load()

    fun toggleFavorite() {
        val success = _uiState.value as? ResultUiState.Success ?: return
        val favorite = success.isFavorite ?: return
        viewModelScope.launch {
            val operation = if (favorite) {
                removeFavorite(success.result.quizId)
            } else {
                addFavorite(FavoriteQuiz(success.result.quizId, now()))
            }
            if (operation == PersistenceOperationResult.Failure) {
                effectChannel.send(ResultEffect.FavoriteUpdateFailed)
            }
        }
    }

    fun delete() {
        val resultId = (_uiState.value as? ResultUiState.Success)?.resultId ?: return
        viewModelScope.launch {
            when (deleteResult(resultId)) {
                PersistenceOperationResult.Success -> effectChannel.send(ResultEffect.Deleted)
                PersistenceOperationResult.Failure -> effectChannel.send(ResultEffect.DeleteFailed)
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        favoriteJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ResultUiState.Loading
            try {
                when (val value = source) {
                    is ResultSource.New -> loadNew(value)
                    is ResultSource.Historical -> loadHistorical(value.resultId)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = ResultUiState.Error
            }
        }
    }

    private suspend fun loadNew(source: ResultSource.New) {
        when (val generated = generateResult(source.completion)) {
            is PersonalityResultGenerationResult.Failure -> _uiState.value = ResultUiState.Error
            is PersonalityResultGenerationResult.Success -> {
                val saved = saveResult(newResultId, source.quizTitle, generated.value)
                val persistedId = when (saved) {
                    is SaveQuizResultResult.Saved -> saved.history.resultId
                    is SaveQuizResultResult.NotSaved -> {
                        cacheTransientShareResult(saved.history)
                        effectChannel.send(ResultEffect.SaveFailed)
                        null
                    }
                }
                val reward = try {
                    awardReward?.let { award ->
                        when (val awarded = award(
                            completionId = saved.history.resultId,
                            quizId = generated.value.quizId,
                            category = source.category,
                            completedAt = generated.value.completedAt,
                        )) {
                            is GamificationOperationResult.Success -> awarded.value.takeUnless {
                                it.alreadyProcessed
                            }
                            GamificationOperationResult.Failure -> null
                        }
                    }
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    null
                }
                publishSuccess(
                    result = generated.value,
                    quizTitle = source.quizTitle,
                    resultId = persistedId,
                    shareResultId = saved.history.resultId,
                    historical = false,
                    reward = reward,
                )
            }
        }
    }

    private suspend fun loadHistorical(resultId: ResultId) {
        getResultById(resultId)
            .catch { _uiState.value = ResultUiState.Error }
            .collect { history ->
                if (history == null) {
                    favoriteJob?.cancel()
                    _uiState.value = ResultUiState.NotFound
                } else {
                    publishSuccess(
                        result = history.toPersonalityResult(),
                        quizTitle = history.quizTitle,
                        resultId = history.resultId,
                        shareResultId = history.resultId,
                        historical = true,
                        reward = null,
                    )
                }
            }
    }

    private fun publishSuccess(
        result: PersonalityResult,
        quizTitle: String,
        resultId: ResultId?,
        shareResultId: ResultId,
        historical: Boolean,
        reward: GamificationRewardResult?,
    ) {
        _uiState.value = ResultUiState.Success(
            result = result,
            quizTitle = quizTitle,
            resultId = resultId,
            shareResultId = shareResultId,
            isFavorite = null,
            isHistorical = historical,
            recommendations = emptyList(),
            reward = reward,
        )
        viewModelScope.launch {
            val recommendations = when (val similar = getSimilarQuizzes(result.quizId, 4)) {
                is QuizCatalogResult.Success -> similar.value.map { it.toPreviewUiModel() }
                is QuizCatalogResult.Failure -> emptyList()
            }
            val current = _uiState.value as? ResultUiState.Success ?: return@launch
            if (current.result.quizId == result.quizId) {
                _uiState.value = current.copy(recommendations = recommendations)
            }
        }
        favoriteJob?.cancel()
        favoriteJob = viewModelScope.launch {
            isFavorite(result.quizId)
                .catch { effectChannel.send(ResultEffect.FavoriteUpdateFailed) }
                .collect { favorite ->
                    val current = _uiState.value as? ResultUiState.Success ?: return@collect
                    if (current.result.quizId == result.quizId) {
                        _uiState.value = current.copy(isFavorite = favorite)
                    }
                }
        }
    }

    companion object {
        fun factory(
            source: ResultSource,
            generateResult: GeneratePersonalityResultUseCase,
            saveResult: SaveQuizResultUseCase,
            cacheTransientShareResult: CacheTransientShareResultUseCase,
            getResultById: GetQuizResultByIdUseCase,
            deleteResult: DeleteQuizResultUseCase,
            addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
            isFavorite: IsQuizFavoriteUseCase,
            getSimilarQuizzes: GetSimilarQuizzesUseCase,
            awardReward: AwardQuizCompletionRewardUseCase? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ResultViewModel::class.java))
                return ResultViewModel(
                    source,
                    generateResult,
                    saveResult,
                    cacheTransientShareResult,
                    getResultById,
                    deleteResult,
                    addFavorite,
                    removeFavorite,
                    isFavorite,
                    getSimilarQuizzes,
                    awardReward,
                ) as T
            }
        }
    }
}

private fun QuizResultHistory.toPersonalityResult() = PersonalityResult(
    quizId = quizId,
    profile = PersonalityProfile(
        id = profile.id,
        name = profile.name,
        emoji = profile.emoji,
        shortDescription = profile.shortDescription,
        longDescription = profile.longDescription,
        strengths = profile.strengths,
        weaknesses = profile.weaknesses,
        tags = profile.tags,
        matchRules = emptyList(),
        priority = 0,
        isFallback = false,
    ),
    dimensionScores = dimensionScores.map { score ->
        DimensionScore(
            dimension = PersonalityDimension(
                id = score.dimensionId,
                name = score.name,
                emoji = score.emoji,
                minScore = 0,
                maxScore = 100,
            ),
            rawScore = score.rawScore,
            normalizedScore = score.normalizedScore,
            percentage = score.percentage,
        )
    },
    matchPercentage = matchPercentage,
    completedAt = completedAt,
)
