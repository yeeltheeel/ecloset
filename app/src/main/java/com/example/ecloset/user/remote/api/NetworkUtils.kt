package com.example.ecloset.user.remote.api

import com.example.ecloset.user.remote.dto.ErrorResponse
import com.example.ecloset.user.remote.dto.ValidationErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException

suspend fun <T> safeApiCall(apiCall: suspend () -> T): Result<T> {
	return try {
		Result.success(apiCall())
	} catch (e: HttpException) {
		val errorBody = e.response()?.errorBody()?.string()
		val errorMsg = try {
			val validation = Gson().fromJson(errorBody, ValidationErrorResponse::class.java)
			if (validation?.error != null) {
				validation.error
			} else {
				val generic = Gson().fromJson(errorBody, ErrorResponse::class.java)
				generic?.error ?: "HTTP Error ${e.code()}"
			}
		} catch (ex: Exception) {
			"HTTP Error ${e.code()}"
		}
		Result.failure(Exception(errorMsg))
	} catch (e: Exception) {
		Result.failure(e) // IOException, etc.
	}
}
