package com.kreeda.ankana.domain.usecase.auth

import com.kreeda.ankana.core.Result
import com.kreeda.ankana.domain.model.User
import com.kreeda.ankana.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String, confirmPassword: String): Result<User> {
        if (email.isBlank()) return Result.Error("Email cannot be empty")
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            return Result.Error("Enter a valid email address")
        if (password.isBlank()) return Result.Error("Password cannot be empty")
        if (password.length < 6) return Result.Error("Password must be at least 6 characters")
        if (password != confirmPassword) return Result.Error("Passwords do not match")
        return authRepository.register(email.trim(), password)
    }
}
