package com.iturrizaga.fairplay.features.auth

/** Same minimum the API enforces on POST /auth/signup. Login is not checked. */
const val SIGNUP_MIN_PASSWORD_LENGTH = 8
const val SIGNUP_MAX_PASSWORD_BYTES = 72

fun passwordTooLong(password: String): Boolean = password.toByteArray(Charsets.UTF_8).size > SIGNUP_MAX_PASSWORD_BYTES

fun canSignup(
    name: String,
    email: String,
    password: String,
    confirmPassword: String
): Boolean {
    return name.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty() && confirmPassword.isNotEmpty()
}

data class SignupErrors(val name: Boolean, val email: Boolean, val password: Boolean, val passwordTooLong: Boolean, val confirmation: Boolean) {
    val hasErrors: Boolean get() = name || email || password || passwordTooLong || confirmation
}

fun signupErrors(name: String, email: String, password: String, confirmation: String): SignupErrors = SignupErrors(
    name = name.isBlank(),
    email = !validAccessEmail(email),
    password = password.length < SIGNUP_MIN_PASSWORD_LENGTH,
    passwordTooLong = passwordTooLong(password),
    confirmation = confirmation != password
)

fun validAccessEmail(email: String): Boolean =
    email.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))

fun canLogin(email: String, password: String, isLoading: Boolean): Boolean =
    email.isNotEmpty() && password.isNotEmpty() && !isLoading
