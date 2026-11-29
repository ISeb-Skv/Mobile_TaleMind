package com.talentmind.mobile.data.repository

import com.talentmind.mobile.data.local.TokenManager
import com.talentmind.mobile.data.remote.ApiService
import javax.inject.Inject

class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val tokenManager: TokenManager // <-- Добавили
) {
    suspend fun login(email: String, password: String): Result<String> {
        return try {
            val response = api.login(email, password)
            if (response.isSuccessful && response.body() != null) {
                val token = response.body()!!.access_token
                tokenManager.saveToken(token) // <-- Сохраняем токен
                Result.success(token)
            } else {
                Result.failure(Exception("Ошибка: неверный email или пароль"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Сетевая ошибка: проверьте интернет"))
        }
    }

    // Метод для проверки, авторизован ли пользователь
    fun isUserLoggedIn(): Boolean {
        return !tokenManager.getToken().isNullOrEmpty()
    }

    fun logout() {
        tokenManager.clearToken()
    }
}