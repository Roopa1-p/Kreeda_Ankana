package com.kreeda.ankana.data.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.data.remote.FirebaseAuthDataSource
import com.kreeda.ankana.domain.model.User
import com.kreeda.ankana.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authDataSource: FirebaseAuthDataSource
) : AuthRepository {
    override suspend fun login(email: String, password: String): Result<User> =
        authDataSource.login(email, password)

    override suspend fun register(email: String, password: String): Result<User> =
        authDataSource.register(email, password)

    override suspend fun logout() = authDataSource.logout()

    override fun getCurrentUser(): User? = authDataSource.getCurrentUser()

    override fun isLoggedIn(): Boolean = authDataSource.isLoggedIn()
}
