package com.apollo9921.quizrise.domain.repository

interface RestoreAuthManager {
    suspend fun createRestoreCredential()
    suspend fun tryZeroTapRestoreSignIn(): Boolean
    suspend fun clearRestoreCredential()
}