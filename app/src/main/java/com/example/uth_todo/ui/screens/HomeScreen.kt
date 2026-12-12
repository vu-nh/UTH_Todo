package com.example.uth_todo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uth_todo.R
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.data.model.lifeCategory
import com.example.uth_todo.data.model.studyCategory
import com.example.uth_todo.ui.components.home.*
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun HomeScreen(
    taskViewModel: TaskViewModel = viewModel(),
    onNavigateToTaskList: (String?) -> Unit = {},
    onNavigateToTaskDetail: (Int) -> Unit = {},
    onNavigateToAddTask: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val uiState by taskViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current

    // Thông tin người dùng hiện tại từ Firebase (nếu đã đăng nhập Google)
    val currentUser = remember(isPreview) {
        if (!isPreview) {
            try {
                Firebase.auth.currentUser
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    val displayName = currentUser?.displayName?.trim().orEmpty()
    val userEmail = currentUser?.email?.trim().orEmpty()
    val firstName = displayName.split(" ").lastOrNull().orEmpty()
    val greetingText = if (firstName.isNotEmpty()) "Chào $firstName!" else "Chào bạn!"
    val userInitial = when {
        displayName.isNotEmpty() -> displayName.first().uppercase()
        userEmail.isNotEmpty() -> userEmail.first().uppercase()
        else -> "K"
    }

    // Gọi ViewModel tải dữ liệu khi mở Home lần đầu
    LaunchedEffect(Unit) {
        if (!isPreview) {
            taskViewModel.loadTasksIfNeeded(ApiConfig.MOCK_API_TOKEN)
        }
    }

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                selectedItem = "Trang chủ",
                onItemSelected = { item ->
                    when (item) {
                        "Danh sách" -> onNavigateToTaskList(null)
                        "Thông báo" -> onNavigateToNotifications()
                        "Cài đặt" -> onNavigateToProfile()
                    }
                },
                onAddClick = onNavigateToAddTask
            )
        },
        containerColor = Color(0xFFF7F8FC)
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFF5F5F7))
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
        ) {
            HomeHeader(
                userInitial = userInitial,
                greetingText = greetingText,
                hasNotificationDot = uiState.hasPendingNotifications,
                onAvatarClick = onNavigateToProfile,
                onNotificationClick = onNavigateToNotifications
            )

            Spacer(modifier = Modifier.height(20.dp))

            ProgressCard(
                completedTasks = uiState.todayCompletedCount,
                totalTasks = uiState.todayTotalCount
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryCard(
                    modifier = Modifier.weight(1f),
                    categoryName = studyCategory.name,
                    remainingTasks = uiState.studyRemainingCount,
                    iconPainter = painterResource(id = R.drawable.home_icon1),
                    backgroundColor = Color(0xFFFFFFFF),
                    iconBackgroundColor = Color(0xFFE6EDFF),
                    onClick = { onNavigateToTaskList(studyCategory.name) }
                )

                CategoryCard(
                    modifier = Modifier.weight(1f),
                    categoryName = lifeCategory.name,
                    remainingTasks = uiState.lifeRemainingCount,
                    iconPainter = painterResource(id = R.drawable.home_icon2),
                    backgroundColor = Color(0xFFFFFFFF),
                    iconBackgroundColor = Color(0xFFFFEBD9),
                    onClick = { onNavigateToTaskList(lifeCategory.name) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Việc hôm nay",
                    fontSize = 19.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W700,
                    color = Color(0xFF1F2937)
                )

                Text(
                    text = "Xem tất cả",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W500,
                    color = Color(0xFF2F5BEA),
                    modifier = Modifier.clickable {
                        onNavigateToTaskList(null)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading && uiState.todayTasks.isEmpty()) {
                Text(
                    text = "Đang tải công việc...",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily
                )
            }

            val errorMsg = uiState.errorMessage
            if (errorMsg != null) {
                Text(
                    text = errorMsg,
                    color = Color(0xFFDC2626),
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Thử lại",
                    color = Color(0xFF2F5BEA),
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        taskViewModel.loadTasks(ApiConfig.MOCK_API_TOKEN)
                    }
                )
            }

            if (!uiState.isLoading && errorMsg == null && uiState.todayTasks.isEmpty()) {
                Text(
                    text = "Hôm nay chưa có việc nào. Bấm + để thêm nhé.",
                    color = Color(0xFF9CA3AF),
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.todayTasks.forEach { task ->
                    TaskItem(
                        task = task,
                        onToggle = {
                            taskViewModel.updateTaskDone(
                                token = ApiConfig.MOCK_API_TOKEN,
                                id = task.id,
                                done = !task.isCompleted,
                                onSuccess = {
                                    if (!task.isCompleted) {
                                        Toast.makeText(
                                            context,
                                            "Tuyệt, đã xong một việc!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            )
                        },
                        onItemClick = {
                            onNavigateToTaskDetail(task.id)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
