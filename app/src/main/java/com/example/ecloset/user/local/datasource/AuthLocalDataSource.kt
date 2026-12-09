package com.example.ecloset.user.local.datasource

import com.example.ecloset.user.data.MockData
import com.example.ecloset.user.remote.dto.AuthResponseDto
import com.example.ecloset.user.remote.dto.LoginRequestDto
import com.example.ecloset.user.remote.dto.RegisterRequestDto
import javax.inject.Inject

class AuthLocalDataSource @Inject constructor() {
	suspend fun login(request: LoginRequestDto): Result<AuthResponseDto> {
		return Result.success(
			AuthResponseDto(
				accessToken = "mock-access-token-login",
				refreshToken = "mock-refresh-token-login",
				userId = MockData.testUser.id,
				username = MockData.testUser.username,
				email = MockData.testUser.email
			)
		)
	}

	suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto> {
		return Result.success(
			AuthResponseDto(
				accessToken = "mock-access-token-login",
				refreshToken = "mock-refresh-token-login",
				userId = MockData.testUser.id,
				username = MockData.testUser.username,
				email = MockData.testUser.email
			)
		)
	}

	suspend fun refresh(refreshToken: String): Result<AuthResponseDto> {
		return Result.success(
			AuthResponseDto(
				accessToken = "mock-access-token-login",
				refreshToken = "mock-refresh-token-login",
				userId = MockData.testUser.id,
				username = MockData.testUser.username,
				email = MockData.testUser.email
			)
		)
	}
}
