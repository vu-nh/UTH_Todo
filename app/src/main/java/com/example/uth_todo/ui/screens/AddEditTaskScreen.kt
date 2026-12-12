package com.example.uth_todo.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.data.model.Subtask
import com.example.uth_todo.data.model.Task
import com.example.uth_todo.data.model.TaskPriority
import com.example.uth_todo.data.model.lifeCategory
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.example.uth_todo.utils.DateUtils
import java.util.Calendar
import java.util.Locale

@Composable
fun AddEditTaskScreen(
    taskViewModel: TaskViewModel,
    taskId: Int? = null,
    onBackClick: () -> Unit = {},
    onSaved: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by taskViewModel.uiState.collectAsState()

    val existingTask = remember(taskId, uiState.allTasks) {
        if (taskId != null) uiState.allTasks.find { it.id == taskId } else null
    }

    AddEditTaskContent(
        existingTask = existingTask,
        isSaving = uiState.isSaving,
        onBackClick = onBackClick,
        onSaveClick = { title, note, categoryApi, date, time, priority, remind, subtasks ->
            if (existingTask == null) {
                taskViewModel.createTask(
                    token = ApiConfig.MOCK_API_TOKEN,
                    title = title,
                    note = note,
                    categoryApi = categoryApi,
                    date = date,
                    time = time,
                    priority = priority,
                    remind = remind,
                    subtasks = subtasks,
                    onSuccess = {
                        Toast.makeText(context, "Đã thêm công việc mới!", Toast.LENGTH_SHORT).show()
                        onSaved()
                    },
                    onError = { err ->
                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                    }
                )
            } else {
                taskViewModel.updateTaskDetails(
                    token = ApiConfig.MOCK_API_TOKEN,
                    id = existingTask.id,
                    title = title,
                    note = note,
                    categoryApi = categoryApi,
                    date = date,
                    time = time,
                    priority = priority,
                    remind = remind,
                    subtasks = subtasks,
                    onSuccess = {
                        Toast.makeText(context, "Đã cập nhật công việc!", Toast.LENGTH_SHORT).show()
                        onSaved()
                    },
                    onError = { err ->
                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    )
}

@Composable
private fun AddEditTaskContent(
    existingTask: Task?,
    isSaving: Boolean,
    onBackClick: () -> Unit,
    onSaveClick: (
        title: String,
        note: String,
        categoryApi: String,
        date: String,
        time: String,
        priority: TaskPriority,
        remind: Boolean,
        subtasks: List<Subtask>
    ) -> Unit
) {
    val context = LocalContext.current
    val isEditMode = existingTask != null

    var title by remember(existingTask?.id) {
        mutableStateOf(existingTask?.title.orEmpty())
    }
    var note by remember(existingTask?.id) {
        mutableStateOf(existingTask?.note.orEmpty())
    }
    var category by remember(existingTask?.id) {
        mutableStateOf(
            if (existingTask?.category?.id == lifeCategory.id) "life" else "study"
        )
    }
    var date by remember(existingTask?.id) {
        mutableStateOf(
            DateUtils.normalizeApiDate(existingTask?.date) ?: DateUtils.getTodayIsoDate()
        )
    }
    var time by remember(existingTask?.id) {
        mutableStateOf(existingTask?.time?.takeIf { it.isNotBlank() } ?: "09:00")
    }
    var priority by remember(existingTask?.id) {
        mutableStateOf(existingTask?.priority ?: TaskPriority.MEDIUM)
    }
    var remind by remember(existingTask?.id) {
        mutableStateOf(existingTask?.remind ?: true)
    }
    var subtasks by remember(existingTask?.id) {
        mutableStateOf(existingTask?.subtasks.orEmpty())
    }
    var newSubtaskTitle by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }

    val openDatePicker = {
        val parts = date.split("-")
        val cal = Calendar.getInstance()
        val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull()?.minus(1)) ?: cal.get(Calendar.MONTH)
        val day = parts.getOrNull(2)?.toIntOrNull() ?: cal.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(
            context,
            { _, selectedYear, selectedMonth, selectedDay ->
                date = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            },
            year,
            month,
            day
        ).show()
    }

    val openTimePicker = {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 9
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0

        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                time = String.format(Locale.US, "%02d:%02d", selectedHour, selectedMinute)
            },
            hour,
            minute,
            true
        ).show()
    }

    Scaffold(
        containerColor = Color(0xFFF7F8FC),
        bottomBar = {
            Surface(
                color = Color(0xFFF7F8FC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            val trimmedTitle = title.trim()
                            if (trimmedTitle.isEmpty()) {
                                titleError = "Vui lòng nhập tên công việc"
                                return@Button
                            }
                            onSaveClick(
                                trimmedTitle,
                                note.trim(),
                                category,
                                date,
                                time,
                                priority,
                                remind,
                                subtasks
                            )
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2F5BEA)
                        )
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = if (isEditMode) "Lưu thay đổi" else "Tạo công việc",
                                fontSize = 16.sp,
                                fontFamily = BeVietnamProFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ Hủy",
                    fontSize = 16.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.W500,
                    color = Color(0xFF2F5BEA),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onBackClick() }
                )

                Text(
                    text = if (isEditMode) "Sửa công việc" else "Thêm công việc",
                    fontSize = 18.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(2f)
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(22.dp))

            FormLabel("Tên công việc *")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError != null) titleError = null
                },
                placeholder = {
                    Text(
                        text = "Ví dụ: Ôn chương 3 - Cấu trúc dữ liệu",
                        fontFamily = BeVietnamProFontFamily,
                        fontSize = 14.sp,
                        color = Color(0xFF9CA3AF)
                    )
                },
                isError = titleError != null,
                supportingText = titleError?.let { err ->
                    { Text(err, fontFamily = BeVietnamProFontFamily, fontSize = 12.sp) }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF2F5BEA),
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            FormLabel("Danh mục")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectableChip(
                    label = "Học tập",
                    selected = category == "study",
                    selectedBg = Color(0xFFEEF2FF),
                    selectedBorder = Color(0xFF2F5BEA),
                    selectedText = Color(0xFF2F5BEA),
                    onClick = { category = "study" },
                    modifier = Modifier.weight(1f)
                )
                SelectableChip(
                    label = "Cuộc sống",
                    selected = category == "life",
                    selectedBg = Color(0xFFFFF4E5),
                    selectedBorder = Color(0xFFE69A36),
                    selectedText = Color(0xFFE69A36),
                    onClick = { category = "life" },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            FormLabel("Thời gian thực hiện")
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val today = DateUtils.getTodayIsoDate()
                val tomorrow = DateUtils.getOffsetIsoDate(1)
                QuickDateChip("Hôm nay", selected = date == today) { date = today }
                QuickDateChip("Ngày mai", selected = date == tomorrow) { date = tomorrow }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                        .clickable { openDatePicker() }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Column {
                        Text(
                            text = "📅 Ngày",
                            fontSize = 12.sp,
                            fontFamily = BeVietnamProFontFamily,
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = date,
                            fontSize = 15.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.W600,
                            color = Color(0xFF1F2937)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                        .clickable { openTimePicker() }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Column {
                        Text(
                            text = "⏰ Giờ",
                            fontSize = 12.sp,
                            fontFamily = BeVietnamProFontFamily,
                            color = Color(0xFF6B7280)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = time,
                            fontSize = 15.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.W600,
                            color = Color(0xFF1F2937)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            FormLabel("Mức độ ưu tiên")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SelectableChip(
                    label = "Thấp",
                    selected = priority == TaskPriority.LOW,
                    selectedBg = Color(0xFFECFDF5),
                    selectedBorder = Color(0xFF10B981),
                    selectedText = Color(0xFF047857),
                    onClick = { priority = TaskPriority.LOW },
                    modifier = Modifier.weight(1f)
                )
                SelectableChip(
                    label = "Vừa",
                    selected = priority == TaskPriority.MEDIUM,
                    selectedBg = Color(0xFFEEF2FF),
                    selectedBorder = Color(0xFF2F5BEA),
                    selectedText = Color(0xFF2F5BEA),
                    onClick = { priority = TaskPriority.MEDIUM },
                    modifier = Modifier.weight(1f)
                )
                SelectableChip(
                    label = "Cao (Gấp)",
                    selected = priority == TaskPriority.HIGH,
                    selectedBg = Color(0xFFFEE2E2),
                    selectedBorder = Color(0xFFDC2626),
                    selectedText = Color(0xFFDC2626),
                    onClick = { priority = TaskPriority.HIGH },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🔔 Nhắc nhở trước 15 phút",
                        fontSize = 14.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = "Hiển thị trong mục Thông báo khi sắp đến hạn",
                        fontSize = 12.sp,
                        fontFamily = BeVietnamProFontFamily,
                        color = Color(0xFF6B7280)
                    )
                }
                Switch(
                    checked = remind,
                    onCheckedChange = { remind = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Color(0xFF2F5BEA)
                    )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            FormLabel("Ghi chú")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                placeholder = {
                    Text(
                        text = "Nhập ghi chú chi tiết (không bắt buộc)",
                        fontFamily = BeVietnamProFontFamily,
                        fontSize = 14.sp,
                        color = Color(0xFF9CA3AF)
                    )
                },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color(0xFF2F5BEA),
                    unfocusedBorderColor = Color(0xFFE5E7EB)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            FormLabel("Việc nhỏ (${subtasks.size})")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newSubtaskTitle,
                    onValueChange = { newSubtaskTitle = it },
                    placeholder = {
                        Text(
                            text = "Thêm bước nhỏ...",
                            fontFamily = BeVietnamProFontFamily,
                            fontSize = 14.sp,
                            color = Color(0xFF9CA3AF)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color(0xFF2F5BEA),
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        val trimmed = newSubtaskTitle.trim()
                        if (trimmed.isNotEmpty()) {
                            subtasks = subtasks + Subtask(title = trimmed, done = false)
                            newSubtaskTitle = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2F5BEA)),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(
                        text = "Thêm",
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }
            }

            if (subtasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
                        .padding(vertical = 4.dp)
                ) {
                    subtasks.forEachIndexed { index, sub ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "• ${sub.title}",
                                fontSize = 14.sp,
                                fontFamily = BeVietnamProFontFamily,
                                color = Color(0xFF1F2937),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Xóa",
                                fontSize = 13.sp,
                                fontFamily = BeVietnamProFontFamily,
                                fontWeight = FontWeight.W600,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.clickable {
                                    subtasks = subtasks.filterIndexed { i, _ -> i != index }
                                }
                            )
                        }
                        if (index < subtasks.size - 1) {
                            HorizontalDivider(color = Color(0xFFF3F4F6))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontFamily = BeVietnamProFontFamily,
        fontWeight = FontWeight.W600,
        color = Color(0xFF1F2937)
    )
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    selectedBg: Color,
    selectedBorder: Color,
    selectedText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) selectedBg else Color.White)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) selectedBorder else Color(0xFFE5E7EB),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontFamily = BeVietnamProFontFamily,
            fontWeight = FontWeight.W600,
            color = if (selected) selectedText else Color(0xFF4B5563)
        )
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) Color(0xFF1C1C1E) else Color.White)
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = Color(0xFFE5E7EB),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontFamily = BeVietnamProFontFamily,
            fontWeight = FontWeight.W600,
            color = if (selected) Color.White else Color(0xFF374151)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AddEditTaskPreview() {
    AddEditTaskContent(
        existingTask = null,
        isSaving = false,
        onBackClick = {},
        onSaveClick = { _, _, _, _, _, _, _, _ -> }
    )
}
