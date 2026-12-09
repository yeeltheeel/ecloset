package com.example.ecloset.user.remote.interceptor

import com.example.ecloset.user.data.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
	private val sessionManager: SessionManager
) : Interceptor {
	override fun intercept(chain: Interceptor.Chain): Response {
		val request = chain.request()

		val path = request.url.encodedPath
		if (path.contains("/api/auth/")) {
			return chain.proceed(request)
		}

		val token = sessionManager.getAccessToken()

		val newRequest = if (!token.isNullOrEmpty()) {
			request.newBuilder()
				.header("Authorization", "Bearer $token")
				.build()
		} else {
			request
		}

		return chain.proceed(newRequest)
	}
}
