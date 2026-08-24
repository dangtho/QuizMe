package com.dangtho.quizeme.data.preferences

import androidx.test.core.app.ApplicationProvider
import com.dangtho.quizeme.domain.model.MAX_DISCOVERY_SIGNALS
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import java.io.File
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreDiscoveryRepositoryTest {
    @Test
    fun aggregatedSignalsPersistAndRemainBounded() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        File(context.filesDir, "datastore/discovery_preferences.preferences_pb").delete()
        val repository = DataStoreDiscoveryRepository(context)
        val at = Instant.parse("2026-08-24T00:00:00Z")
        val id = QuizId("quiz.developer.001")

        repository.recordQuizOpened(id, QuizCategory.Developer, at)
        repository.recordQuizCompleted(id, QuizCategory.Developer, at)
        repository.setFavorite(id, QuizCategory.Developer, true, at)
        repository.recordSearchInteraction(id, QuizCategory.Developer, at)

        val restored = DataStoreDiscoveryRepository(context).observeSignals().first().single()
        assertEquals(1, restored.openedCount)
        assertEquals(1, restored.completedCount)
        assertEquals(1, restored.searchCount)
        assertTrue(restored.isFavorite)

        repository.setFavorite(id, QuizCategory.Developer, false, at.plusSeconds(1))
        repeat(MAX_DISCOVERY_SIGNALS + 5) { index ->
            repository.recordQuizOpened(QuizId("quiz.test.$index"), QuizCategory.Funny, at.plusSeconds(index.toLong() + 2))
        }
        val bounded = repository.observeSignals().first()
        assertEquals(MAX_DISCOVERY_SIGNALS, bounded.size)
        assertFalse(bounded.first { it.quizId == QuizId("quiz.test.54") }.isFavorite)
    }
}
