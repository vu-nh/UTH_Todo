package com.example.uth_todo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.uth_todo.config.ApiConfig
import com.example.uth_todo.ui.theme.BeVietnamProFontFamily
import com.example.uth_todo.ui.viewmodel.TaskViewModel
import com.example.uth_todo.utils.DateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

private val ProfileBackground = Color(0xFFF5F5F7)
private val ProfileBlue = Color(0xFF2F5BEA)
private val ProfileText = Color(0xFF1C1C1E)
private val ProfileSecondary = Color(0xFF6B6B70)
private val ProfileBorder = Color(0xFFD8D8DE)
private val ProfileRed = Color(0xFFC4321F)
private val ProfileLightBlue = Color(0xFFE6EDFF)
private val ProfileBarBlue = Color(0xFF2F5BEA)
private val ProfileBarLightBlue = Color(0x662F5BEA)

@Composable
fun ProfileScreen(
    taskViewModel: TaskViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onLinkGoogleClick: (() -> Unit)? = null,
    onLogoutClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isPreview = LocalInspectionMode.current

    val uiState by taskViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (!isPreview) {
            taskViewModel.loadTasksIfNeeded(ApiConfig.MOCK_API_TOKEN)
        }
    }

    val initialFirebaseUser = remember(isPreview) {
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

    var userName by remember(initialFirebaseUser) {
        mutableStateOf(initialFirebaseUser?.displayName?.takeIf { it.isNotBlank() } ?: "Khách")
    }
    var userEmail by remember(initialFirebaseUser) {
        mutableStateOf(initialFirebaseUser?.email?.takeIf { it.isNotBlank() })
    }

    val currentEmail = userEmail
    val isSignedIn = currentEmail != null
    val userInitial = when {
        userName.isNotBlank() -> userName.first().uppercase()
        !currentEmail.isNullOrBlank() -> currentEmail.first().uppercase()
        else -> "K"
    }

    val todayIndex = remember { DateUtils.getTodayDayOfWeekIndex() }

    ProfileContent(
        userInitial = userInitial,
        userName = userName,
        userEmail = currentEmail,
        isSignedIn = isSignedIn,
        completedCount = uiState.totalCompletedCount,
        pendingCount = uiState.totalPendingCount,
        completionPercent = uiState.completionPercent,
        dailyCompletedCounts = uiState.weeklyCompletedCounts,
        todayIndex = todayIndex,
        onBackClick = onBackClick,
        onLinkGoogleClick = {
            if (onLinkGoogleClick != null) {
                onLinkGoogleClick()
            } else if (!isPreview) {
                handleFirebaseGoogleSignIn(
                    context = context,
                    coroutineScope = coroutineScope,
                    onLoginSuccess = { email, name ->
                        userEmail = email.takeIf { it.isNotBlank() }
                        userName = name.takeIf { it.isNotBlank() } ?: "Người dùng"
                    }
                )
            }
        },
        onLogoutClick = {
            if (!isPreview) {
                try {
                    Firebase.auth.signOut()
                } catch (_: Exception) {
                }
            }
            onLogoutClick()
        }
    )
}

