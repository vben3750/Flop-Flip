package com.example.data

import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "GoogleAuthHelper"

sealed class AuthResult {
    data class Success(val user: FirebaseUser) : AuthResult()
    data object Cancelled : AuthResult()
    data class Error(val message: String) : AuthResult()
}

/**
 * Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption` + `GetGoogleIdOption`).
 * One credential option per request; never uses anonymous or email/password auth.
 */
object GoogleAuthHelper {

    suspend fun signInWithGoogle(activityContext: Context): AuthResult {
        val webClientId = runCatching {
            activityContext.getString(R.string.default_web_client_id)
        }.getOrDefault("")
        if (webClientId.isBlank()) {
            return AuthResult.Error("Google Sign-In client ID is not configured.")
        }

        val credentialManager = CredentialManager.create(activityContext)

        // Primary: explicit Sign-In with Google dialog
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val primaryRequest = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        val credentialResult = try {
            credentialManager.getCredential(activityContext, primaryRequest)
        } catch (e: GetCredentialCancellationException) {
            return AuthResult.Cancelled
        } catch (e: NoCredentialException) {
            // Fallback: standard Google ID option (one option per request)
            val fallbackOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val fallbackRequest = GetCredentialRequest.Builder()
                .addCredentialOption(fallbackOption)
                .build()
            try {
                credentialManager.getCredential(activityContext, fallbackRequest)
            } catch (ce: GetCredentialCancellationException) {
                return AuthResult.Cancelled
            } catch (fe: GetCredentialException) {
                Log.w(TAG, "Fallback Google Sign-In failed", fe)
                return AuthResult.Error(fe.localizedMessage ?: "No Google account available on device.")
            }
        } catch (e: GetCredentialException) {
            Log.w(TAG, "Primary Google Sign-In failed", e)
            return AuthResult.Error(e.localizedMessage ?: "Google Sign-In could not complete.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected sign-in error", e)
            return AuthResult.Error(e.localizedMessage ?: "Unexpected sign-in error.")
        }

        return try {
            val googleCred = GoogleIdTokenCredential.createFrom(credentialResult.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authRes = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
            val user = authRes.user
            if (user != null) {
                AuthResult.Success(user)
            } else {
                AuthResult.Error("Firebase sign-in returned no user.")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase credential exchange failed", e)
            AuthResult.Error(e.localizedMessage ?: "Could not verify Google sign-in.")
        }
    }

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            runCatching { FirebaseAuth.getInstance().signOut() }
            runCatching {
                CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
            }
        }
    }
}
