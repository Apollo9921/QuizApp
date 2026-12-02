package com.apollo9921.quizrise.domain.usecase

import com.apollo9921.quizrise.domain.model.user.User
import com.apollo9921.quizrise.domain.repository.UserRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import java.time.LocalDate


class UpdateStreakUseCaseTest {

    private var repository: UserRepository = mockk<UserRepository>()
    private lateinit var useCase: UpdateStreakUseCase

    @Before
    fun setup() {
        useCase = UpdateStreakUseCase(repository)
    }

    @Test
    fun `invoke should return same data`() = runBlocking {
        // --- ARRANGE ---
        val fakeUser = User(
            id = "fakeId",
            name = "fakeName",
            totalPoints = 0,
            totalPointsPossible = 0,
            currentStreak = 0,
            currentLives = 0,
            lastLoginDate = System.currentTimeMillis()
        )

        // --- ACT ---
        val result = useCase.invoke(fakeUser)

        // --- ASSERT ---
        assert(result.first == fakeUser.currentStreak)
        assert(result.second == fakeUser.currentLives)
    }

    @Test
    fun `invoke should return increment streak`() = runBlocking {
        // ---- ARRANGE ----
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val yesterdayMillis =
            yesterday.atStartOfDay().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
        val fakeUser = User(
            id = "fakeId",
            name = "fakeName",
            totalPoints = 0,
            totalPointsPossible = 0,
            currentStreak = 0,
            currentLives = 0,
            lastLoginDate = yesterdayMillis
        )

        coEvery { repository.updateStreak(currentStreak = any(), currentLives = any(), lastLoginDate = any(), name = any()) } returns Result.success(Unit)

        // --- ACT ---
        val result = useCase.invoke(fakeUser)

        // --- ASSERT ---
        assert(result.first == fakeUser.currentStreak + 1)
        assert(result.second == fakeUser.currentLives)
    }

    @Test
    fun `invoke should return increment lives`() = runBlocking {
        // --- ARRANGE ---
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val yesterdayMillis =
            yesterday.atStartOfDay().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
        val fakeUser = User(
            id = "fakeId",
            name = "fakeName",
            totalPoints = 0,
            totalPointsPossible = 0,
            currentStreak = 2,
            currentLives = 0,
            lastLoginDate = yesterdayMillis
        )

        coEvery { repository.updateStreak(currentStreak = any(), currentLives = any(), lastLoginDate = any(), name = any()) } returns Result.success(Unit)

        // --- ACT ---
        val result = useCase.invoke(fakeUser)

        // --- ASSERT ---
        assert(result.first == fakeUser.currentStreak + 1)
        assert(result.second == fakeUser.currentLives + 1)
    }

    @Test
    fun `invoke should reset streak but not lives`() = runBlocking {
        // --- ARRANGE ---
        val today = LocalDate.now()
        val twoDaysAgo = today.minusDays(2)
        val twoDaysAgoMillis =
            twoDaysAgo.atStartOfDay().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
        val fakeUser = User(
            id = "fakeId",
            name = "fakeName",
            totalPoints = 0,
            totalPointsPossible = 0,
            currentStreak = 4,
            currentLives = 1,
            lastLoginDate = twoDaysAgoMillis
        )

        coEvery { repository.updateStreak(any(), any(), any(), any()) } returns Result.success(Unit)

        // --- ACT ---
        val result = useCase.invoke(fakeUser)

        // --- ASSERT ---
        assert(result.first == 1)
        assert(result.second == fakeUser.currentLives)

    }

    @Test
    fun `invoke should increment 3 lives on the 7th streak day`() = runBlocking {
        // --- ARRANGE ---
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val yesterdayMillis =
            yesterday.atStartOfDay().toInstant(java.time.ZoneOffset.UTC).toEpochMilli()
        val fakeUser = User(
            id = "fakeId",
            name = "fakeName",
            totalPoints = 0,
            totalPointsPossible = 0,
            currentStreak = 6,
            currentLives = 2,
            lastLoginDate = yesterdayMillis
        )
        coEvery { repository.updateStreak(any(), any(), any(), any()) } returns Result.success(Unit)

        // --- ACT ---
        val result = useCase.invoke(fakeUser)

        // --- ASSERT ---
        assert(result.first == fakeUser.currentStreak + 1)
        assert(result.second == fakeUser.currentLives + 3)
    }
}