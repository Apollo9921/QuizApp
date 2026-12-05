package com.apollo9921.quizrise.data.repository

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CreateRestoreCredentialRequest
import androidx.credentials.CreateRestoreCredentialResponse
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetRestoreCredentialOption
import androidx.credentials.RestoreCredential
import androidx.credentials.exceptions.ClearCredentialException
import androidx.credentials.exceptions.restorecredential.E2eeUnavailableException
import com.apollo9921.quizrise.domain.repository.RestoreAuthManager
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.functions.functions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.collections.mapOf

class RestoreAuthManagerImpl(
    context: Context
) : RestoreAuthManager {

    private val appContext = context.applicationContext
    private val credentialManager = CredentialManager.create(appContext)
    private val functions = Firebase.functions

    override suspend fun createRestoreCredential() {
        if (FirebaseAuth.getInstance().currentUser == null) return

        try {
            val challengeResult = functions
                .getHttpsCallable("getRestoreRegistrationChallenge")
                .call()
                .await()

            val optionsJson = (challengeResult.data as? Map<*, *>)?.get("optionsJson") as? String
                ?: return

            val result = try {
                credentialManager.createCredential(
                    context = appContext,
                    request = CreateRestoreCredentialRequest(
                        requestJson = optionsJson,
                        isCloudBackupEnabled = true
                    )
                ) as CreateRestoreCredentialResponse
            } catch (_: E2eeUnavailableException) {
                credentialManager.createCredential(
                    context = appContext,
                    request = CreateRestoreCredentialRequest(
                        requestJson = optionsJson,
                        isCloudBackupEnabled = false
                    )
                ) as CreateRestoreCredentialResponse
            }

            functions
                .getHttpsCallable("registerRestoreCredential")
                .call(mapOf("registrationResponseJson" to result.responseJson))
                .await()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            e.printStackTrace()
        }
    }

    override suspend fun tryZeroTapRestoreSignIn(): Boolean {
        if (FirebaseAuth.getInstance().currentUser != null) return true

        return try {
            val sessionId = UUID.randomUUID().toString()

            val challengeResult = functions
                .getHttpsCallable("getRestoreAuthChallenge")
                .call(mapOf("sessionId" to sessionId))
                .await()

            val optionsJson = (challengeResult.data as? Map<*, *>)?.get("optionsJson") as? String
                ?: return false

            val getRequest = GetCredentialRequest(
                credentialOptions = listOf(GetRestoreCredentialOption(optionsJson))
            )

            val result = credentialManager.getCredential(
                context = appContext,
                request = getRequest
            )
            val credential = result.credential as? RestoreCredential ?: return false

            val verifyResult = functions
                .getHttpsCallable("verifyRestoreCredential")
                .call(
                    mapOf(
                        "sessionId" to sessionId,
                        "authenticationResponseJson" to credential.authenticationResponseJson
                    )
                )
                .await()

            val customToken = (verifyResult.data as? Map<*, *>)?.get("customToken") as? String
                ?: return false

            FirebaseAuth.getInstance().signInWithCustomToken(customToken).await()
            true
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            false
        }
    }

    override suspend fun clearRestoreCredential() {
        try {
            if (FirebaseAuth.getInstance().currentUser != null) {
                functions
                    .getHttpsCallable("deleteRestoreCredentials")
                    .call()
                    .await()
            }
        } catch (e: Exception) {
            if (e is CancellationException) throw e
        }

        try {
            credentialManager.clearCredentialState(
                ClearCredentialStateRequest(
                    requestType = ClearCredentialStateRequest.TYPE_CLEAR_RESTORE_CREDENTIAL
                )
            )
        } catch (_: ClearCredentialException) {

        }
    }
}