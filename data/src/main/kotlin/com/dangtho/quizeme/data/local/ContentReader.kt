package com.dangtho.quizeme.data.local

import android.content.res.AssetManager

fun interface ContentReader {
    fun read(path: String): String
}

class AssetContentReader(
    private val assetManager: AssetManager,
) : ContentReader {
    override fun read(path: String): String =
        assetManager.open(path).bufferedReader().use { it.readText() }
}
