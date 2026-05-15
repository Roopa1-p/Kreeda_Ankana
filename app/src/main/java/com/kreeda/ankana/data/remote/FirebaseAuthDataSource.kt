package com.kreeda.ankana.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun login(email: String, password: String): Result<User> = try {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: return Result.Error("Login failed")
        Result.Success(User(uid = uid, email = email))
    } catch (e: Exception) {
        Result.Error(e.message ?: "Login failed", e)
    }

    suspend fun register(email: String, password: String): Result<User> = try {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: return Result.Error("Registration failed")
        Result.Success(User(uid = uid, email = email))
    } catch (e: Exception) {
        Result.Error(e.message ?: "Registration failed", e)
    }

    fun logout() = firebaseAuth.signOut()

    fun getCurrentUser(): User? = firebaseAuth.currentUser?.let {
        User(uid = it.uid, email = it.email ?: "")
    }

    fun isLoggedIn(): Boolean = firebaseAuth.currentUser != null
}
