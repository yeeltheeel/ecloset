package com.example.ecloset.user.remote.dto

import com.google.gson.annotations.SerializedName
import java.time.LocalDate

data class RegisterRequestDto(
	@SerializedName("username")
	val username: String,
	@SerializedName("email")
	val email: String,
	@SerializedName("password")
	val password: String,
	@SerializedName("birthday")
	val birthday: LocalDate,
//	@SerializedName("code")
//	val code: String
)

data class LoginRequestDto(
	@SerializedName("email")
	val email: String,
	@SerializedName("password")
	val password: String,
//	@SerializedName("code")
//	val code: String
)

data class RefreshTokenRequestDto(
	@SerializedName("refreshToken")
	val refreshToken: String
)

data class AuthResponseDto(
	@SerializedName("accessToken")
	val accessToken: String,
	@SerializedName("refreshToken")
	val refreshToken: String,
	@SerializedName("userId")
	val userId: Int,
	@SerializedName("username")
	val username: String,
	@SerializedName("email")
	val email: String
)
