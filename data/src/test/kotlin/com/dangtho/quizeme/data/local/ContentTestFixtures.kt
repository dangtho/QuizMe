package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.ContentBundleDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

internal class ClasspathContentReader : ContentReader {
    override fun read(path: String): String = requireNotNull(
        javaClass.classLoader?.getResourceAsStream(path),
    ) { "Missing test content: $path" }.bufferedReader().use { it.readText() }
}

internal fun productionContent(): ContentBundleDto = runBlocking {
    val result = ManifestContentLoader(
        contentReader = ClasspathContentReader(),
        ioDispatcher = Dispatchers.Unconfined,
    ).load()
    require(result is ContentLoadResult.Success) { "Bundled content could not be loaded: $result" }
    result.value
}
