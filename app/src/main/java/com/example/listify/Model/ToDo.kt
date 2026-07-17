package com.example.listify.Model

data class ToDo(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val isCompleted: Boolean = false
)