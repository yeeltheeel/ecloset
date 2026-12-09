package com.example.ecloset.user.remote.datasource

import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.remote.api.AuthApi
import com.example.ecloset.user.remote.api.safeApiCall
import com.example.ecloset.user.remote.dto.AuthResponseDto
import com.example.ecloset.user.remote.dto.LoginRequestDto
import com.example.ecloset.user.remote.dto.RefreshTokenRequestDto
import com.example.ecloset.user.remote.dto.RegisterRequestDto
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
	private val api: AuthApi,
	private val sessionManager: SessionManager
) {
	suspend fun login(request: LoginRequestDto): Result<AuthResponseDto> = safeApiCall {
		val response = api.login(request)
		sessionManager.setSession(
			response.userId,
			response.accessToken,
			response.refreshToken
		)
		response
	}

	suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto> = safeApiCall {
		val response = api.register(request)
		sessionManager.setSession(
			response.userId,
			response.accessToken,
			response.refreshToken
		)
		response
	}

	suspend fun refresh(request: RefreshTokenRequestDto): Result<AuthResponseDto> = safeApiCall {
		val response = api.refresh(request)
		sessionManager.setSession(
			response.userId,
			response.accessToken,
			response.refreshToken
		)
		response
	}
}
