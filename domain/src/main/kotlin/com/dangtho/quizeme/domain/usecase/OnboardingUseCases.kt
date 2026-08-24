package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.repository.OnboardingRepository

class ObserveOnboardingCompletedUseCase(
    private val repository: OnboardingRepository,
) {
    operator fun invoke() = repository.observeCompleted()
}

class CompleteOnboardingUseCase(
    private val repository: OnboardingRepository,
) {
    suspend operator fun invoke() = repository.setCompleted()
}
