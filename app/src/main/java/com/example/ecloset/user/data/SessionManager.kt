package com.example.ecloset.user.data

import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.core.content.edit
import com.example.ecloset.BuildConfig
import javax.inject.Inject
import javax.inject.Singleton

data class Session(
	val userId: Int,
	val accessToken: String,
	val refreshToken: String
)

@Singleton
class SessionManager @Inject constructor(
	private val prefs: SharedPreferences
) {
	private val _session = MutableStateFlow<Session?>(null)
	val session: StateFlow<Session?> = _session.asStateFlow()

	companion object {
		private const val KEY_USER_ID = "session_user_id"
		private const val KEY_ACCESS_TOKEN = "session_access_token"
		private const val KEY_REFRESH_TOKEN = "session_refresh_token"
	}

	init {
		// load existing session from SharedPreferences on app startup
		_session.value = loadFromPrefs()
	}

	fun setSession(userId: Int, accessToken: String, refreshToken: String) {
		val s = Session(userId, accessToken, refreshToken)
		_session.value = s
		prefs.edit {
			putInt(KEY_USER_ID, s.userId)
			putString(KEY_ACCESS_TOKEN, s.accessToken)
			putString(KEY_REFRESH_TOKEN, s.refreshToken)
		}
	}

	fun currentUserId(): Int? = _session.value?.userId
	fun getAccessToken(): String? = _session.value?.accessToken
	fun getRefreshToken(): String? = _session.value?.refreshToken

	private fun loadFromPrefs(): Session? {
		val id = prefs.getInt(KEY_USER_ID, -1)
		val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null)
		val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null)

		if (id != -1 && !accessToken.isNullOrEmpty()) {
			return Session(id, accessToken, refreshToken ?: "")
		}

		// auto login as mock user 1 when nothing is saved (debug)
		if (BuildConfig.DEBUG) {
			val devSession = Session(
				userId = 1,
				accessToken = "dev-token",
				refreshToken = "dev-refresh-token"
			)
			prefs.edit {
				putInt(KEY_USER_ID, devSession.userId)
				putString(KEY_ACCESS_TOKEN, devSession.accessToken)
				putString(KEY_REFRESH_TOKEN, devSession.refreshToken)
			}
			return devSession
		}

		return null
	}

	fun saveTokens(accessToken: String, refreshToken: String){
		val currentSession = _session.value ?: return

		val updatedSession = currentSession.copy(
			accessToken = accessToken,
			refreshToken = refreshToken
		)
		_session.value = updatedSession

		prefs.edit {
			putString(KEY_ACCESS_TOKEN, accessToken)
			putString(KEY_REFRESH_TOKEN, refreshToken)
		}
	}

	fun clear() {
		_session.value = null
		prefs.edit {
			remove(KEY_USER_ID)
			remove(KEY_ACCESS_TOKEN)
			remove(KEY_REFRESH_TOKEN)
		}
	}
}
