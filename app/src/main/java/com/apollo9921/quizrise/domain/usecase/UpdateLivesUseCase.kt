package com.apollo9921.quizrise.domain.usecase

import com.apollo9921.quizrise.domain.model.user.User
import com.apollo9921.quizrise.domain.repository.UserRepository
import com.apollo9921.quizrise.domain.result.AppResult

class UpdateLivesUseCase(
    private val userRepository: UserRepository,
) {
    suspend operator fun invoke(user: User): AppResult<Unit> {
        val currentLives = user.currentLives - 1
        val updatedUser = user.copy(currentLives = currentLives)
        return userRepository.updateLives(updatedUser)
    }
}