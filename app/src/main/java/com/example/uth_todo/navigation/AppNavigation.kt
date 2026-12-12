package com.example.uth_todo.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.uth_todo.ui.screens.AddEditTaskScreen
import com.example.uth_todo.ui.screens.HomeScreen
import com.example.uth_todo.ui.screens.LoginScreen
import com.example.uth_todo.ui.screens.NotificationScreen
import com.example.uth_todo.ui.screens.OnboardingScreen
import com.example.uth_todo.ui.screens.ProfileScreen
import com.example.uth_todo.ui.screens.SplashScreen
import com.example.uth_todo.ui.screens.TaskDetailScreen
import com.example.uth_todo.ui.screens.TaskListScreen
import com.example.uth_todo.ui.viewmodel.TaskViewModel

object AppRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val HOME = "home"
    const val TASK_LIST = "task_list?category={category}"
    const val TASK_DETAIL = "task_detail/{taskId}"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task/{taskId}"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"

    fun taskList(categoryName: String? = null): String {
        val key = when (categoryName) {
            "Học tập" -> "study"
            "Cuộc sống" -> "life"
            else -> "all"
        }
        return "task_list?category=$key"
    }

    fun taskDetail(taskId: Int): String = "task_detail/$taskId"

    fun editTask(taskId: Int): String = "edit_task/$taskId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // Dùng chung một TaskViewModel cho toàn bộ các màn hình để dữ liệu đồng bộ tức thì
    val taskViewModel: TaskViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {

        // 1. Splash
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(AppRoutes.ONBOARDING) {
                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 2. Onboarding
        composable(AppRoutes.ONBOARDING) {
            OnboardingScreen(
                onNavigateToLogin = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.ONBOARDING) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 3. Login
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onNavigateToHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onGuestClick = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // 4. Home
        composable(AppRoutes.HOME) {
            HomeScreen(
                taskViewModel = taskViewModel,
                onNavigateToTaskList = { category ->
                    navController.navigate(AppRoutes.taskList(category)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToTaskDetail = { taskId ->
                    navController.navigate(AppRoutes.taskDetail(taskId))
                },
                onNavigateToAddTask = {
                    navController.navigate(AppRoutes.ADD_TASK)
                },
                onNavigateToNotifications = {
                    navController.navigate(AppRoutes.NOTIFICATIONS) {
                        launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(AppRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // 5. Task List
        composable(
            route = AppRoutes.TASK_LIST,
            arguments = listOf(
                navArgument("category") {
                    type = NavType.StringType
                    defaultValue = "all"
                }
            )
        ) { backStackEntry ->
            val categoryKey = backStackEntry.arguments?.getString("category") ?: "all"
            val initialCategory = when (categoryKey) {
                "study" -> "Học tập"
                "life" -> "Cuộc sống"
                else -> "Tất cả"
            }

            TaskListScreen(
                taskViewModel = taskViewModel,
                initialCategoryFilter = initialCategory,
                onNavigateToHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToNotifications = {
                    navController.navigate(AppRoutes.NOTIFICATIONS) {
                        launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(AppRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onAddClick = {
                    navController.navigate(AppRoutes.ADD_TASK)
                },
                onTaskClick = { taskId ->
                    navController.navigate(AppRoutes.taskDetail(taskId))
                }
            )
        }

        // 6. Task Detail
        composable(
            route = AppRoutes.TASK_DETAIL,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
            TaskDetailScreen(
                taskId = taskId,
                taskViewModel = taskViewModel,
                onBackClick = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(AppRoutes.editTask(id))
                },
                onDeleted = { navController.popBackStack() }
            )
        }

        // 7. Add Task
        composable(AppRoutes.ADD_TASK) {
            AddEditTaskScreen(
                taskViewModel = taskViewModel,
                taskId = null,
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        // 8. Edit Task
        composable(
            route = AppRoutes.EDIT_TASK,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getInt("taskId")
            AddEditTaskScreen(
                taskViewModel = taskViewModel,
                taskId = taskId,
                onBackClick = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }

        // 9. Notifications
        composable(AppRoutes.NOTIFICATIONS) {
            NotificationScreen(
                taskViewModel = taskViewModel,
                onNavigateToHome = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.HOME) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToTaskList = {
                    navController.navigate(AppRoutes.taskList(null)) {
                        launchSingleTop = true
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(AppRoutes.PROFILE) {
                        launchSingleTop = true
                    }
                },
                onAddClick = {
                    navController.navigate(AppRoutes.ADD_TASK)
                },
                onTaskClick = { taskId ->
                    navController.navigate(AppRoutes.taskDetail(taskId))
                }
            )
        }

        // 10. Profile
        composable(AppRoutes.PROFILE) {
            ProfileScreen(
                taskViewModel = taskViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}
