package com.example.uth_todo.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.data.model.Subtask
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.studyCategory
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.example.uth_todo.utils.DateUtils

@Composable
fun TaskDetailScreen(
    taskId: Int,
    taskViewModel: TaskViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onEditClick: (Int) -> Unit = {},
    onDeleted: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by taskViewModel.uiState.collectAsState()

    val task = remember(taskId, uiState.allTasks) {
        uiState.allTasks.find { it.id == taskId }
    }

    if (task == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7F8FC)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Không tìm thấy công việc",
                    fontSize = 16.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF1F2937)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Quay lại",
                    fontSize = 15.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF2F5BEA),
                    modifier = Modifier.clickable { onBackClick() }
                )
            }
        }
        return
    }

    TaskDetailContent(
        task = task,
        isSaving = uiState.isSaving,
        onBackClick = onBackClick,
        onEditClick = { onEditClick(task.id) },
        onToggleComplete = {
            taskViewModel.updateTaskDone(
                token = ApiConfig.MOCK_API_TOKEN,
                id = task.id,
                done = !task.isCompleted,
                onSuccess = {
                    val msg = if (!task.isCompleted) "Đã đánh dấu hoàn thành!" else "Đã chuyển về chưa xong"
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                },
                onError = { err ->
                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                }
            )
        },
        onDeleteConfirmed = {
            taskViewModel.deleteTask(
                token = ApiConfig.MOCK_API_TOKEN,
                id = task.id,
                onSuccess = {
                    Toast.makeText(context, "Đã xóa công việc", Toast.LENGTH_SHORT).show()
                    onDeleted()
                },
                onError = { err ->
                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                }
            )
        },
        onSubtasksChanged = { updatedSubtasks ->
            taskViewModel.updateSubtasks(
                token = ApiConfig.MOCK_API_TOKEN,
                id = task.id,
                subtasks = updatedSubtasks,
                onError = { err ->
                    Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                }
            )
        }
    )
}

