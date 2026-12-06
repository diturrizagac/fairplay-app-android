package com.iturrizaga.fairplay.features.auth

/** Same minimum the API enforces on POST /auth/signup. Login is not checked. */
const val SIGNUP_MIN_PASSWORD_LENGTH = 8

fun canSignup(
    name: String,
    email: String,
    password: String,
    confirmPassword: String
): Boolean {
    return name.isNotEmpty() &&
        email.isNotEmpty() &&
        password.length >= SIGNUP_MIN_PASSWORD_LENGTH &&
        password == confirmPassword
}
