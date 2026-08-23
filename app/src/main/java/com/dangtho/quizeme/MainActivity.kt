package com.dangtho.quizeme

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dangtho.quizeme.data.repository.EmptyQuizCatalogRepository

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizMeApp(quizCatalogRepository = EmptyQuizCatalogRepository())
        }
    }
}
