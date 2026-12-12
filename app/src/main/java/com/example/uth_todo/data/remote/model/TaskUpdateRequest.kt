package com.example.uth_todo.data.remote.model

data class TaskUpdateRequest(
    val title: String? = null,
    val note: String? = null,
    val category: String? = null,
    val date: String? = null,
    val time: String? = null,
    val priority: String? = null,
    val remind: Boolean? = null,
    val done: Boolean? = null,
    val subtasks: List<SubtaskResponse>? = null
)
