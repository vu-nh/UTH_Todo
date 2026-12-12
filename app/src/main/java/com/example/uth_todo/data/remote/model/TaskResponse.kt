package com.example.uth_todo.data.remote.model

data class TaskResponse(
    val id: Int,
    val title: String,
    val note: String? = "",
    val category: String = "study",
    val date: String = "",
    val time: String = "",
    val priority: String = "medium",
    val remind: Boolean = false,
    val done: Boolean = false,
    val subtasks: List<SubtaskResponse>? = emptyList()
)