@Composable
private fun TaskDetailContent(
    task: Task,
    isSaving: Boolean = false,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onToggleComplete: () -> Unit = {},
    onDeleteConfirmed: () -> Unit = {},
    onSubtasksChanged: (List<Subtask>) -> Unit = {}
) {
    var newSubTaskTitle by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editingSubtaskIndex by remember { mutableStateOf<Int?>(null) }
    var editingSubtaskTitle by remember { mutableStateOf("") }

    val subTasks = task.subtasks
    val completedSubTasksCount = subTasks.count { it.done }
    val totalSubTasks = subTasks.size
    val progressFraction = if (totalSubTasks > 0) completedSubTasksCount.toFloat() / totalSubTasks else 0f

    val isStudy = task.category.name == "Học tập"
    val priorityBg = when (task.priority) {
        TaskPriority.HIGH -> Color(0xFFFEE2E2)
        TaskPriority.MEDIUM -> Color(0xFFF3F4F6)
        TaskPriority.LOW -> Color(0xFFECFDF5)
    }
    val priorityTextColor = when (task.priority) {
        TaskPriority.HIGH -> Color(0xFFDC2626)
        TaskPriority.MEDIUM -> Color(0xFF6B7280)
        TaskPriority.LOW -> Color(0xFF047857)
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Xóa công việc?",
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Bạn có chắc muốn xóa \"${task.title}\"? Thao tác này không thể hoàn tác.",
                    fontFamily = BeVietnamProFontFamily
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    }
                ) {
                    Text(
                        text = "Xóa",
                        color = Color(0xFFDC2626),
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "Hủy",
                        fontFamily = BeVietnamProFontFamily
                    )
                }
            }
        )
    }

    if (editingSubtaskIndex != null) {
        AlertDialog(
            onDismissRequest = { editingSubtaskIndex = null },
            title = {
                Text(
                    text = "Sửa việc nhỏ",
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = editingSubtaskTitle,
                    onValueChange = { editingSubtaskTitle = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idx = editingSubtaskIndex
                        val trimmed = editingSubtaskTitle.trim()
                        if (idx != null && trimmed.isNotEmpty()) {
                            val updated = subTasks.mapIndexed { i, item ->
                                if (i == idx) item.copy(title = trimmed) else item
                            }
                            onSubtasksChanged(updated)
                        }
                        editingSubtaskIndex = null
                    }
                ) {
                    Text(
                        text = "Lưu",
                        color = Color(0xFF2F5BEA),
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSubtaskIndex = null }) {
                    Text("Hủy", fontFamily = BeVietnamProFontFamily)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color(0xFFF7F8FC),
        bottomBar = {
            Surface(
                color = Color(0xFFF7F8FC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = onToggleComplete,
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (task.isCompleted) Color(0xFF10B981) else Color(0xFF2F5BEA)
                        )
                    ) {
                        Text(
                            text = if (task.isCompleted) "Đã hoàn thành (Chạm để bỏ chọn)" else "Đánh dấu hoàn thành",
                            fontSize = 15.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Xóa công việc",
                        fontSize = 15.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFFDC2626),
                        modifier = Modifier
                            .clickable(enabled = !isSaving) { showDeleteDialog = true }
                            .padding(4.dp)
                    )
                }
            }
        }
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onBackClick() }
                ) {
                    Text(
                        text = "‹",
                        fontSize = 26.sp,
                        color = Color(0xFF2F5BEA),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Quay lại",
                        fontSize = 16.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W500,
                        color = Color(0xFF2F5BEA)
                    )
                }

                Text(
                    text = "Sửa",
                    fontSize = 16.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF2F5BEA),
                    modifier = Modifier.clickable { onEditClick() }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isStudy) Color(0xFFEEF2FF) else Color(0xFFFFF4E5))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = task.category.name,
                        fontSize = 12.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = if (isStudy) Color(0xFF526CE5) else Color(0xFFE69A36)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(priorityBg)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = task.priority.displayLabel(),
                        fontSize = 12.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = priorityTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = task.title,
                fontSize = 24.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937),
                lineHeight = 32.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📅", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Hạn chót",
                                fontSize = 14.sp,
                                fontFamily = BeVietnamProFontFamily,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Text(
                            text = DateUtils.formatDisplayDateTime(task.date, task.time),
                            fontSize = 14.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.W600,
                            color = Color(0xFF1F2937)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🔔", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Nhắc nhở",
                                fontSize = 14.sp,
                                fontFamily = BeVietnamProFontFamily,
                                color = Color(0xFF6B7280)
                            )
                        }
                        Text(
                            text = if (task.remind) "Trước 15 phút" else "Không nhắc nhở",
                            fontSize = 14.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.W600,
                            color = if (task.remind) Color(0xFF1F2937) else Color(0xFF9CA3AF)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ghi chú",
                fontSize = 15.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.W600,
                color = Color(0xFF1F2937)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .padding(16.dp)
            ) {
                Text(
                    text = task.note.ifBlank { "Chưa có ghi chú cho công việc này." },
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    color = if (task.note.isBlank()) Color(0xFF9CA3AF) else Color(0xFF4B5563),
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Việc nhỏ",
                    fontSize = 15.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF1F2937)
                )

                Text(
                    text = "$completedSubTasksCount/$totalSubTasks",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W600,
                    color = Color(0xFF6B7280)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF2F5BEA),
                trackColor = Color(0xFFE5E7EB)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    subTasks.forEachIndexed { index, subTask ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val updated = subTasks.mapIndexed { i, s ->
                                        if (i == index) s.copy(done = !s.done) else s
                                    }
                                    onSubtasksChanged(updated)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (subTask.done) Color(0xFF2F5BEA) else Color.Transparent)
                                    .border(
                                        width = if (subTask.done) 0.dp else 1.5.dp,
                                        color = if (subTask.done) Color.Transparent else Color(0xFFD1D5DB),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (subTask.done) {
                                    Text(text = "✓", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = subTask.title,
                                fontSize = 14.sp,
                                fontFamily = BeVietnamProFontFamily,
                                color = if (subTask.done) Color(0xFF9CA3AF) else Color(0xFF1F2937),
                                textDecoration = if (subTask.done) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.weight(1f)
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = "✏️",
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable {
                                        editingSubtaskIndex = index
                                        editingSubtaskTitle = subTask.title
                                    }
                                )
                                Text(
                                    text = "🗑️",
                                    fontSize = 14.sp,
                                    modifier = Modifier.clickable {
                                        val updated = subTasks.filterIndexed { i, _ -> i != index }
                                        onSubtasksChanged(updated)
                                    }
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFFF3F4F6), thickness = 1.dp)
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "+",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2F5BEA),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (newSubTaskTitle.isEmpty()) {
                                Text(
                                    text = "Thêm việc nhỏ...",
                                    fontSize = 14.sp,
                                    fontFamily = BeVietnamProFontFamily,
                                    color = Color(0xFF9CA3AF)
                                )
                            }
                            BasicTextField(
                                value = newSubTaskTitle,
                                onValueChange = { newSubTaskTitle = it },
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    fontFamily = BeVietnamProFontFamily,
                                    color = Color(0xFF1F2937)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Thêm",
                            fontSize = 14.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (newSubTaskTitle.isNotBlank()) Color(0xFF2F5BEA) else Color(0xFF9CA3AF),
                            modifier = Modifier.clickable(enabled = newSubTaskTitle.isNotBlank()) {
                                val trimmed = newSubTaskTitle.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSubtasksChanged(subTasks + Subtask(title = trimmed, done = false))
                                    newSubTaskTitle = ""
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TaskDetailScreenPreview() {
    TaskDetailContent(
        task = Task(
            id = 1,
            title = "Ôn chương 3 – Cấu trúc dữ liệu",
            category = studyCategory,
            time = "14:00",
            isCompleted = false,
            priority = TaskPriority.MEDIUM,
            note = "Tập trung phần cây nhị phân và bảng băm.",
            date = DateUtils.getTodayIsoDate(),
            remind = true,
            subtasks = listOf(
                Subtask("Đọc lại slide bài giảng", true),
                Subtask("Làm 10 bài tập cuối chương", false)
            )
        )
    )
}
