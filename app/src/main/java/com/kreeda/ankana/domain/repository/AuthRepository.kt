package com.kreeda.ankana.domain.repository

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(email: String, password: String): Result<User>
    suspend fun logout()
    fun getCurrentUser(): User?
    fun isLoggedIn(): Boolean
}
