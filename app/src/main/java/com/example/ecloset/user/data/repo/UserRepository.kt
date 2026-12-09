package com.example.ecloset.user.data.repo

import com.example.ecloset.user.data.ConnectionMode
import com.example.ecloset.user.data.ConnectionModeManager
import com.example.ecloset.user.local.ClosetItemData
import com.example.ecloset.user.local.UserInfo
import com.example.ecloset.user.local.datasource.LocalDataSource
import com.example.ecloset.user.remote.datasource.UserRemoteDataSource
import com.example.ecloset.user.remote.dto.ChangePasswordRequest
import com.example.ecloset.user.remote.dto.UpdateUserRequestDto
import com.example.ecloset.user.remote.dto.UserDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
	private val remote: UserRemoteDataSource,
	private val local: LocalDataSource,
	private val modeManager: ConnectionModeManager
) {
	private val isLocal get() = modeManager.isLocal()

	suspend fun getProfile(): Result<UserInfo> {
		return if (isLocal) local.getProfile() else remote.getProfile()
	}

	suspend fun updateProfile(request: UpdateUserRequestDto): Result<UserInfo> {
		return if (isLocal) local.updateProfile(request) else remote.updateProfile(request)
	}

	suspend fun deleteProfile(): Result<Unit> {
		return if (isLocal) local.deleteProfile() else remote.deleteProfile()
	}

	suspend fun changePassword(request: ChangePasswordRequest): Result<Unit> {
		return if (isLocal) local.changePassword(request) else remote.changePassword(request)
	}
}
