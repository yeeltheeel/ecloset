package com.example.ecloset.user.remote.dto

data class ErrorResponse(
	val error: String
)

data class ValidationErrorResponse(
	val error: String,
	val details: Map<String, String>?
)
