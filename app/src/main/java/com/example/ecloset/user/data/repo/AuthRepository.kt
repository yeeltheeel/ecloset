package com.example.ecloset.user.data.repo

import com.example.ecloset.user.data.ConnectionMode
import com.example.ecloset.user.data.ConnectionModeManager
import com.example.ecloset.user.local.datasource.AuthLocalDataSource
import com.example.ecloset.user.remote.datasource.AuthRemoteDataSource
import com.example.ecloset.user.remote.dto.AuthResponseDto
import com.example.ecloset.user.remote.dto.LoginRequestDto
import com.example.ecloset.user.remote.dto.RefreshTokenRequestDto
import com.example.ecloset.user.remote.dto.RegisterRequestDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
	private val remote: AuthRemoteDataSource,
	private val local: AuthLocalDataSource,
	private val modeManager: ConnectionModeManager
) {
	private val isLocal get() = modeManager.isLocal()

	suspend fun login(request: LoginRequestDto): Result<AuthResponseDto> {
		return if (isLocal) local.login(request) else remote.login(request)
	}

	suspend fun register(request: RegisterRequestDto): Result<AuthResponseDto> {
		return if (isLocal) local.register(request) else remote.register(request)
	}

	suspend fun refresh(refreshToken: String): Result<AuthResponseDto> {
		return if (isLocal)
			local.refresh(refreshToken)
		else
			remote.refresh(RefreshTokenRequestDto(refreshToken))
	}
}
