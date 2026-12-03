
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bioverity.attendance.data.model.AttendanceRecord
import com.bioverity.attendance.ui.components.BottomNavigationBar
import com.bioverity.attendance.ui.theme.Background
import com.bioverity.attendance.ui.theme.CardWhite
import com.bioverity.attendance.ui.theme.NavyDark
import com.bioverity.attendance.ui.theme.Success
import com.bioverity.attendance.ui.theme.SuccessLight
import com.bioverity.attendance.ui.theme.Teal
import com.bioverity.attendance.ui.theme.TealLight
import com.bioverity.attendance.ui.theme.TextPrimary
import com.bioverity.attendance.ui.theme.TextSecondary
import com.bioverity.attendance.viewmodel.AttendanceOverview
import com.bioverity.attendance.viewmodel.AttendanceViewModel

private val AttendanceHeaderGradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF1746A2),
        Color(0xFF103783),
        Color(0xFF09245E)
    )
)

private val AttendanceCardGradient = Brush.linearGradient(
    colors = listOf(
        Color(0xFF173F91),
        Color(0xFF0B2869)
    )
)

private val AccentBlue = Color(0xFF2563EB)
private val LightBlue = Color(0xFFEAF1FF)
private val BorderColor = Color(0xFFE7ECF3)
private val MutedBackground = Color(0xFFF5F7FB)

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel,
    onNavigate: (Int) -> Unit,
    onFaceRecognition: () -> Unit,
    onCalendarClick: () -> Unit
) {
    val todayAttendance by viewModel.todayAttendance.collectAsState()
    val monthlyAttendance by viewModel.monthlyAttendance.collectAsState()
    val attendanceOverview by viewModel.attendanceOverview.collectAsState()
    val todayWorkPlan by viewModel.todayWorkPlan.collectAsState()

    val recentRecords = monthlyAttendance.take(5)

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigationBar(
                selectedIndex = 1,
                onItemSelected = onNavigate
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            AttendancePageHeader()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(modifier = Modifier.height(20.dp))

                TodayAttendanceCard(
                    attendance = todayAttendance,
                    onCalendarClick = onCalendarClick
                )

                if (todayAttendance.checkIn == null) {
                    Spacer(modifier = Modifier.height(18.dp))

                    TodayWorkPlanCard(
                        workPlan = todayWorkPlan,
                        onWorkPlanChange = {
                            viewModel.setTodayWorkPlan(it)
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                FaceAttendanceCard(
                    onFaceRecognition = onFaceRecognition
                )

                Spacer(modifier = Modifier.height(26.dp))

                SectionHeading(
                    title = "Monthly Overview",
                    subtitle = "Your attendance performance this month"
                )

                Spacer(modifier = Modifier.height(12.dp))

                AttendanceSummaryCard(
                    overview = attendanceOverview
                )

                Spacer(modifier = Modifier.height(26.dp))

                SectionHeading(
                    title = "Recent Attendance",
                    subtitle = "Your latest attendance records"
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (recentRecords.isEmpty()) {
                    EmptyAttendanceHistory()
                } else {
                    recentRecords.forEachIndexed { index, record ->

                        AttendanceHistoryItem(record = record)

                        if (index != recentRecords.lastIndex) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ------------------------------------------------------------
// PAGE HEADER
// ------------------------------------------------------------

@Composable
private fun AttendancePageHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = AttendanceHeaderGradient,
                shape = RoundedCornerShape(
                    bottomStart = 28.dp,
                    bottomEnd = 28.dp
                )
            )
            .padding(
                start = 22.dp,
                end = 22.dp,
                top = 25.dp,
                bottom = 27.dp
            )
    ) {
        Column {
            Text(
                text = "ATTENDANCE MANAGEMENT",
                color = Color.White.copy(alpha = 0.72f),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Attendance",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Track your working hours and daily attendance.",
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

// ------------------------------------------------------------
// SECTION HEADING
// ------------------------------------------------------------

@Composable
private fun SectionHeading(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            color = TextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// ------------------------------------------------------------
// TODAY'S ATTENDANCE
// ------------------------------------------------------------

@Composable
private fun TodayAttendanceCard(
    attendance: AttendanceRecord,
    onCalendarClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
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
                .padding(18.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "TODAY",
                        color = AccentBlue,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = attendance.status,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Your attendance status",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                IconButton(
                    onClick = onCalendarClick,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LightBlue)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Open attendance calendar",
                        tint = AccentBlue,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MutedBackground)
                    .padding(vertical = 15.dp, horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TodayTimeItem(
                    title = "CHECK IN",
                    value = attendance.checkIn ?: "--:--"
                )

                TodayTimeItem(
                    title = "CHECK OUT",
                    value = attendance.checkOut ?: "--:--"
                )

                TodayTimeItem(
                    title = "WORKING HOURS",
                    value = attendance.workingHours
                )
            }

            Spacer(modifier = Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Short By",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = attendance.shortBy,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TodayTimeItem(
    title: String,
    value: String
) {
    Column(
        modifier = Modifier.width(94.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = value,
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

// ------------------------------------------------------------
// TODAY'S WORK PLAN
// ------------------------------------------------------------

@Composable
private fun TodayWorkPlanCard(
    workPlan: String,
    onWorkPlanChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = AccentBlue,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Today's Work Plan",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Plan your priorities for today",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = workPlan,
                onValueChange = onWorkPlanChange,
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                placeholder = {
                    Text(
                        text = "What are you planning to work on today?"
                    )
                },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Optional",
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

// ------------------------------------------------------------
// FACE RECOGNITION
// ------------------------------------------------------------

@Composable
private fun FaceAttendanceCard(
    onFaceRecognition: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AttendanceCardGradient)
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(27.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Mark Your Attendance",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Verify your identity using face recognition.",
                        color = Color.White.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onFaceRecognition,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = NavyDark
                )
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )

                Spacer(modifier = Modifier.width(9.dp))

                Text(
                    text = "Verify with Face",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ------------------------------------------------------------
// MONTHLY SUMMARY
// ------------------------------------------------------------

@Composable
private fun AttendanceSummaryCard(
    overview: AttendanceOverview
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(22.dp)
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Attendance Overview",
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Current month",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(LightBlue)
                            .border(
                                width = 1.dp,
                                color = Color(0xFFD6E4FF),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${overview.attendanceRate}%",
                            color = AccentBlue,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = "Rate",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.present,
                    label = "Present",
                    icon = Icons.Default.CheckCircle,
                    iconBackground = SuccessLight,
                    iconTint = Success
                )

                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.late,
                    label = "Late",
                    icon = Icons.Default.Schedule,
                    iconBackground = TealLight,
                    iconTint = Teal
                )

                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.shortHours,
                    label = "Short Hours",
                    icon = Icons.Default.AccessTime,
                    iconBackground = Color(0xFFFFF5DE),
                    iconTint = Color(0xFFB77900)
                )

                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.absent,
                    label = "Absent",
                    icon = Icons.Default.Warning,
                    iconBackground = Color(0xFFFFEEEE),
                    iconTint = Color(0xFFD64545)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderColor)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.leave,
                    label = "Leave",
                    icon = Icons.Default.CalendarMonth,
                    iconBackground = TealLight,
                    iconTint = Teal
                )

                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.checkOutRequired,
                    label = "Not Check-out",
                    icon = Icons.Default.Schedule,
                    iconBackground = Color(0xFFFFF5DE),
                    iconTint = Color(0xFFB77900)
                )

                SummaryItem(
                    modifier = Modifier.weight(1f),
                    value = overview.notMarked,
                    label = "Not Marked",
                    icon = Icons.Default.AccessTime,
                    iconBackground = Color(0xFFF0F2F5),
                    iconTint = TextSecondary
                )
            }
        }
    }
}

// ------------------------------------------------------------
// SUMMARY ITEM
// ------------------------------------------------------------

@Composable
private fun SummaryItem(
    modifier: Modifier,
    value: Int,
    label: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(19.dp)
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        Text(
            text = value.toString(),
            color = TextPrimary,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = label,
            color = TextSecondary,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 2
        )
    }
}

// ------------------------------------------------------------
// ATTENDANCE HISTORY
// ------------------------------------------------------------

@Composable
private fun AttendanceHistoryItem(
    record: AttendanceRecord
) {
    val normalizedStatus = record.status.trim().lowercase()

    val statusColor = when (normalizedStatus) {
        "present" -> Success
        "late" -> Teal
        "short hours" -> Color(0xFFB77900)
        "absent" -> Color(0xFFD64545)
        "leave" -> Teal
        "check-out required" -> Color(0xFFB77900)
        "not marked" -> TextSecondary
        else -> TextSecondary
    }

    val statusBackground = when (normalizedStatus) {
        "present" -> SuccessLight
        "late" -> TealLight
        "short hours" -> Color(0xFFFFF5DE)
        "absent" -> Color(0xFFFFEEEE)
        "leave" -> TealLight
        "check-out required" -> Color(0xFFFFF5DE)
        "not marked" -> Color(0xFFF0F2F5)
        else -> Color(0xFFF0F2F5)
    }

    val statusIcon = when (normalizedStatus) {
        "present" -> Icons.Default.CheckCircle
        "late" -> Icons.Default.Schedule
        "short hours" -> Icons.Default.AccessTime
        "absent" -> Icons.Default.Warning
        "leave" -> Icons.Default.CalendarMonth
        "check-out required" -> Icons.Default.Schedule
        else -> Icons.Default.AccessTime
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(statusBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = record.date,
                        color = TextPrimary,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "IN ${record.checkIn ?: "--:--"}",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Text(
                            text = "OUT ${record.checkOut ?: "--:--"}",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = record.status,
                        color = statusColor,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = record.workingHours,
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderColor)
            )

            Spacer(modifier = Modifier.height(9.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Short By",
                    color = TextSecondary,
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    text = record.shortBy,
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ------------------------------------------------------------
// EMPTY ATTENDANCE HISTORY
// ------------------------------------------------------------

@Composable
private fun EmptyAttendanceHistory() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = BorderColor,
                shape = RoundedCornerShape(18.dp)
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 30.dp,
                    horizontal = 20.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(LightBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "No Attendance Records",
                color = TextPrimary,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Your attendance history will appear here.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
