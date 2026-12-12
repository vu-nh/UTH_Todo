package com.example.uth_todo.data.repository

import com.example.uth_todo.data.model.Subtask
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.remote.RetrofitClient
import com.example.uth_todo.data.remote.model.TaskCreateRequest
import com.example.uth_todo.data.remote.model.TaskUpdateRequest
import com.example.uth_todo.data.remote.model.toSubtaskResponse
import com.example.uth_todo.data.remote.model.toTask

class TaskRepository {

    // Lấy danh sách công việc (map từ DTO sang Domain Model Task)
    suspend fun getTasks(token: String): List<Task> {
        return RetrofitClient.taskApiService
            .getTasks(authorization = "Bearer $token")
            .map { it.toTask() }
    }

    // Tạo công việc mới
    suspend fun createTask(
        token: String,
        title: String,
        note: String,
        categoryApi: String,
        date: String,
        time: String,
        priority: TaskPriority,
        remind: Boolean,
        subtasks: List<Subtask>
    ): Task {
        val request = TaskCreateRequest(
            title = title,
            note = note,
            category = categoryApi,
            date = date,
            time = time,
            priority = priority.toApi(),
            remind = remind,
            done = false,
            subtasks = subtasks.map { it.toSubtaskResponse() }
        )
        return RetrofitClient.taskApiService
            .createTask(
                authorization = "Bearer $token",
                request = request
            )
            .toTask()
    }

    // Cập nhật trạng thái hoàn thành
    suspend fun updateTaskDone(
        token: String,
        id: Int,
        done: Boolean
    ): Task {
        return RetrofitClient.taskApiService
            .updateTask(
                id = id,
                authorization = "Bearer $token",
                request = TaskUpdateRequest(done = done)
            )
            .toTask()
    }

    // Cập nhật thông tin chi tiết công việc
    suspend fun updateTaskDetails(
        token: String,
        id: Int,
        title: String,
        note: String,
        categoryApi: String,
        date: String,
        time: String,
        priority: TaskPriority,
        remind: Boolean,
        subtasks: List<Subtask>
    ): Task {
        val request = TaskUpdateRequest(
            title = title,
            note = note,
            category = categoryApi,
            date = date,
            time = time,
            priority = priority.toApi(),
            remind = remind,
            subtasks = subtasks.map { it.toSubtaskResponse() }
        )
        return RetrofitClient.taskApiService
            .updateTask(
                id = id,
                authorization = "Bearer $token",
                request = request
            )
            .toTask()
    }

    // Cập nhật danh sách việc nhỏ (subtasks)
    suspend fun updateSubtasks(
        token: String,
        id: Int,
        subtasks: List<Subtask>
    ): Task {
        return RetrofitClient.taskApiService
            .updateTask(
                id = id,
                authorization = "Bearer $token",
                request = TaskUpdateRequest(
                    subtasks = subtasks.map { it.toSubtaskResponse() }
                )
            )
            .toTask()
    }

    // Xóa công việc
    suspend fun deleteTask(
        token: String,
        id: Int
    ) {
        val response = RetrofitClient.taskApiService.deleteTask(
            id = id,
            authorization = "Bearer $token"
        )
        if (!response.isSuccessful) {
            throw Exception("Không thể xóa công việc (HTTP ${response.code()})")
        }
    }
}
