package com.autostop.remote.auth

import android.content.Context
import com.autostop.remote.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(private val context: Context) {
    private val auth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser? get() = auth.currentUser
    val uid: String? get() = auth.currentUser?.uid
    val email: String get() = auth.currentUser?.email ?: ""
    val isSignedIn: Boolean get() = auth.currentUser != null

    private val googleClient: GoogleSignInClient by lazy {
        val opts = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        GoogleSignIn.getClient(context, opts)
    }

    fun signInIntent() = googleClient.signInIntent

    suspend fun handleSignInResult(data: android.content.Intent?): Result<FirebaseUser> {
        return try {
            if (data == null) return Result.failure(Exception("Sign-in cancelled"))
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken ?: return Result.failure(Exception("No ID token"))
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val user = auth.signInWithCredential(credential).await().user
                ?: return Result.failure(Exception("Auth user null"))
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signOut() {
        try { auth.signOut() } catch (_: Exception) {}
        try { googleClient.signOut().await() } catch (_: Exception) {}
    }
}
