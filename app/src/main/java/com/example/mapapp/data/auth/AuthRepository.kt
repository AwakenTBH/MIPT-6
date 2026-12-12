package com.example.mapapp.data.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class AuthUser(
    val uid: String,
    val email: String?
)

interface AuthRepository {
    val authState: StateFlow<AuthUser?>
    val currentUser: AuthUser?
    suspend fun signIn(email: String, password: String): Result<AuthUser>
    suspend fun register(email: String, password: String): Result<AuthUser>
    fun signOut()
}

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    private val _authState = MutableStateFlow(firebaseAuth.currentUser?.toAuthUser())
    override val authState: StateFlow<AuthUser?> = _authState.asStateFlow()

    override val currentUser: AuthUser?
        get() = firebaseAuth.currentUser?.toAuthUser() ?: _authState.value

    private val authStateListener = FirebaseAuth.AuthStateListener { auth ->
        _authState.value = auth.currentUser?.toAuthUser()
    }

    init {
        firebaseAuth.addAuthStateListener(authStateListener)
    }

    override suspend fun signIn(email: String, password: String): Result<AuthUser> {
        return runAuthTask(
            execute = { firebaseAuth.signInWithEmailAndPassword(email.trim(), password) },
            fallbackError = "Sign in failed. Please check your credentials."
        )
    }

    override suspend fun register(email: String, password: String): Result<AuthUser> {
        return runAuthTask(
            execute = { firebaseAuth.createUserWithEmailAndPassword(email.trim(), password) },
            fallbackError = "Registration failed. Please try again."
        )
    }

    override fun signOut() {
        firebaseAuth.signOut()
        _authState.value = null
    }

    private suspend fun runAuthTask(
        execute: () -> com.google.android.gms.tasks.Task<com.google.firebase.auth.AuthResult>,
        fallbackError: String
    ): Result<AuthUser> = suspendCancellableCoroutine { continuation ->
        execute().addOnCompleteListener { task ->
            if (!continuation.isActive) return@addOnCompleteListener
            if (task.isSuccessful) {
                val user = (task.result?.user ?: firebaseAuth.currentUser)?.toAuthUser()
                if (user != null) {
                    _authState.value = user
                    continuation.resume(Result.success(user))
                } else {
                    continuation.resume(Result.failure(IllegalStateException(fallbackError)))
                }
            } else {
                val mappedMessage = mapFirebaseAuthError(task.exception, fallbackError)
                continuation.resume(Result.failure(Exception(mappedMessage, task.exception)))
            }
        }
    }

    private fun mapFirebaseAuthError(exception: Exception?, fallback: String): String =
        when (exception) {
            is FirebaseAuthWeakPasswordException ->
                "Password is too weak. Use at least 6 characters."
            is FirebaseAuthInvalidCredentialsException ->
                "Invalid email or password."
            is FirebaseAuthUserCollisionException ->
                "An account with this email already exists."
            is FirebaseAuthInvalidUserException ->
                "No account found for this email."
            is FirebaseNetworkException ->
                "Network error. Check your internet connection and try again."
            else -> exception?.localizedMessage ?: fallback
        }

    private fun FirebaseUser.toAuthUser(): AuthUser = AuthUser(uid = uid, email = email)
}
