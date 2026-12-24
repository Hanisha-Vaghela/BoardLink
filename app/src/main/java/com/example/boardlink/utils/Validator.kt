package com.example.boardlink.utils

import android.util.Patterns
import android.widget.EditText

object Validator {
    fun text(field: EditText): String = field.text.toString().trim()

    fun required(field: EditText): Boolean =
        text(field).isNotEmpty() || fail(field, "This field is required")

    fun email(field: EditText): Boolean =
        Patterns.EMAIL_ADDRESS.matcher(text(field)).matches() || fail(field, "Enter a valid email")

    fun password(field: EditText): Boolean =
        field.length() >= 6 || fail(field, "Use at least 6 characters")

    fun matches(field: EditText, other: EditText): Boolean =
        field.text.toString() == other.text.toString() || fail(field, "Passwords do not match")

    /** Shows the error on the field and returns false. */
    private fun fail(field: EditText, message: String): Boolean {
        field.error = message
        field.requestFocus()
        return false
    }
}
