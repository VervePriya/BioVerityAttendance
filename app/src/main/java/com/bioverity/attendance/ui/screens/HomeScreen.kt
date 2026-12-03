package com.bioverity.attendance.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Dashboard

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.bioverity.attendance.R
import com.bioverity.attendance.ui.components.BottomNavigationBar
import com.bioverity.attendance.ui.components.RecentAttendanceItem
import com.bioverity.attendance.ui.theme.Background
import com.bioverity.attendance.ui.theme.CardWhite
import com.bioverity.attendance.ui.theme.Navy
import com.bioverity.attendance.ui.theme.NavyDark
import com.bioverity.attendance.ui.theme.Success
import com.bioverity.attendance.ui.theme.SuccessLight
import com.bioverity.attendance.ui.theme.TextPrimary
import com.bioverity.attendance.ui.theme.TextSecondary
import com.bioverity.attendance.ui.theme.Teal
import com.bioverity.attendance.ui.theme.TealLight

import com.bioverity.attendance.viewmodel.AttendanceOverview
import com.bioverity.attendance.viewmodel.AttendanceViewModel
import com.bioverity.attendance.viewmodel.LocationUiState
import com.bioverity.attendance.viewmodel.LocationViewModel
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val SriLankaZone = ZoneId.of("Asia/Colombo")

private val DashboardDateFormatter =
    DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")

private val DashboardTimeFormatter =
    DateTimeFormatter.ofPattern("hh:mm:ss a")

// Corporate colour palette used throughout the Home screen
private val PrimaryBlue = Color(0xFF2563EB)
private val NavyBlue = Color(0xFF102C63)
private val NavyDeep = Color(0xFF071A4A)
private val SurfaceSoft = Color(0xFFF4F7FD)
private val BorderSoft = Color(0xFFE5EBF5)

