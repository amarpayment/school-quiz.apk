package com.example.data.firebase

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.UUID

sealed class AuthState {
    data object Initial : AuthState()
    data object Loading : AuthState()
    data class Authenticated(val user: FirebaseUser) : AuthState()
    data object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

class FirebaseAuthManager(private val context: Context) {
    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Throwable) {
        Log.w(TAG, "FirebaseAuth not initialized or available: ${e.message}")
        null
    }
    
    private val credentialManager: CredentialManager? = try {
        CredentialManager.create(context)
    } catch (e: Throwable) {
        Log.w(TAG, "CredentialManager not available: ${e.message}")
        null
    }

    private val _authState = MutableStateFlow<AuthState>(
        auth?.currentUser?.let { AuthState.Authenticated(it) } ?: AuthState.Unauthenticated
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val currentUser: FirebaseUser?
        get() = auth?.currentUser

    val isUserSignedIn: Boolean
        get() = auth?.currentUser != null

    init {
        try {
            auth?.addAuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                if (user != null) {
                    _authState.value = AuthState.Authenticated(user)
                } else {
                    _authState.value = AuthState.Unauthenticated
                }
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Could not add auth state listener", e)
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<FirebaseUser> {
        val currentAuth = auth
        val cm = credentialManager
        if (currentAuth == null || cm == null) {
            _authState.value = AuthState.Error("Firebase অথবা Google Play Services এই ডিভাইসে কনফিগার করা নেই।")
            return Result.failure(Exception("Firebase or CredentialManager not initialized"))
        }

        _authState.value = AuthState.Loading
        return try {
            val rawNonce = UUID.randomUUID().toString()
            val md = MessageDigest.getInstance("SHA-256")
            val digest = md.digest(rawNonce.toByteArray())
            val hashedNonce = digest.fold("") { str, it -> str + "%02x".format(it) }

            // Using standard GoogleId Option
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId("65260249063-android.apps.googleusercontent.com") // fallback / default clientId
                .setAutoSelectEnabled(false)
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result: GetCredentialResponse = cm.getCredential(
                request = request,
                context = activity
            )

            val credential = result.credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = currentAuth.signInWithCredential(authCredential).await()
                val user = authResult.user ?: throw Exception("Firebase user is null after sign in")
                _authState.value = AuthState.Authenticated(user)
                Result.success(user)
            } else {
                throw Exception("Received unsupported credential type: ${credential.type}")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.d(TAG, "User cancelled Google Sign-in", e)
            _authState.value = currentAuth.currentUser?.let { AuthState.Authenticated(it) } ?: AuthState.Unauthenticated
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-in failed", e)
            val msg = e.localizedMessage ?: "সাইন ইন ব্যর্থ হয়েছে। দয়া করে আবার চেষ্টা করুন।"
            _authState.value = AuthState.Error(msg)
            Result.failure(e)
        }
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (e: Throwable) {
            Log.w(TAG, "Error during signOut", e)
        }
        _authState.value = AuthState.Unauthenticated
    }

    companion object {
        private const val TAG = "FirebaseAuthManager"
    }
}
