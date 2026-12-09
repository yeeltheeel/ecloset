package com.example.ecloset.user.remote.dto

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class UserDto(
	@SerializedName("id")
	val id: Int,
	@SerializedName("username")
	val username: String,
	@SerializedName("email")
	val email: String,
//	@SerializedName("avatarUrl")
//	val avatarUrl: String?,
	@SerializedName("birthday")
	val birthday: LocalDate?,
	@SerializedName("latitude")
	val latitude: Double?,
	@SerializedName("longitude")
	val longitude: Double?
)

data class UpdateUserRequestDto(
	@SerializedName("username")
	val username: String,
	@SerializedName("birthday")
	val birthday: LocalDate? = null,
	@SerializedName("latitude")
	val latitude: Double? = null,
	@SerializedName("longitude")
	val longitude: Double? = null
)
data class ChangePasswordRequest(
	@SerializedName("oldPassword")
	val oldPassword: String,
	@SerializedName("newPassword")
	val newPassword: String
)
