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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.lifeCategory
import com.example.uth_todo.data.model.studyCategory
import com.example.uth_todo.ui.components.home.BottomNavigationBar
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.example.uth_todo.utils.DateUtils

@Composable
fun TaskListScreen(
    taskViewModel: TaskViewModel = viewModel(),
    initialCategoryFilter: String = "Tất cả",
    onNavigateToHome: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onTaskClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    val uiState by taskViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember(initialCategoryFilter) {
        mutableStateOf(
            if (initialCategoryFilter in listOf("Tất cả", "Học tập", "Cuộc sống")) {
                initialCategoryFilter
            } else {
                "Tất cả"
            }
        )
    }

    LaunchedEffect(Unit) {
        if (!isPreview) {
            taskViewModel.loadTasksIfNeeded(ApiConfig.MOCK_API_TOKEN)
        }
    }

    val sourceTasks = if (isPreview) sampleTasks else uiState.allTasks
    val (pendingTasks, completedTasks) = remember(sourceTasks, searchQuery, selectedCategoryFilter) {
        taskViewModel.filterTasks(
            tasks = sourceTasks,
            query = searchQuery,
            categoryFilter = selectedCategoryFilter
        )
    }

    TaskListContent(
        pendingTasks = pendingTasks,
        completedTasks = completedTasks,
        searchQuery = searchQuery,
        selectedCategoryFilter = selectedCategoryFilter,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        hasAnyTasks = sourceTasks.isNotEmpty(),
        onSearchQueryChange = { searchQuery = it },
        onCategoryFilterChange = { selectedCategoryFilter = it },
        onRetry = { taskViewModel.loadTasks(ApiConfig.MOCK_API_TOKEN) },
        onNavigateToHome = onNavigateToHome,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToProfile = onNavigateToProfile,
        onAddClick = onAddClick,
        onTaskClick = { task -> onTaskClick(task.id) },
        onToggleTask = { task ->
            taskViewModel.updateTaskDone(
                token = ApiConfig.MOCK_API_TOKEN,
                id = task.id,
                done = !task.isCompleted,
                onSuccess = {
                    if (!task.isCompleted) {
                        Toast.makeText(context, "Tuyệt, đã xong một việc!", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    )
}

@Composable
private fun TaskListContent(
    pendingTasks: List<Task>,
    completedTasks: List<Task>,
    searchQuery: String = "",
    selectedCategoryFilter: String = "Tất cả",
    isLoading: Boolean = false,
    errorMessage: String? = null,
    hasAnyTasks: Boolean = true,
    onSearchQueryChange: (String) -> Unit = {},
    onCategoryFilterChange: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onTaskClick: (Task) -> Unit = {},
    onToggleTask: (Task) -> Unit = {}
) {
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = "Danh sách",
                onItemSelected = { item ->
                    when (item) {
                        "Trang chủ" -> onNavigateToHome()
                        "Thông báo" -> onNavigateToNotifications()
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
                    text = "Danh sách",
                    fontSize = 28.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W700,
                    color = Color(0xFF1F2937)
                )

                Text(
                    text = "${pendingTasks.size} việc chưa xong",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W400,
                    color = Color(0xFF6B7280)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                placeholder = {
                    Text(
                        text = "Tìm công việc",
                        fontSize = 15.sp,
                        fontFamily = BeVietnamProFontFamily,
                        color = Color(0xFF8E8E93)
                    )
                },
                leadingIcon = {
                    Text(text = "🔍", fontSize = 14.sp)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFEFEFF4),
                    unfocusedContainerColor = Color(0xFFEFEFF4),
                    focusedBorderColor = Color(0xFF2F5BEA),
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Tất cả", "Học tập", "Cuộc sống").forEach { category ->
                    val isSelected = selectedCategoryFilter == category
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Color(0xFF1C1C1E) else Color.White)
                            .border(
                                width = if (isSelected) 0.dp else 1.dp,
                                color = Color(0xFFE5E7EB),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onCategoryFilterChange(category) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            fontSize = 14.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.W600,
                            color = if (isSelected) Color.White else Color(0xFF1F2937)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (isLoading && !hasAnyTasks) {
                Text(
                    text = "Đang tải công việc...",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    color = Color(0xFF6B7280)
                )
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Color(0xFFDC2626),
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Thử lại",
                    color = Color(0xFF2F5BEA),
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onRetry() }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (!isLoading && errorMessage == null && pendingTasks.isEmpty() && completedTasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "Không tìm thấy công việc phù hợp" else "Chưa có công việc nào",
                        fontSize = 15.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFF1F2937)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Bấm nút + phía dưới để tạo công việc mới nhé.",
                        fontSize = 13.sp,
                        fontFamily = BeVietnamProFontFamily,
                        color = Color(0xFF9CA3AF)
                    )
                }
            }

            if (pendingTasks.isNotEmpty()) {
                Text(
                    text = "CẦN LÀM",
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF6B7280)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pendingTasks.forEach { task ->
                        TaskListCard(
                            task = task,
                            onToggle = { onToggleTask(task) },
                            onClick = { onTaskClick(task) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            if (completedTasks.isNotEmpty()) {
                Text(
                    text = "ĐÃ XONG",
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF6B7280)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    completedTasks.forEach { task ->
                        TaskListCard(
                            task = task,
                            onToggle = { onToggleTask(task) },
                            onClick = { onTaskClick(task) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TaskListCard(
    task: Task,
    onToggle: () -> Unit,
    onClick: () -> Unit
) {
    val isStudy = task.category.name == "Học tập"
    val formattedTime = if (task.date.isNotBlank()) {
        DateUtils.formatDisplayDateTime(task.date, task.time)
    } else {
        task.time
    }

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
                .background(if (task.isCompleted) Color(0xFF2F5BEA) else Color.Transparent)
                .border(
                    width = if (task.isCompleted) 0.dp else 1.5.dp,
                    color = if (task.isCompleted) Color.Transparent else Color(0xFFD1D5DB),
                    shape = CircleShape
                )
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            if (task.isCompleted) {
                Text(text = "✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                fontSize = 15.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.W500,
                color = if (task.isCompleted) Color(0xFF9CA3AF) else Color(0xFF1F2937),
                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
            )

            if (!task.isCompleted) {
                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = task.category.name,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isStudy) Color(0xFFEEF2FF) else Color(0xFFFFF4E5))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        color = if (isStudy) Color(0xFF526CE5) else Color(0xFFE69A36),
                        fontSize = 12.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = formattedTime,
                        color = Color(0xFF9CA3AF),
                        fontSize = 12.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W400
                    )
                }
            }
        }

        if (task.priority == TaskPriority.HIGH && !task.isCompleted) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFFEE2E2))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "Gấp",
                    fontSize = 11.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFFDC2626)
                )
            }
        }
    }
}

private val sampleTasks = listOf(
    Task(1, "Ôn chương 3 – Cấu trúc dữ liệu", studyCategory, "Hôm nay, 14:00", false, TaskPriority.MEDIUM),
    Task(2, "Đi chợ mua đồ cho tuần", lifeCategory, "Hôm nay, 17:30", false, TaskPriority.LOW),
    Task(3, "Gọi điện về nhà", lifeCategory, "Ngày mai, 21:00", false, TaskPriority.LOW),
    Task(4, "Họp nhóm đồ án", studyCategory, "Tuần này, 20:00", false, TaskPriority.HIGH),
    Task(5, "Tập thể dục 30 phút", lifeCategory, "06:30", true, TaskPriority.LOW),
    Task(6, "Nộp bài tập Lập trình di động", studyCategory, "09:00", true, TaskPriority.HIGH)
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TaskListScreenPreview() {
    TaskListContent(
        pendingTasks = sampleTasks.filter { !it.isCompleted },
        completedTasks = sampleTasks.filter { it.isCompleted }
    )
}
