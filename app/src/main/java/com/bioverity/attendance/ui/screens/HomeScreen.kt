
package com.bioverity.attendance.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.bioverity.attendance.ui.components.AttendanceStatusCard
import com.bioverity.attendance.ui.components.BottomNavigationBar
import com.bioverity.attendance.ui.components.RecentAttendanceItem
import com.bioverity.attendance.ui.theme.Background
import com.bioverity.attendance.ui.theme.CardWhite
import com.bioverity.attendance.ui.theme.Navy
import com.bioverity.attendance.ui.theme.NavyDark
import com.bioverity.attendance.ui.theme.Purple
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

private val HeaderGradient = listOf(
    NavyDark,
    Navy,
    Color(0xFF44358C)
)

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
                .background(Background)
        ) {

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {

                // -------------------------------------------------
                // PROFESSIONAL NAVY AND PURPLE HEADER
                // -------------------------------------------------

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(HeaderGradient)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 20.dp,
                                vertical = 22.dp
                            )
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = "BIOVERITY",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )

                            IconButton(
                                onClick = onNotificationsClick
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsNone,
                                    contentDescription = "Notifications",
                                    tint = Color.White,
                                    modifier = Modifier.size(25.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            EmployeeAvatar(
                                name = employee.name,
                                imageUrl = employee.imageUrl,
                                size = 58
                            )

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = getGreeting(currentDateTime),
                                    color = Color.White.copy(alpha = 0.78f),
                                    fontSize = 13.sp
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = employee.name.ifBlank {
                                        "Employee"
                                    },
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = "Welcome to your dashboard",
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Current date and time inside the header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Date",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = currentDateTime.format(
                                        DashboardDateFormatter
                                    ),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = "Sri Lanka • Today",
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 11.sp
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Current time",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = currentDateTime.format(
                                        DashboardTimeFormatter
                                    ),
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // -------------------------------------------------
                // DASHBOARD CONTENT
                // -------------------------------------------------

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                ) {

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Staff Attendance",
                        color = TextPrimary,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Manage your attendance and view today's status.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    // TODAY'S ATTENDANCE

                    AttendanceStatusCard(
                        attendance = attendance,
                        onMarkAttendance = {
                            onNavigate(1)
                        }
                    )

                    Spacer(modifier = Modifier.height(22.dp))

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

                    Spacer(modifier = Modifier.height(22.dp))

                    // MONTHLY ATTENDANCE

                    SectionHeader(
                        title = "Monthly Attendance",
                        subtitle = "Your attendance summary for this month"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MonthlyAttendanceCard(
                        overview = attendanceOverview
                    )

                    Spacer(modifier = Modifier.height(22.dp))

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

                    Spacer(modifier = Modifier.height(22.dp))

                    // AI ASSISTANT

                    SectionHeader(
                        title = "AI Assistance",
                        subtitle = "Get help from your BioVerity assistant"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    AiAssistantCard(
                        onClick = onGeminiClick
                    )

                    Spacer(modifier = Modifier.height(22.dp))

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
                                fontSize = 17.sp,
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
                                color = Purple,
                                fontWeight = FontWeight.SemiBold
                            )

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Purple,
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
            .background(Color.White.copy(alpha = 0.18f)),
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
                color = Color.White,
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
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            color = TextSecondary,
            fontSize = 12.sp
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
        shape = RoundedCornerShape(18.dp),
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
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        text = "Attendance Rate",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${overview.attendanceRate}%",
                        color = Navy,
                        fontSize = 29.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = Color(0xFFF0EEFF),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Monthly attendance",
                        tint = Purple,
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Present",
                    value = overview.present,
                    icon = Icons.Default.Verified,
                    iconColor = Success,
                    iconBackground = SuccessLight
                )

                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Late",
                    value = overview.late,
                    icon = Icons.Default.AccessTime,
                    iconColor = Color(0xFFB7791F),
                    iconBackground = Color(0xFFFFF5E5)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Short Hours",
                    value = overview.shortHours,
                    icon = Icons.Default.AccessTime,
                    iconColor = Purple,
                    iconBackground = Color(0xFFF0EEFF)
                )

                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Leave",
                    value = overview.leave,
                    icon = Icons.Default.EventAvailable,
                    iconColor = Teal,
                    iconBackground = TealLight
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Absent",
                    value = overview.absent,
                    icon = Icons.Default.CalendarMonth,
                    iconColor = Color(0xFFD64545),
                    iconBackground = Color(0xFFFFEEEE)
                )

                MonthlyAttendanceItem(
                    modifier = Modifier.weight(1f),
                    title = "Not Check-out",
                    value = overview.checkOutRequired,
                    icon = Icons.Default.Schedule,
                    iconColor = Color(0xFFC28A00),
                    iconBackground = Color(0xFFFFF8E1)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            MonthlyAttendanceItem(
                modifier = Modifier.fillMaxWidth(),
                title = "Not Marked",
                value = overview.notMarked,
                icon = Icons.Default.AccessTime,
                iconColor = TextSecondary,
                iconBackground = Color(0xFFF1F3F5)
            )
        }
    }
}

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
            iconColor = Purple
            iconBackground = Color(0xFFF0EEFF)
            title = "Location not verified"
            subtitle = "Verify your location before attendance"
            showVerifyButton = true
        }

        LocationUiState.Checking -> {
            iconColor = Purple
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
                .padding(15.dp),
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
                        color = Purple,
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
                    .size(46.dp)
                    .background(
                        color = Color(0xFFF0EEFF),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EventAvailable,
                    contentDescription = "Leave",
                    tint = Purple,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Apply for Leave",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Submit a new request or check your leave status.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                "Open Leave",
                tint = Purple,
                modifier = Modifier.size(21.dp)
            )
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
                    .size(48.dp)
                    .background(
                        color = Color(0xFFF0EEFF),
                        shape = RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "AI Assistant",
                    tint = Purple,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "BioVerity AI Assistant",
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Ask questions and get intelligent assistance.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open AI Assistant",
                tint = Purple,
                modifier = Modifier.size(21.dp)
            )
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
        shape = RoundedCornerShape(16.dp),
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
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        color = Color(0xFFF0EEFF),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = Purple,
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
