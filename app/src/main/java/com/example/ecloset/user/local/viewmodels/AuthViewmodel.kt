package com.example.ecloset.user.local.viewmodels

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ecloset.R
import com.example.ecloset.user.data.SessionManager
import com.example.ecloset.user.data.repo.AuthRepository
import com.example.ecloset.user.local.AuthResult
import com.example.ecloset.user.local.LoginFormState
import com.example.ecloset.user.local.MIN_PASSWORD_LENGTH
import com.example.ecloset.user.local.RegFormState
import com.example.ecloset.user.local.UserState
import com.example.ecloset.user.remote.dto.LoginRequestDto
import com.example.ecloset.user.remote.dto.RegisterRequestDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
	private val authRepository: AuthRepository,
	private val sessionManager: SessionManager
): ViewModel() {

	private val _regFormState = MutableStateFlow(RegFormState())
	val regFormState: StateFlow<RegFormState> = _regFormState.asStateFlow()

	private val _loginFormState = MutableStateFlow(LoginFormState())
	val loginFormState: StateFlow<LoginFormState> = _loginFormState.asStateFlow()

	private val _authResult = MutableStateFlow<AuthResult?>(null)
	val authResult: StateFlow<AuthResult?> = _authResult.asStateFlow()

	fun register() {
		val current = _regFormState.value

		val usernameError = if (current.username.isBlank()) R.string.username_error else null
		val emailError = if (!current.email.isValidEmail()) R.string.email_error else null
		val passwordError = if (current.password.length < MIN_PASSWORD_LENGTH) R.string.password_error else null
		val confirmError = if (current.password != current.confirmPassword) R.string.confirm_password_error else null

		val hasErrors = listOfNotNull(usernameError, emailError, passwordError, confirmError).isNotEmpty()

		if (hasErrors) {
			_regFormState.update {
				it.copy(
					usernameError = usernameError,
					emailError = emailError,
					passwordError = passwordError,
					confirmPasswordError = confirmError
				)
			}
			return
		}

		viewModelScope.launch {
			_regFormState.update { it.copy(isSubmitting = true) }
			_authResult.value = null

			val result = authRepository.register(
				RegisterRequestDto(
					username = current.username,
					email = current.email,
					password = current.password,
					birthday = LocalDate.now() // current.birthday
				)
			)

			result.fold(
				onSuccess = { response ->
					sessionManager.setSession(
						userId = response.userId,
						accessToken = response.accessToken,
						refreshToken = response.refreshToken
					)
					_authResult.value = AuthResult.Success(
						userId = response.userId.toString(),
						token = response.accessToken
					)
				},
				onFailure = { error ->
					_authResult.value = AuthResult.Failure(R.string.error_generic)
				}
			)

			_regFormState.update { it.copy(isSubmitting = false) }
		}
	}

	fun login() {
		val current = _loginFormState.value

		val emailError = if (!current.email.isValidEmail()) R.string.email_error else null
		val passwordError = if (current.password.length < MIN_PASSWORD_LENGTH) R.string.password_error else null

		if (emailError != null || passwordError != null) {
			_loginFormState.update {
				it.copy(
					emailError = emailError,
					passwordError = passwordError
				)
			}
			return
		}

		viewModelScope.launch {
			_loginFormState.update { it.copy(isSubmitting = true) }
			_authResult.value = null

			val result = authRepository.login(
				LoginRequestDto(
					email = current.email,
					password = current.password
				)
			)

			result.fold(
				onSuccess = { response ->
					sessionManager.setSession(
						userId = response.userId,
						accessToken = response.accessToken,
						refreshToken = response.refreshToken
					)
					_authResult.value = AuthResult.Success(
						userId = response.userId.toString(),
						token = response.accessToken
					)
				},
				onFailure = { error ->
					_authResult.value = AuthResult.Failure(R.string.error_generic)
				}
			)

			_loginFormState.update { it.copy(isSubmitting = false) }
		}
	}

	fun updateRegUsername(value: String) = _regFormState.update {
		it.copy(
			username = value,
			usernameError = null
		)
	}

	fun updateRegEmail(value: String) = _regFormState.update {
		it.copy(
			email = value,
			emailError = null
		)
	}

	fun updateRegPassword(value: String) = _regFormState.update {
		it.copy(
			password = value,
			passwordError = null
		)
	}

	fun updateRegConfirmPassword(value: String) = _regFormState.update {
		it.copy(
			confirmPassword = value,
			confirmPasswordError = null
		)
	}

	fun updateRegCode(value: String) = _regFormState.update {
		// email code, check if value is same as sent
		it.copy(
			code = value
		)
	}

	fun updateLoginEmail(value: String) = _loginFormState.update {
		it.copy(
			email = value,
			emailError = null
		)
	}

	fun updateLoginPassword(value: String) = _loginFormState.update {
		it.copy(
			password = value,
			passwordError = null
		)
	}

	fun updateLoginCode(value: String) = _loginFormState.update {
		// email code, check if value is same as sent
		it.copy(
			confirmCode = value,
			codeError = null
		)
	}

	fun logOut(){
		sessionManager.clear()
	}

	fun clearResult() {
		_authResult.value = null
	}
}

private fun String.isValidEmail(): Boolean =
	isNotBlank() && Patterns.EMAIL_ADDRESS.matcher(this).matches()
