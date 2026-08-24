package com.dangtho.quizeme.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.dangtho.quizeme.domain.model.MAX_DISCOVERY_SIGNALS
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import com.dangtho.quizeme.domain.repository.DiscoveryRepository
import java.io.IOException
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val DISCOVERY_PREFERENCES_NAME = "discovery_preferences"
private val DISCOVERY_SIGNALS = stringPreferencesKey("aggregated_signals_v1")
private val Context.discoveryDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DISCOVERY_PREFERENCES_NAME,
)

class DataStoreDiscoveryRepository(
    context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
) : DiscoveryRepository {
    private val dataStore = context.applicationContext.discoveryDataStore

    override fun observeSignals(): Flow<List<UserDiscoverySignal>> = dataStore.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { preferences -> decode(preferences[DISCOVERY_SIGNALS]) }

    override suspend fun recordQuizOpened(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { current ->
            current.copy(openedCount = (current.openedCount + 1).coerceAtMost(MAX_OPEN_COUNT), lastOpenedAt = at)
        }
    }

    override suspend fun recordQuizCompleted(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { current ->
            current.copy(completedCount = (current.completedCount + 1).coerceAtMost(MAX_COMPLETION_COUNT), lastCompletedAt = at)
        }
    }

    override suspend fun setFavorite(
        quizId: QuizId,
        category: QuizCategory,
        favorite: Boolean,
        at: Instant,
    ) {
        update(quizId, category) { current ->
            current.copy(isFavorite = favorite, favoriteChangedAt = at)
        }
    }

    override suspend fun recordSearchInteraction(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { current ->
            current.copy(searchCount = (current.searchCount + 1).coerceAtMost(MAX_SEARCH_COUNT), lastSearchedAt = at)
        }
    }

    private suspend fun update(
        quizId: QuizId,
        category: QuizCategory,
        transform: (UserDiscoverySignal) -> UserDiscoverySignal,
    ) {
        dataStore.edit { preferences ->
            val current = decode(preferences[DISCOVERY_SIGNALS]).associateBy(UserDiscoverySignal::quizId).toMutableMap()
            val existing = current[quizId] ?: UserDiscoverySignal(quizId, category)
            current[quizId] = transform(existing.copy(category = category))
            val bounded = current.values.sortedWith(
                compareByDescending<UserDiscoverySignal> { it.lastInteractionAt ?: Instant.EPOCH }
                    .thenBy { it.quizId.value },
            ).take(MAX_DISCOVERY_SIGNALS)
            preferences[DISCOVERY_SIGNALS] = json.encodeToString(bounded.map(SignalDto::fromDomain))
        }
    }

    private fun decode(raw: String?): List<UserDiscoverySignal> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<SignalDto>>(raw).mapNotNull(SignalDto::toDomain) }
            .getOrDefault(emptyList())
    }

    private companion object {
        const val MAX_OPEN_COUNT = 10
        const val MAX_COMPLETION_COUNT = 20
        const val MAX_SEARCH_COUNT = 2
    }
}

@Serializable
private data class SignalDto(
    val quizId: String,
    val category: String,
    val openedCount: Int,
    val completedCount: Int,
    val isFavorite: Boolean,
    val lastOpenedAtMillis: Long? = null,
    val lastCompletedAtMillis: Long? = null,
    val favoriteChangedAtMillis: Long? = null,
    val searchCount: Int = 0,
    val lastSearchedAtMillis: Long? = null,
) {
    fun toDomain(): UserDiscoverySignal? = runCatching {
        UserDiscoverySignal(
            quizId = QuizId(quizId),
            category = QuizCategory.valueOf(category),
            openedCount = openedCount.coerceAtLeast(0),
            completedCount = completedCount.coerceAtLeast(0),
            isFavorite = isFavorite,
            lastOpenedAt = lastOpenedAtMillis?.let(Instant::ofEpochMilli),
            lastCompletedAt = lastCompletedAtMillis?.let(Instant::ofEpochMilli),
            favoriteChangedAt = favoriteChangedAtMillis?.let(Instant::ofEpochMilli),
            searchCount = searchCount.coerceAtLeast(0),
            lastSearchedAt = lastSearchedAtMillis?.let(Instant::ofEpochMilli),
        )
    }.getOrNull()

    companion object {
        fun fromDomain(signal: UserDiscoverySignal) = SignalDto(
            quizId = signal.quizId.value,
            category = signal.category.name,
            openedCount = signal.openedCount,
            completedCount = signal.completedCount,
            isFavorite = signal.isFavorite,
            lastOpenedAtMillis = signal.lastOpenedAt?.toEpochMilli(),
            lastCompletedAtMillis = signal.lastCompletedAt?.toEpochMilli(),
            favoriteChangedAtMillis = signal.favoriteChangedAt?.toEpochMilli(),
            searchCount = signal.searchCount,
            lastSearchedAtMillis = signal.lastSearchedAt?.toEpochMilli(),
        )
    }
}
