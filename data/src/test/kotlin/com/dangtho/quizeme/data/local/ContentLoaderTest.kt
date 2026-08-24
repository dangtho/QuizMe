package com.dangtho.quizeme.data.local

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentLoaderTest {
    @Test
    fun manifestLoadsEveryReferencedDocument() = runBlocking {
        val requestedPaths = mutableListOf<String>()
        val delegate = ClasspathContentReader()
        val loader = ManifestContentLoader(
            contentReader = ContentReader { path -> requestedPaths += path; delegate.read(path) },
            ioDispatcher = Dispatchers.Unconfined,
        )
        val result = loader.load()
        assertTrue(result is ContentLoadResult.Success)
        val content = (result as ContentLoadResult.Success).value
        assertEquals(20, content.quizzes.size)
        assertEquals(10, content.categories.size)
        assertEquals(23, requestedPaths.size)
    }

    @Test
    fun malformedManifestReturnsParseError() = runBlocking {
        val loader = ManifestContentLoader(ContentReader { "{" }, ioDispatcher = Dispatchers.Unconfined)
        assertEquals(ContentLoadResult.ParseError, loader.load())
    }

    @Test
    fun missingReferencedFileReturnsUnavailable() = runBlocking {
        val delegate = ClasspathContentReader()
        val loader = ManifestContentLoader(
            ContentReader { path -> if (path.endsWith("categories.json")) throw IOException() else delegate.read(path) },
            ioDispatcher = Dispatchers.Unconfined,
        )
        assertEquals(ContentLoadResult.Unavailable, loader.load())
    }

    @Test
    fun unexpectedReaderFailureReturnsUnknown() = runBlocking {
        val loader = ManifestContentLoader(ContentReader { error("unexpected") }, ioDispatcher = Dispatchers.Unconfined)
        assertEquals(ContentLoadResult.Unknown, loader.load())
    }

    @Test
    fun parentPathInManifestIsRejectedBeforeReferencedContentIsRead() = runBlocking {
        val delegate = ClasspathContentReader()
        val loader = ManifestContentLoader(
            ContentReader { path ->
                delegate.read(path).let { content ->
                    if (path.endsWith("manifest.json")) {
                        content.replace("\"categories.json\"", "\"../categories.json\"")
                    } else {
                        error("Unsafe referenced path was read")
                    }
                }
            },
            ioDispatcher = Dispatchers.Unconfined,
        )
        assertEquals(ContentLoadResult.ParseError, loader.load())
    }
}