@Composable
private fun ProfileContent(
    userInitial: String,
    userName: String,
    userEmail: String?,
    isSignedIn: Boolean,
    completedCount: Int,
    pendingCount: Int,
    completionPercent: Int,
    dailyCompletedCounts: List<Int>,
    todayIndex: Int,
    onBackClick: () -> Unit,
    onLinkGoogleClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = ProfileBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "‹ Quay lại",
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onBackClick() },
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Normal,
                    color = ProfileBlue
                )

                Text(
                    text = "Hồ sơ",
                    modifier = Modifier.weight(1f),
                    fontSize = 17.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ProfileText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(CircleShape)
                        .background(ProfileLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitial,
                        fontSize = 30.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = ProfileBlue
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = userName,
                    fontSize = 20.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = ProfileText
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = userEmail ?: "Chưa liên kết tài khoản",
                    fontSize = 13.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.Normal,
                    color = ProfileSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (!isSignedIn) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color.White)
                            .border(
                                width = 1.dp,
                                color = ProfileBorder,
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable { onLinkGoogleClick() }
                            .padding(horizontal = 13.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .border(1.dp, ProfileBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "G",
                                fontSize = 11.sp,
                                fontFamily = BeVietnamProFontFamily,
                                color = ProfileSecondary
                            )
                        }

                        Spacer(modifier = Modifier.width(7.dp))

                        Text(
                            text = "Liên kết Google",
                            fontSize = 13.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = ProfileText
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(ProfileLightBlue)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "✓ Đã liên kết Google",
                            fontSize = 12.sp,
                            fontFamily = BeVietnamProFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = ProfileBlue
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProfileStatCard(
                    value = completedCount.toString(),
                    label = "Việc đã xong",
                    modifier = Modifier.weight(1f)
                )

                ProfileStatCard(
                    value = pendingCount.toString(),
                    label = "Đang chờ",
                    modifier = Modifier.weight(1f)
                )

                ProfileStatCard(
                    value = "$completionPercent%",
                    label = "Hoàn thành",
                    modifier = Modifier.weight(1f)
                )
            }

            WeeklyProgressCard(
                dailyCompletedCounts = dailyCompletedCounts,
                todayIndex = todayIndex,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .clickable { onLogoutClick() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⇥",
                    fontSize = 20.sp,
                    color = ProfileRed
                )

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = "Đăng xuất",
                    fontSize = 14.sp,
                    fontFamily = BeVietnamProFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = ProfileRed
                )
            }
        }
    }
}

@Composable
private fun ProfileStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value,
            fontSize = 20.sp,
            lineHeight = 23.sp,
            fontFamily = BeVietnamProFontFamily,
            fontWeight = FontWeight.Bold,
            color = ProfileText
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            fontSize = 10.sp,
            fontFamily = BeVietnamProFontFamily,
            color = ProfileSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun WeeklyProgressCard(
    dailyCompletedCounts: List<Int>,
    todayIndex: Int,
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")
    val maxCount = (dailyCompletedCounts.maxOrNull() ?: 0).coerceAtLeast(1)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White)
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tuần này",
                fontSize = 13.sp,
                fontFamily = BeVietnamProFontFamily,
                fontWeight = FontWeight.Bold,
                color = ProfileText
            )

            Text(
                text = "Việc xong mỗi ngày",
                fontSize = 11.sp,
                fontFamily = BeVietnamProFontFamily,
                color = ProfileSecondary
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            dayLabels.forEachIndexed { index, dayLabel ->
                val count = dailyCompletedCounts.getOrElse(index) { 0 }
                val barHeight = if (count > 0) {
                    (12f + (count.toFloat() / maxCount) * 44f).dp
                } else {
                    5.dp
                }
                val isToday = index == todayIndex

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (count > 0) {
                        Text(
                            text = count.toString(),
                            fontSize = 10.sp,
                            fontFamily = BeVietnamProFontFamily,
                            color = if (isToday) ProfileBlue else ProfileSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(barHeight)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                when {
                                    count == 0 -> Color(0xFFE9E9EE)
                                    isToday -> ProfileBarBlue
                                    else -> ProfileBarLightBlue
                                }
                            )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = dayLabel,
                        fontSize = 10.sp,
                        fontFamily = BeVietnamProFontFamily,
                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                        color = if (isToday) ProfileText else ProfileSecondary
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "UTH Todo - Profile"
)
@Composable
private fun ProfileScreenPreview() {
    ProfileContent(
        userInitial = "K",
        userName = "Khách",
        userEmail = null,
        isSignedIn = false,
        completedCount = 2,
        pendingCount = 4,
        completionPercent = 33,
        dailyCompletedCounts = listOf(3, 2, 0, 1, 0, 0, 0),
        todayIndex = 1,
        onBackClick = {},
        onLinkGoogleClick = {},
        onLogoutClick = {}
    )
}
