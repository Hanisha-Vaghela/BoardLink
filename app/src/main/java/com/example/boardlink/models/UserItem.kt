package com.example.boardlink.models

data class UserItem(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    var status: String
)