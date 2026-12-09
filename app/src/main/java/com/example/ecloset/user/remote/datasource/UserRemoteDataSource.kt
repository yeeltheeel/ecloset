package com.example.ecloset.user.remote.datasource

import com.example.ecloset.user.local.UserInfo
import com.example.ecloset.user.remote.api.UserApi
import com.example.ecloset.user.remote.api.safeApiCall
import com.example.ecloset.user.remote.dto.ChangePasswordRequest
import com.example.ecloset.user.remote.dto.UpdateUserRequestDto
import com.example.ecloset.user.remote.dto.UserDto
import com.example.ecloset.user.remote.dto.toUi
import javax.inject.Inject

class UserRemoteDataSource @Inject constructor(
	private val api: UserApi
) {
	suspend fun getProfile(): Result<UserDto> = safeApiCall {
		api.getProfile()
	}

	suspend fun updateProfile(req: UpdateUserRequestDto): Result<UserDto> = safeApiCall {
		api.updateProfile(req)
	}

	suspend fun deleteProfile(): Result<Unit> = safeApiCall {
		api.deleteProfile()
	}

	suspend fun changePassword(req: ChangePasswordRequest): Result<Unit> = safeApiCall {
		api.changePassword(req)
	}
}