@Composable
fun HomeScreen(
    viewModel: AttendanceViewModel,
    onNavigate: (Int) -> Unit,
    onNotificationsClick: () -> Unit,
    onGeminiClick: () -> Unit,
    locationViewModel: LocationViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val employee by viewModel.employee.collectAsState()
    val attendance by viewModel.todayAttendance.collectAsState()
    val recentAttendance by viewModel.recentAttendance.collectAsState()
    val attendanceOverview by viewModel.attendanceOverview.collectAsState()
    val locationState by locationViewModel.locationState.collectAsState()

    var currentDateTime by remember {
        mutableStateOf(LocalDateTime.now(SriLankaZone))
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentDateTime = LocalDateTime.now(SriLankaZone)
            delay(1_000L)
        }
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                locationViewModel.checkLocation()
            }
        }

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigationBar(
                selectedIndex = 0,
                onItemSelected = onNavigate
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(SurfaceSoft)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {

                // -------------------------------------------------
                // PREMIUM CORPORATE HEADER
                // -------------------------------------------------
                val headerShape = RoundedCornerShape(
                    bottomStart = 30.dp,
                    bottomEnd = 30.dp
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(headerShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
//                                    Color(0xFF2463C9),
//                                    Color(0xFF16469B),
                                    Color(0xFF09245E),
                                    NavyDark
                                )
                            )
                        )
                ) {
                    // Subtle decorative highlights add depth without
                    // competing with the employee information.
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(285.dp)
                    ) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.045f),
                            radius = size.width * 0.42f,
                            center = androidx.compose.ui.geometry.Offset(
                                size.width * 0.98f,
                                size.height * 0.08f
                            )
                        )
                        drawCircle(
                            color = Color(0xFF62A5FF).copy(alpha = 0.07f),
                            radius = size.width * 0.30f,
                            center = androidx.compose.ui.geometry.Offset(
                                size.width * 0.02f,
                                size.height * 0.76f
                            )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        // Brand row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Color.White.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "BioVerity",
                                        tint = Color.White,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(11.dp))
                                Column {
                                    Text(
                                        text = "BioVerity",
                                        color = Color.White,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = (-0.45).sp
                                    )
                                    Text(
                                        text = "ATTENDANCE MANAGEMENT",
                                        color = Color.White.copy(alpha = 0.72f),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.25.sp
                                    )
                                }
                            }

                            IconButton(
                                onClick = onNotificationsClick,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.13f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsNone,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(23.dp))

                        // Employee greeting and profile
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "EMPLOYEE PORTAL",
                                    color = Color(0xFFBBD2FF),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Spacer(modifier = Modifier.height(7.dp))
                                Text(
                                    text = getGreeting(currentDateTime).uppercase(),
                                    color = Color(0xFFBBD2FF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.15.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = employee.name.ifBlank { "Employee" },
                                    color = Color.White,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.45).sp,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = "Welcome back to your workspace",
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.20f))
                                    .padding(3.dp)
                            ) {
                                EmployeeAvatar(
                                    name = employee.name,
                                    imageUrl = employee.imageUrl,
                                    size = 76
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(21.dp))

                        // Date and live local time panel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color.White.copy(alpha = 0.115f))
                                .padding(horizontal = 13.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(35.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(alpha = 0.13f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = "Date",
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = currentDateTime.format(DashboardDateFormatter),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Sri Lanka Standard Time",
                                    color = Color.White.copy(alpha = 0.70f),
                                    fontSize = 9.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(29.dp)
                                    .background(Color.White.copy(alpha = 0.22f))
                            )
                            Spacer(modifier = Modifier.width(11.dp))
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "LOCAL TIME",
                                    color = Color.White.copy(alpha = 0.68f),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = currentDateTime.format(DashboardTimeFormatter),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // DASHBOARD CONTENT
                // -------------------------------------------------

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {

                    Spacer(modifier = Modifier.height(18.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(21.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CardWhite
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 2.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(17.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color(0xFFEAF1FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Dashboard,
                                        contentDescription = "Workspace",
                                        tint = PrimaryBlue,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Your Workspace",
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.3).sp
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Everything you need, in one place",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xFFE8F7EF))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        color = Color(0xFF16834A),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFEAF1FF),
                                                Color(0xFFF2F6FF)
                                            )
                                        )
                                    )
                                    .padding(horizontal = 13.dp, vertical = 12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Stay organised. Stay productive.",
                                        color = NavyDeep,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Monitor attendance, verify your work location, " +
                                                "and keep track of your monthly progress.",
                                        color = Color(0xFF61718C),
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(17.dp))

                    // TODAY'S ATTENDANCE

                    HomeAttendanceCard(
                        attendance = attendance,
                        onOpenAttendance = { onNavigate(1) }
                    )

                    Spacer(modifier = Modifier.height(17.dp))

                    // WORK LOCATION

                    SectionHeader(
                        title = "Work Location",
                        subtitle = "Attendance location verification"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LocationCard(
                        locationState = locationState,
                        onVerify = {
                            if (
                                locationState is
                                        LocationUiState.PermissionRequired
                            ) {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            } else {
                                locationViewModel.checkLocation()
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(17.dp))

                    // MONTHLY ATTENDANCE

                    SectionHeader(
                        title = "Monthly Attendance",
                        subtitle = "Your attendance summary for this month"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MonthlyAttendanceCard(
                        overview = attendanceOverview
                    )

                    Spacer(modifier = Modifier.height(17.dp))

                    // LEAVE MANAGEMENT

                    SectionHeader(
                        title = "Leave Management",
                        subtitle = "Apply for leave and manage your requests"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    LeaveNavigationCard(
                        onClick = {
                            onNavigate(3)
                        }
                    )

                    Spacer(modifier = Modifier.height(17.dp))

                    // AI ASSISTANT

                    SectionHeader(
                        title = "AI Assistance",
                        subtitle = "Get help from your BioVerity assistant"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    AiAssistantCard(
                        onClick = onGeminiClick
                    )

                    Spacer(modifier = Modifier.height(17.dp))

                    // RECENT ACTIVITY

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column {
                            Text(
                                text = "Recent Activity",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = "Latest attendance activity",
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }

                        TextButton(
                            onClick = {
                                onNavigate(1)
                            }
                        ) {
                            Text(
                                text = "View All",
                                color = PrimaryBlue,
                                fontWeight = FontWeight.SemiBold
                            )

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier
                                    .padding(start = 3.dp)
                                    .size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (recentAttendance.isEmpty()) {
                        EmptyRecentAttendance()
                    } else {
                        recentAttendance.take(2).forEach { record ->
                            RecentAttendanceItem(record = record)
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

// =============================================================
// HOME ATTENDANCE CARD — MATCHES THE ATTENDANCE SCREEN
// =============================================================

@Composable
private fun HomeAttendanceCard(
    attendance: com.bioverity.attendance.data.model.AttendanceRecord,
    onOpenAttendance: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavyBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY'S ATTENDANCE",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = attendance.status,
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Attendance status",
                        tint = Color.White,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HomeAttendanceTime(
                    title = "CHECK IN",
                    value = attendance.checkIn ?: "--:--",
                    modifier = Modifier.weight(1f)
                )
                HomeAttendanceTime(
                    title = "CHECK OUT",
                    value = attendance.checkOut ?: "--:--",
                    modifier = Modifier.weight(1f)
                )
                HomeAttendanceTime(
                    title = "WORKING HOURS",
                    value = attendance.workingHours,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Short By",
                    color = Color.White.copy(alpha = 0.76f),
                    fontSize = 11.sp
                )
                Text(
                    text = attendance.shortBy,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(17.dp))

            Button(
                onClick = onOpenAttendance,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = NavyBlue
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 2.dp
                )
            ) {
                Text(
                    text = "Open Attendance",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HomeAttendanceTime(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.13f))
            .padding(horizontal = 9.dp, vertical = 11.dp)
    ) {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.76f),
            fontSize = 8.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.35.sp,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

// =============================================================
// EMPLOYEE AVATAR
// =============================================================

@Composable
private fun EmployeeAvatar(
    name: String,
    imageUrl: String?,
    size: Int = 52
) {
    var imageLoadFailed by remember(imageUrl) {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(Color(0xFFEAF1FB)),
        contentAlignment = Alignment.Center
    ) {

        if (!imageUrl.isNullOrBlank() && !imageLoadFailed) {

            AsyncImage(
                model = imageUrl,
                contentDescription = "$name profile photo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape),
                contentScale = ContentScale.Crop,
                onError = {
                    imageLoadFailed = true
                }
            )

        } else {

            Text(
                text = name
                    .ifBlank { "Employee" }
                    .trim()
                    .take(1)
                    .uppercase(),
                color = PrimaryBlue,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// =============================================================
// SECTION HEADER
// =============================================================

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.2).sp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

// =============================================================
// MONTHLY ATTENDANCE CARD
// =============================================================

@Composable
private fun MonthlyAttendanceCard(
    overview: AttendanceOverview
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(17.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Overview",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = currentMonthLabel(),
                    color = PrimaryBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(118.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 13.dp.toPx()
                        drawArc(
                            color = Color(0xFFEAF0F8),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                        val progress = overview.attendanceRate.coerceIn(0, 100) * 3.6f
                        if (progress > 0f) {
                            drawArc(
                                color = Success,
                                startAngle = -90f,
                                sweepAngle = progress,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${overview.attendanceRate}%",
                            color = TextPrimary,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Attendance",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.width(18.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    AttendanceLegendRow("Present", overview.present, Success)
                    AttendanceLegendRow("Absent", overview.absent, Color(0xFFFF982F))
                    AttendanceLegendRow("Leave", overview.leave, PrimaryBlue)
                }
            }
            Spacer(modifier = Modifier.height(15.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactMetric("Late", overview.late, Modifier.weight(1f))
                CompactMetric("Short Hours", overview.shortHours, Modifier.weight(1f))
                CompactMetric("Not Checked Out", overview.checkOutRequired, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            CompactMetric("Not Marked", overview.notMarked, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AttendanceLegendRow(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, color = TextSecondary, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value.toString(), color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CompactMetric(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Background)
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 9.sp, maxLines = 1)
        Spacer(Modifier.height(3.dp))
        Text(value.toString(), color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}

private fun currentMonthLabel(): String =
    LocalDateTime.now(SriLankaZone).format(DateTimeFormatter.ofPattern("MMM yyyy"))

// =============================================================
// MONTHLY ATTENDANCE ITEM
// =============================================================

@Composable
private fun MonthlyAttendanceItem(
    modifier: Modifier,
    title: String,
    value: Int,
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Background
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(35.dp)
                    .background(
                        color = iconBackground,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(9.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = value.toString(),
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// =============================================================
// LOCATION CARD
// =============================================================

@Composable
private fun LocationCard(
    locationState: LocationUiState,
    onVerify: () -> Unit
) {
    val iconColor: Color
    val iconBackground: Color
    val title: String
    val subtitle: String
    var showVerifyButton = false
    var verified = false

    when (locationState) {

        LocationUiState.NotChecked -> {
            iconColor = PrimaryBlue
            iconBackground = Color(0xFFEAF1FB)
            title = "Location not verified"
            subtitle = "Verify your location before attendance"
            showVerifyButton = true
        }

        LocationUiState.Checking -> {
            iconColor = PrimaryBlue
            iconBackground = TealLight
            title = "Checking location"
            subtitle = "Getting your current location..."
        }

        LocationUiState.PermissionRequired -> {
            iconColor = Color(0xFFD64545)
            iconBackground = Color(0xFFFFEEEE)
            title = "Location permission required"
            subtitle = "Allow location access to continue"
            showVerifyButton = true
        }

        LocationUiState.LocationUnavailable -> {
            iconColor = Color(0xFFD64545)
            iconBackground = Color(0xFFFFEEEE)
            title = "Location unavailable"
            subtitle = "Turn on your phone location"
            showVerifyButton = true
        }

        is LocationUiState.Verified -> {
            iconColor = Success
            iconBackground = SuccessLight
            title = "Location verified"
            subtitle = "Office confirmed • ${locationState.distanceMeters.toInt()} m away"
            verified = true
        }

        is LocationUiState.OutsideOffice -> {
            iconColor = Color(0xFFD64545)
            iconBackground = Color(0xFFFFEEEE)
            title = "Outside office"
            subtitle = "${locationState.distanceMeters.toInt()} m from office"
            showVerifyButton = true
        }

        is LocationUiState.Error -> {
            iconColor = Color(0xFFD64545)
            iconBackground = Color(0xFFFFEEEE)
            title = "Location check failed"
            subtitle = locationState.message
            showVerifyButton = true
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = iconBackground,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (verified) {
                        Icons.Default.Verified
                    } else {
                        Icons.Default.LocationOn
                    },
                    contentDescription = "Location",
                    tint = iconColor,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = subtitle,
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            if (showVerifyButton) {
                TextButton(
                    onClick = onVerify
                ) {
                    Text(
                        text = "Verify",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// =============================================================
// LEAVE NAVIGATION CARD
// =============================================================

@Composable
private fun LeaveNavigationCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFE9F0FF), Color(0xFFDCE7FF))
                    )
                )
                .padding(horizontal = 17.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color.White.copy(alpha = 0.88f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EventAvailable,
                    contentDescription = "Leave management",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(modifier = Modifier.width(13.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Leave Management",
                    color = NavyDeep,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Apply for leave and track your requests",
                    color = Color(0xFF536687),
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open leave management",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

// =============================================================
// BIOVERITY AI ASSISTANT CARD
// =============================================================

@Composable
private fun AiAssistantCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavyBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0B3B9D), Color(0xFF061D5C))
                    )
                )
                .padding(start = 9.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ai_assistant_robot),
                contentDescription = "BioVerity AI assistant robot",
                modifier = Modifier
                    .size(116.dp)
                    .padding(1.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(7.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "BioVerity AI Assistant",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Your smart companion for attendance, leave and work insights.",
                    color = Color.White.copy(alpha = 0.84f),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(11.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chat Now",
                        color = NavyBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = NavyBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

// =============================================================
// EMPTY RECENT ATTENDANCE
// =============================================================

@Composable
private fun EmptyRecentAttendance() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = Color(0xFFEAF1FB),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "No recent activity",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Your attendance activity will appear here.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// =============================================================
// GREETING
// =============================================================

private fun getGreeting(
    currentDateTime: LocalDateTime
): String {
    return when (currentDateTime.hour) {
        in 5..11 -> "Good Morning"
        in 12..15 -> "Good Afternoon"
        else -> "Good Evening"
    }
}
