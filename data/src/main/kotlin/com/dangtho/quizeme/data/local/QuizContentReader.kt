package com.dangtho.quizeme.data.local

import android.content.res.AssetManager

fun interface QuizContentReader {
    fun read(): String
}

class AssetQuizContentReader(
    private val assetManager: AssetManager,
    private val assetPath: String = DEFAULT_ASSET_PATH,
) : QuizContentReader {
    override fun read(): String = assetManager.open(assetPath).bufferedReader().use { it.readText() }

    companion object {
        const val DEFAULT_ASSET_PATH = "quizzes/quizzes.json"
    }
}
