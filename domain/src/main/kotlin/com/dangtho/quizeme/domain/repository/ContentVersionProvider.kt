package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.ContentVersion

interface ContentVersionProvider {
    suspend fun getContentVersion(): ContentVersion?
}
