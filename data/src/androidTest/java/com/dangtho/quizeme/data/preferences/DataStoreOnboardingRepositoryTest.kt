package com.dangtho.quizeme.data.preferences

import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreOnboardingRepositoryTest {
    @Test
    fun completionPersistsAcrossRepositoryInstances() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        File(context.filesDir, "datastore/onboarding_preferences.preferences_pb").delete()
        val repository = DataStoreOnboardingRepository(context)

        assertFalse(repository.observeCompleted().first())
        repository.setCompleted()

        assertTrue(DataStoreOnboardingRepository(context).observeCompleted().first())
    }
}
