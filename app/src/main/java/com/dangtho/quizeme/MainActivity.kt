package com.dangtho.quizeme

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.dangtho.quizeme.startup.StartupViewModel

class MainActivity : ComponentActivity() {
    private val container: VibeCheckContainer
        get() = (application as VibeCheckApplication).container
    private val startupViewModel: StartupViewModel by viewModels {
        StartupViewModel.factory(
            container.observeOnboardingCompleted,
            container.completeOnboarding,
            container.deepLinkParser,
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) forwardDeepLink(intent)
        enableEdgeToEdge()
        setContent {
            VibeCheckApp(container = container, startupViewModel = startupViewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        forwardDeepLink(intent)
    }

    fun forwardDeepLink(intent: Intent) {
        startupViewModel.handleDeepLink(intent.dataString)
    }
}
