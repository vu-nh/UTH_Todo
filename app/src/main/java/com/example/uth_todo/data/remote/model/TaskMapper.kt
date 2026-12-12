package com.example.uth_todo.data.remote.model

import com.example.uth_todo.data.model.Category
import com.example.uth_todo.data.model.Subtask
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.lifeCategory
import com.example.uth_todo.data.model.studyCategory

fun SubtaskResponse.toSubtask(): Subtask {
    return Subtask(
        title = title,
        done = done
    )
}

fun Subtask.toSubtaskResponse(): SubtaskResponse {
    return SubtaskResponse(
        title = title,
        done = done
    )
}

fun TaskResponse.toTask(): Task {
    val taskCategory = when (category.lowercase()) {
        "study" -> studyCategory
        "life" -> lifeCategory
        else -> Category(0, "Khác")
    }

    return Task(
        id = id,
        title = title,
        category = taskCategory,
        time = time,
        isCompleted = done,
        priority = TaskPriority.fromApi(priority),
        note = note.orEmpty(),
        date = date,
        remind = remind,
        subtasks = subtasks.orEmpty().map { it.toSubtask() }
    )
}
