package com.example.uth_todo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.uth_todo.data.model.Subtask
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.lifeCategory
import com.example.uth_todo.data.model.studyCategory
import com.example.uth_todo.data.repository.TaskRepository
import com.example.uth_todo.utils.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel(
    private val repository: TaskRepository = TaskRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    private var hasLoadedOnce = false

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun getTaskById(id: Int): Task? {
        return _uiState.value.allTasks.find { it.id == id }
    }

    // Lọc danh sách công việc theo từ khóa và danh mục cho TaskListScreen
    fun filterTasks(
        tasks: List<Task>,
        query: String,
        categoryFilter: String
    ): Pair<List<Task>, List<Task>> {
        val filtered = tasks.filter { task ->
            val matchesSearch = task.title.contains(query, ignoreCase = true) ||
                task.note.contains(query, ignoreCase = true)
            val matchesCategory = when (categoryFilter) {
                studyCategory.name -> task.category.id == studyCategory.id || task.category.name == studyCategory.name
                lifeCategory.name -> task.category.id == lifeCategory.id || task.category.name == lifeCategory.name
                else -> true
            }
            matchesSearch && matchesCategory
        }

        val pending = filtered
            .filter { !it.isCompleted }
            .sortedWith(
                compareBy<Task> { DateUtils.normalizeApiDate(it.date) ?: "9999-12-31" }
                    .thenBy { it.time }
            )
        val completed = filtered.filter { it.isCompleted }

        return pending to completed
    }

    // Tải lần đầu nếu chưa tải
    fun loadTasksIfNeeded(token: String) {
        if (!hasLoadedOnce) {
            loadTasks(token)
        }
    }

    // Lấy danh sách công việc từ Repository
    fun loadTasks(token: String) {
        if (token.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val tasks = repository.getTasks(token)
                hasLoadedOnce = true
                updateTasksState(
                    tasks = tasks,
                    isLoading = false,
                    isSaving = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Không thể tải dữ liệu"
                )
            }
        }
    }

    // Tạo công việc mới
    fun createTask(
        token: String,
        title: String,
        note: String,
        categoryApi: String,
        date: String,
        time: String,
        priority: TaskPriority,
        remind: Boolean,
        subtasks: List<Subtask>,
        onSuccess: (Task) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (token.isBlank()) {
            val msg = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            _uiState.value = _uiState.value.copy(errorMessage = msg)
            onError(msg)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            try {
                val created = repository.createTask(
                    token = token,
                    title = title,
                    note = note,
                    categoryApi = categoryApi,
                    date = date,
                    time = time,
                    priority = priority,
                    remind = remind,
                    subtasks = subtasks
                )
                updateTasksState(
                    tasks = _uiState.value.allTasks + created,
                    isLoading = false,
                    isSaving = false,
                    errorMessage = null
                )
                onSuccess(created)
            } catch (e: Exception) {
                val msg = e.message ?: "Không thể tạo công việc"
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = msg)
                onError(msg)
            }
        }
    }

    // Đảo / cập nhật trạng thái hoàn thành công việc (PATCH)
    fun updateTaskDone(
        token: String,
        id: Int,
        done: Boolean,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (token.isBlank()) {
            val msg = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            _uiState.value = _uiState.value.copy(errorMessage = msg)
            onError(msg)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(errorMessage = null)

            try {
                val updatedTask = repository.updateTaskDone(
                    token = token,
                    id = id,
                    done = done
                )
                val updatedList = _uiState.value.allTasks.map { task ->
                    if (task.id == id) updatedTask else task
                }
                updateTasksState(
                    tasks = updatedList,
                    isLoading = _uiState.value.isLoading,
                    isSaving = false,
                    errorMessage = null
                )
                onSuccess()
            } catch (e: Exception) {
                val msg = e.message ?: "Không thể cập nhật công việc"
                _uiState.value = _uiState.value.copy(errorMessage = msg)
                onError(msg)
            }
        }
    }

    // Cập nhật chi tiết công việc
    fun updateTaskDetails(
        token: String,
        id: Int,
        title: String,
        note: String,
        categoryApi: String,
        date: String,
        time: String,
        priority: TaskPriority,
        remind: Boolean,
        subtasks: List<Subtask>,
        onSuccess: (Task) -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (token.isBlank()) {
            val msg = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            _uiState.value = _uiState.value.copy(errorMessage = msg)
            onError(msg)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            try {
                val updatedTask = repository.updateTaskDetails(
                    token = token,
                    id = id,
                    title = title,
                    note = note,
                    categoryApi = categoryApi,
                    date = date,
                    time = time,
                    priority = priority,
                    remind = remind,
                    subtasks = subtasks
                )
                val updatedList = _uiState.value.allTasks.map { task ->
                    if (task.id == id) updatedTask else task
                }
                updateTasksState(
                    tasks = updatedList,
                    isLoading = false,
                    isSaving = false,
                    errorMessage = null
                )
                onSuccess(updatedTask)
            } catch (e: Exception) {
                val msg = e.message ?: "Không thể cập nhật chi tiết công việc"
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = msg)
                onError(msg)
            }
        }
    }

    // Cập nhật danh sách việc nhỏ (subtasks)
    fun updateSubtasks(
        token: String,
        id: Int,
        subtasks: List<Subtask>,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (token.isBlank()) {
            val msg = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            _uiState.value = _uiState.value.copy(errorMessage = msg)
            onError(msg)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            try {
                val updatedTask = repository.updateSubtasks(
                    token = token,
                    id = id,
                    subtasks = subtasks
                )
                val updatedList = _uiState.value.allTasks.map { task ->
                    if (task.id == id) updatedTask else task
                }
                updateTasksState(
                    tasks = updatedList,
                    isLoading = false,
                    isSaving = false,
                    errorMessage = null
                )
                onSuccess()
            } catch (e: Exception) {
                val msg = e.message ?: "Không thể cập nhật việc nhỏ"
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = msg)
                onError(msg)
            }
        }
    }

    // Xóa công việc
    fun deleteTask(
        token: String,
        id: Int,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (token.isBlank()) {
            val msg = "Chưa cấu hình MOCK_API_TOKEN trong local.properties"
            _uiState.value = _uiState.value.copy(errorMessage = msg)
            onError(msg)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)

            try {
                repository.deleteTask(token = token, id = id)
                val remaining = _uiState.value.allTasks.filterNot { it.id == id }
                updateTasksState(
                    tasks = remaining,
                    isLoading = false,
                    isSaving = false,
                    errorMessage = null
                )
                onSuccess()
            } catch (e: Exception) {
                val msg = e.message ?: "Không thể xóa công việc"
                _uiState.value = _uiState.value.copy(isSaving = false, errorMessage = msg)
                onError(msg)
            }
        }
    }

    // Tổng hợp toàn bộ dữ liệu dẫn xuất (Home, Notification, Profile) tập trung tại ViewModel
    private fun updateTasksState(
        tasks: List<Task>,
        isLoading: Boolean,
        isSaving: Boolean,
        errorMessage: String?
    ) {
        val today = DateUtils.getTodayIsoDate()

        val todayTasks = tasks
            .filter { DateUtils.normalizeApiDate(it.date) == today }
            .sortedBy { it.time }

        val pendingTasks = tasks.filter { !it.isCompleted }

        val overdueTasks = pendingTasks
            .filter { DateUtils.isOverdue(it.date) }
            .sortedBy { it.date }

        val todayReminderTasks = pendingTasks
            .filter { DateUtils.normalizeApiDate(it.date) == today }
            .sortedBy { it.time }

        val upcomingReminderTasks = pendingTasks
            .filter {
                val normalized = DateUtils.normalizeApiDate(it.date)
                normalized != null && normalized > today &&
                    (it.remind || it.priority == TaskPriority.HIGH)
            }
            .sortedBy { it.date }

        val totalCompleted = tasks.count { it.isCompleted }
        val totalPending = tasks.size - totalCompleted
        val completionPercent = if (tasks.isNotEmpty()) (totalCompleted * 100) / tasks.size else 0

        val weeklyCounts = IntArray(7)
        tasks.filter { it.isCompleted }.forEach { task ->
            val idx = DateUtils.getDayOfWeekIndexInCurrentWeek(task.date)
            if (idx != null && idx in 0..6) {
                weeklyCounts[idx]++
            }
        }

        _uiState.value = TaskUiState(
            allTasks = tasks,
            todayTasks = todayTasks,
            todayCompletedCount = todayTasks.count { it.isCompleted },
            todayTotalCount = todayTasks.size,
            studyRemainingCount = tasks.count { it.category.id == studyCategory.id && !it.isCompleted },
            lifeRemainingCount = tasks.count { it.category.id == lifeCategory.id && !it.isCompleted },
            overdueTasks = overdueTasks,
            todayReminderTasks = todayReminderTasks,
            upcomingReminderTasks = upcomingReminderTasks,
            hasPendingNotifications = overdueTasks.isNotEmpty() || todayReminderTasks.isNotEmpty() || upcomingReminderTasks.isNotEmpty(),
            totalCompletedCount = totalCompleted,
            totalPendingCount = totalPending,
            completionPercent = completionPercent,
            weeklyCompletedCounts = weeklyCounts.toList(),
            isLoading = isLoading,
            isSaving = isSaving,
            errorMessage = errorMessage
        )
    }
}
