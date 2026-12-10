package com.example.ecloset.user.remote.interceptor

import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.remote.api.AuthApi
import com.example.ecloset.user.remote.dto.RefreshTokenRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Provider

class TokenAuthenticator(
	private val sessionManager: SessionManager,
	private val authApi: AuthApi
) : Authenticator {
	constructor(
		sessionManager: SessionManager,
		authApiProvider: Provider<AuthApi>
	) : this(sessionManager, authApiProvider.get())

	override fun authenticate(route: Route?, response: Response): Request? {
		// avoid infinite loops
		if (responseCount(response) >= 2)
			return null

		val refreshToken = sessionManager.getRefreshToken() ?: return null

		return runBlocking {
			try {
				val newTokens = authApi.refresh(RefreshTokenRequestDto(refreshToken))
				sessionManager.saveTokens(
					newTokens.accessToken,
					newTokens.refreshToken
				)

				// retry original failed request with new token
				response.request.newBuilder()
					.header("Authorization", "Bearer ${newTokens.accessToken}")
					.build()
			} catch (e: Exception) {
				// refresh token fail
				sessionManager.clear()
				null
			}
		}
	}

	private fun responseCount(response: Response): Int {
		var count = 1
		var prior = response.priorResponse
		while (prior != null) {
			count++
			prior = prior.priorResponse
		}
		return count
	}
}