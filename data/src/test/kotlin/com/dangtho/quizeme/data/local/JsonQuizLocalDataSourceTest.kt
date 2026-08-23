package com.dangtho.quizeme.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JsonQuizLocalDataSourceTest {
    @Test
    fun validJson_isParsed() = runBlocking {
        val dataSource = dataSource(VALID_JSON)

        val result = dataSource.loadCatalog()

        assertTrue(result is LocalQuizContentResult.Success)
        assertEquals(1, (result as LocalQuizContentResult.Success).value.quizzes.size)
    }

    @Test
    fun malformedJson_returnsParseError() = runBlocking {
        assertEquals(LocalQuizContentResult.ParseError, dataSource("{").loadCatalog())
    }

    @Test
    fun missingRequiredField_returnsParseError() = runBlocking {
        val missingTitle = VALID_JSON.replace("\"title\":\"Quiz\",", "")
        assertEquals(LocalQuizContentResult.ParseError, dataSource(missingTitle).loadCatalog())
    }

    @Test
    fun unexpectedReaderFailure_returnsUnknown() = runBlocking {
        val dataSource = JsonQuizLocalDataSource(
            contentReader = QuizContentReader { error("unexpected") },
            ioDispatcher = Dispatchers.Unconfined,
        )

        assertEquals(LocalQuizContentResult.Unknown, dataSource.loadCatalog())
    }

    private fun dataSource(content: String) = JsonQuizLocalDataSource(
        contentReader = QuizContentReader { content },
        ioDispatcher = Dispatchers.Unconfined,
    )
}

internal const val VALID_JSON = """
{
  "profileSets": [{
    "id":"test.profiles",
    "dimensions":[{"id":"SOCIAL","name":"Social","emoji":"📱"}],
    "profiles":[
      {
        "id":"profile.social","name":"Social","emoji":"📱",
        "shortDescription":"Friendly","longDescription":"Friendly profile",
        "strengths":["Connects"],"weaknesses":["Busy"],"tags":["social"],
        "matchRules":[{"dimension":"SOCIAL","minPercentage":50,"maxPercentage":100,"targetPercentage":80,"weight":1}],
        "priority":1
      },
      {
        "id":"profile.fallback","name":"Mystery","emoji":"👀",
        "shortDescription":"Balanced","longDescription":"Balanced profile",
        "strengths":["Flexible"],"weaknesses":["Unclear"],"tags":["balanced"],
        "matchRules":[{"dimension":"SOCIAL","minPercentage":0,"maxPercentage":100,"targetPercentage":50,"weight":1}],
        "priority":0,"isFallback":true
      }
    ],
    "fallbackProfileId":"profile.fallback"
  }],
  "quizzes": [{
    "id":"quiz.developer.001",
    "title":"Quiz",
    "description":"Description",
    "category":"DEVELOPER",
    "thumbnailKey":"developer",
    "estimatedTimeSeconds":60,
    "tags":["coding"],
    "status":"PUBLISHED",
    "scoring":{"profileSetId":"test.profiles","dimensionRanges":[{"dimension":"SOCIAL","minScore":0,"maxScore":10}]},
    "questions":[{
      "id":"quiz.developer.001.q01",
      "text":"Question?",
      "order":1,
      "options":[
        {"id":"quiz.developer.001.q01.a","text":"A","scores":[{"dimension":"SOCIAL","points":10}]},
        {"id":"quiz.developer.001.q01.b","text":"B","scores":[{"dimension":"SOCIAL","points":0}]}
      ]
    }]
  }]
}
"""
