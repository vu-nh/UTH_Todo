package com.example.uth_todo.data.model

data class Subtask(
    val title: String,
    val done: Boolean
)

data class Task(
    val id: Int,
    val title: String,
    val category: Category,
    val time: String,
    val isCompleted: Boolean,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val note: String = "",
    val date: String = "",
    val remind: Boolean = false,
    val subtasks: List<Subtask> = emptyList()
)
