package com.example.uth_todo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.studyCategory
import com.example.uth_todo.ui.components.home.BottomNavigationBar
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.example.uth_todo.utils.DateUtils

@Composable
fun NotificationScreen(
    taskViewModel: TaskViewModel,
    onNavigateToHome: () -> Unit = {},
    onNavigateToTaskList: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onTaskClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val uiState by taskViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (!isPreview) {
            taskViewModel.loadTasksIfNeeded(ApiConfig.MOCK_API_TOKEN)
        }
    }

    NotificationContent(
        overdueTasks = uiState.overdueTasks,
        todayReminderTasks = uiState.todayReminderTasks,
        upcomingReminderTasks = uiState.upcomingReminderTasks,
        isLoading = uiState.isLoading,
        hasAnyTasks = uiState.allTasks.isNotEmpty(),
        onNavigateToHome = onNavigateToHome,
        onNavigateToTaskList = onNavigateToTaskList,
        onNavigateToProfile = onNavigateToProfile,
        onAddClick = onAddClick,
        onTaskClick = onTaskClick,
        onMarkDone = { task ->
            taskViewModel.updateTaskDone(
                token = ApiConfig.MOCK_API_TOKEN,
                id = task.id,
                done = true,
                onSuccess = {
                    Toast.makeText(context, "Đã hoàn thành: ${task.title}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    )
}

@Composable
private fun NotificationContent(
    overdueTasks: List<Task>,
    todayReminderTasks: List<Task>,
    upcomingReminderTasks: List<Task>,
    isLoading: Boolean,
    hasAnyTasks: Boolean,
    onNavigateToHome: () -> Unit,
    onNavigateToTaskList: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onAddClick: () -> Unit,
    onTaskClick: (Int) -> Unit,
    onMarkDone: (Task) -> Unit
) {
    val totalCount = overdueTasks.size + todayReminderTasks.size + upcomingReminderTasks.size

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = "Thông báo",
                onItemSelected = { item ->
                    when (item) {
                        "Trang chủ" -> onNavigateToHome()
                        "Danh sách" -> onNavigateToTaskList()
                        "Cài đặt" -> onNavigateToProfile()
                    }
                },
                onAddClick = onAddClick
            )
        },
        containerColor = Color(0xFFF7F8FC)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Thông báo",
                    fontSize = 28.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W700,
                    color = Color(0xFF1F2937)
                )

                Text(
                    text = "$totalCount nhắc nhở",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    color = Color(0xFF6B7280)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (isLoading && !hasAnyTasks) {
                Text(
                    text = "Đang tải thông báo...",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    color = Color(0xFF6B7280)
                )
            } else if (totalCount == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🎉", fontSize = 36.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Không có nhắc nhở nào đang chờ!",
                        fontSize = 16.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFF1F2937)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Các công việc quá hạn, hôm nay hoặc có bật nhắc nhở sẽ hiển thị tại đây.",
                        fontSize = 13.sp,
                        fontFamily = BeVietnamProFontFamily,
                        color = Color(0xFF6B7280)
                    )
                }
            } else {
                if (overdueTasks.isNotEmpty()) {
                    NotificationSectionHeader("QUÁ HẠN", Color(0xFFDC2626))
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        overdueTasks.forEach { task ->
                            NotificationTaskCard(
                                task = task,
                                badgeText = "Quá hạn",
                                badgeBg = Color(0xFFFEE2E2),
                                badgeColor = Color(0xFFDC2626),
                                onClick = { onTaskClick(task.id) },
                                onMarkDone = { onMarkDone(task) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                if (todayReminderTasks.isNotEmpty()) {
                    NotificationSectionHeader("HÔM NAY", Color(0xFF2F5BEA))
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        todayReminderTasks.forEach { task ->
                            NotificationTaskCard(
                                task = task,
                                badgeText = if (task.remind) "Nhắc trước 15p" else "Hôm nay",
                                badgeBg = Color(0xFFEEF2FF),
                                badgeColor = Color(0xFF2F5BEA),
                                onClick = { onTaskClick(task.id) },
                                onMarkDone = { onMarkDone(task) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }

                if (upcomingReminderTasks.isNotEmpty()) {
                    NotificationSectionHeader("SẮP TỚI & ƯU TIÊN CAO", Color(0xFFD97706))
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        upcomingReminderTasks.forEach { task ->
                            val isHigh = task.priority == TaskPriority.HIGH
                            NotificationTaskCard(
                                task = task,
                                badgeText = if (isHigh) "Gấp" else "Có nhắc nhở",
                                badgeBg = if (isHigh) Color(0xFFFEE2E2) else Color(0xFFFFF4E5),
                                badgeColor = if (isHigh) Color(0xFFDC2626) else Color(0xFFD97706),
                                onClick = { onTaskClick(task.id) },
                                onMarkDone = { onMarkDone(task) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun NotificationSectionHeader(title: String, color: Color) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontFamily = BeVietnamProFontFamily,
        fontWeight = FontWeight.W700,
        color = color
    )
}

@Composable
private fun NotificationTaskCard(
    task: Task,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    onClick: () -> Unit,
    onMarkDone: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.5.dp, Color(0xFFD1D5DB), CircleShape)
                .clickable { onMarkDone() }
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 15.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.W600,
                color = Color(0xFF1F2937)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${task.category.name} · ${DateUtils.formatDisplayDateTime(task.date, task.time)}",
                fontSize = 12.sp,
                fontFamily = BeVietnamProFontFamily,
                color = Color(0xFF6B7280)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(badgeBg)
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = badgeText,
                fontSize = 11.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.W600,
                color = badgeColor
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NotificationScreenPreview() {
    NotificationContent(
        overdueTasks = emptyList(),
        todayReminderTasks = listOf(
            Task(
                id = 1,
                title = "Nộp bài tập Lập trình di động",
                category = studyCategory,
                time = "17:00",
                isCompleted = false,
                priority = TaskPriority.HIGH,
                date = DateUtils.getTodayIsoDate(),
                remind = true
            )
        ),
        upcomingReminderTasks = emptyList(),
        isLoading = false,
        hasAnyTasks = true,
        onNavigateToHome = {},
        onNavigateToTaskList = {},
        onNavigateToProfile = {},
        onAddClick = {},
        onTaskClick = {},
        onMarkDone = {}
    )
}
