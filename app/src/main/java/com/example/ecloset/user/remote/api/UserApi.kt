package com.example.ecloset.user.remote.api

import com.example.ecloset.user.remote.dto.ChangePasswordRequest
import com.example.ecloset.user.remote.dto.UpdateUserRequestDto
import com.example.ecloset.user.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserApi {
	@GET("api/users/profile")
	suspend fun getProfile(): UserDto

	@PUT("api/users/profile")
	suspend fun updateProfile(
		@Body request: UpdateUserRequestDto
	): UserDto

	@DELETE("api/users/profile")
	suspend fun deleteProfile()

	@POST("api/users/change-password")
	suspend fun changePassword(
		@Body request: ChangePasswordRequest
	)
}
