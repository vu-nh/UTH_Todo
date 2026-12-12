package com.example.uth_todo.ui.viewmodel

import com.example.uth_todo.data.model.Task

/**
 * Trạng thái UI dùng chung (Single Source of Truth) cho các màn hình theo mô hình MVVM.
 */
data class TaskUiState(
    val allTasks: List<Task> = emptyList(),
    // Dữ liệu cho HomeScreen
    val todayTasks: List<Task> = emptyList(),
    val todayCompletedCount: Int = 0,
    val todayTotalCount: Int = 0,
    val studyRemainingCount: Int = 0,
    val lifeRemainingCount: Int = 0,
    // Dữ liệu cho NotificationScreen
    val overdueTasks: List<Task> = emptyList(),
    val todayReminderTasks: List<Task> = emptyList(),
    val upcomingReminderTasks: List<Task> = emptyList(),
    val hasPendingNotifications: Boolean = false,
    // Dữ liệu cho ProfileScreen
    val totalCompletedCount: Int = 0,
    val totalPendingCount: Int = 0,
    val completionPercent: Int = 0,
    val weeklyCompletedCounts: List<Int> = List(7) { 0 },
    // Trạng thái mạng / xử lý
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val totalNotificationCount: Int
        get() = overdueTasks.size + todayReminderTasks.size + upcomingReminderTasks.size
}
