package com.nutritrack.app.auth

import android.accounts.AccountManager
import android.content.Context
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

data class GoogleAccountInfo(
    val email: String,
    val displayName: String,
    val photoUrl: String?
)

object GoogleAuthManager {

    /**
     * Native Android OS Google Account Picker Intent.
     * Works on all Android devices with Google accounts configured, without requiring
     * a pre-registered server OAuth Client ID in Google Cloud Console for local debug builds.
     */
    fun getSignInIntent(context: Context): Intent {
        return AccountManager.newChooseAccountIntent(
            null,
            null,
            arrayOf("com.google"),
            null,
            null,
            null,
            null
        )
    }

    /**
     * Fallback or legacy Google Play Services sign-in client.
     */
    fun getGoogleSignInClient(context: Context): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        return GoogleSignIn.getClient(context, gso)
    }

    fun getLastSignedInAccount(context: Context): GoogleAccountInfo? {
        val gmsAccount = GoogleSignIn.getLastSignedInAccount(context)
        if (gmsAccount != null && !gmsAccount.email.isNullOrBlank()) {
            return GoogleAccountInfo(
                email = gmsAccount.email ?: "",
                displayName = gmsAccount.displayName ?: "",
                photoUrl = gmsAccount.photoUrl?.toString()
            )
        }
        return null
    }

    /**
     * Parses the result from either AccountManager.newChooseAccountIntent or GoogleSignInClient.
     */
    fun parseSignInResult(data: Intent?): GoogleAccountInfo? {
        if (data == null) return null

        // 1. Check if AccountManager returned the selected account name (email)
        val accountName = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        if (!accountName.isNullOrBlank()) {
            val formattedName = accountName.substringBefore("@")
                .split(".", "_", "-")
                .filter { it.isNotBlank() }
                .joinToString(" ") { part ->
                    part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                }
            return GoogleAccountInfo(
                email = accountName,
                displayName = formattedName,
                photoUrl = null
            )
        }

        // 2. Check if Google Play Services Sign-In returned an account
        return try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)
            if (account != null && !account.email.isNullOrBlank()) {
                GoogleAccountInfo(
                    email = account.email ?: "",
                    displayName = account.displayName ?: "",
                    photoUrl = account.photoUrl?.toString()
                )
            } else null
        } catch (_: Exception) {
            null
        }
    }

    fun signOut(context: Context, onComplete: () -> Unit = {}) {
        try {
            val client = getGoogleSignInClient(context)
            client.signOut().addOnCompleteListener {
                onComplete()
            }
        } catch (_: Exception) {
            onComplete()
        }
    }
}
