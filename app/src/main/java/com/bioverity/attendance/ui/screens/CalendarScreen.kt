package com.bioverity.attendance.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bioverity.attendance.data.model.AttendanceRecord
import com.bioverity.attendance.ui.theme.Background
import com.bioverity.attendance.ui.theme.CardWhite
import com.bioverity.attendance.ui.theme.Success
import com.bioverity.attendance.ui.theme.TextPrimary
import com.bioverity.attendance.ui.theme.TextSecondary
import com.bioverity.attendance.viewmodel.AttendanceViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Corporate calendar palette
private val CalendarNavy = Color(0xFF173B70)
private val CalendarBlue = Color(0xFF2563EB)
private val CalendarBlueSoft = Color(0xFFEAF1FF)
private val PoyaColor = Color(0xFF2563EB)
private val LateColor = Color(0xFFF59E0B)
private val AbsentColor = Color(0xFFDC6262)
private val HolidayBackground = Color(0xFFEAF1FF)
private val BorderColor = Color(0xFFE7ECF3)
private val MutedSurface = Color(0xFFF5F7FB)

// Sri Lankan Poya dates for 2026 (as supplied in the original screen).
private val poyaHolidays2026: Map<LocalDate, String> = mapOf(
    LocalDate.of(2026, 1, 3) to "Duruthu Full Moon Poya Day",
    LocalDate.of(2026, 2, 1) to "Navam Full Moon Poya Day",
    LocalDate.of(2026, 3, 2) to "Medin Full Moon Poya Day",
    LocalDate.of(2026, 4, 1) to "Bak Full Moon Poya Day",
    LocalDate.of(2026, 5, 1) to "Vesak Full Moon Poya Day",
    LocalDate.of(2026, 5, 30) to "Adhi Poson Full Moon Poya Day",
    LocalDate.of(2026, 6, 29) to "Poson Full Moon Poya Day",
    LocalDate.of(2026, 7, 29) to "Esala Full Moon Poya Day",
    LocalDate.of(2026, 8, 27) to "Nikini Full Moon Poya Day",
    LocalDate.of(2026, 9, 26) to "Binara Full Moon Poya Day",
    LocalDate.of(2026, 10, 25) to "Vap Full Moon Poya Day",
    LocalDate.of(2026, 11, 24) to "Il Full Moon Poya Day",
    LocalDate.of(2026, 12, 23) to "Unduvap Full Moon Poya Day"
)

private fun getPoyaHoliday(date: LocalDate): String? =
    if (date.year == 2026) poyaHolidays2026[date] else null

private val attendanceDateFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)

@Composable
fun CalendarScreen(
    viewModel: AttendanceViewModel,
    onBack: () -> Unit
) {
    val sriLankaZone = remember { ZoneId.of("Asia/Colombo") }
    val monthlyAttendance by viewModel.monthlyAttendance.collectAsState()

    val today = remember { LocalDate.now(sriLankaZone) }
    var displayedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var selectedDate by remember { mutableStateOf(today) }

    val firstDayOffset = displayedMonth.atDay(1).dayOfWeek.value - 1
    val daysInMonth = displayedMonth.lengthOfMonth()
    val monthAttendance = remember(monthlyAttendance, displayedMonth) {
        monthlyAttendance.filter { record ->
            try {
                YearMonth.from(LocalDate.parse(record.date, attendanceDateFormatter)) == displayedMonth
            } catch (_: Exception) {
                false
            }
        }
    }
    val presentCount = monthAttendance.count { it.status.equals("Present", true) }
    val lateCount = monthAttendance.count { it.status.equals("Late", true) }
    val absentCount = monthAttendance.count { it.status.equals("Absent", true) }
    val selectedAttendance = remember(monthlyAttendance, selectedDate) {
        monthlyAttendance.firstOrNull {
            try {
                LocalDate.parse(it.date, attendanceDateFormatter) == selectedDate
            } catch (_: Exception) {
                false
            }
        }
    }
    val selectedPoyaHoliday = getPoyaHoliday(selectedDate)
    val monthLabel = displayedMonth.format(
        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
    )
    val selectedDateLabel = selectedDate.format(
        DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.ENGLISH)
    )
    val canGoNext = displayedMonth.isBefore(YearMonth.from(today))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {
                Text(
                    text = "Attendance Calendar",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Your monthly attendance at a glance",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CalendarBlueSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Event,
                    contentDescription = "Calendar",
                    tint = CalendarBlue,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Monthly summary
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CalendarNavy)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "MONTHLY OVERVIEW",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = monthLabel,
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryMetric(
                        modifier = Modifier.weight(1f),
                        value = presentCount.toString(),
                        label = "Present",
                        dotColor = Color(0xFF70D6A0)
                    )
                    SummaryMetric(
                        modifier = Modifier.weight(1f),
                        value = lateCount.toString(),
                        label = "Late",
                        dotColor = Color(0xFFFFC45C)
                    )
                    SummaryMetric(
                        modifier = Modifier.weight(1f),
                        value = absentCount.toString(),
                        label = "Absent",
                        dotColor = Color(0xFFFF8585)
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Month navigation and calendar
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = {
                            displayedMonth = displayedMonth.minusMonths(1)
                            selectedDate = displayedMonth.atDay(1)
                        }
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Previous month",
                            tint = CalendarNavy
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = monthLabel,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Select a date to view details",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            if (canGoNext) {
                                displayedMonth = displayedMonth.plusMonths(1)
                                selectedDate = displayedMonth.atDay(1)
                            }
                        },
                        enabled = canGoNext
                    ) {
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = "Next month",
                            tint = if (canGoNext) CalendarNavy else Color.LightGray
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                val totalCells = firstDayOffset + daysInMonth
                val rows = (totalCells + 6) / 7

                repeat(rows) { rowIndex ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        repeat(7) { columnIndex ->
                            val cellIndex = rowIndex * 7 + columnIndex
                            val dayNumber = cellIndex - firstDayOffset + 1

                            if (dayNumber !in 1..daysInMonth) {
                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                )
                            } else {
                                val date = displayedMonth.atDay(dayNumber)
                                val attendance = monthAttendance.firstOrNull {
                                    try {
                                        LocalDate.parse(it.date, attendanceDateFormatter) == date
                                    } catch (_: Exception) {
                                        false
                                    }
                                }
                                CalendarDay(
                                    modifier = Modifier.weight(1f),
                                    date = date,
                                    attendance = attendance,
                                    poyaHoliday = getPoyaHoliday(date),
                                    isToday = date == today,
                                    isSelected = date == selectedDate,
                                    onClick = { selectedDate = date }
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MutedSurface)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalendarLegend(Success, "Present")
                    CalendarLegend(LateColor, "Late")
                    CalendarLegend(AbsentColor, "Absent")
                    CalendarLegend(PoyaColor, "Poya")
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Selected date details
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "SELECTED DATE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    color = CalendarBlue
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = selectedDateLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(Modifier.height(14.dp))

                when {
                    selectedPoyaHoliday != null -> {
                        DetailStatusPill(
                            label = "Poya Holiday",
                            color = PoyaColor,
                            background = HolidayBackground
                        )
                        Spacer(Modifier.height(12.dp))
                        AttendanceDetailRow("Holiday", selectedPoyaHoliday)
                    }

                    selectedAttendance == null -> {
                        DetailStatusPill(
                            label = "No attendance record",
                            color = TextSecondary,
                            background = MutedSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (selectedDate.isAfter(today)) {
                                "This date is in the future."
                            } else {
                                "There is no attendance record for this date."
                            },
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    else -> {
                        val statusColor = getAttendanceColor(selectedAttendance.status)
                        DetailStatusPill(
                            label = selectedAttendance.status,
                            color = statusColor,
                            background = statusColor.copy(alpha = 0.10f)
                        )
                        Spacer(Modifier.height(12.dp))
                        AttendanceDetailRow("Check-in", selectedAttendance.checkIn ?: "--")
                        AttendanceDetailRow("Check-out", selectedAttendance.checkOut ?: "--")
                        AttendanceDetailRow("Working hours", selectedAttendance.workingHours)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetric(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    dotColor: Color
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.10f))
            .padding(horizontal = 10.dp, vertical = 11.dp)
    ) {
        Text(
            text = value,
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .background(dotColor, CircleShape)
            )
            Spacer(Modifier.size(5.dp))
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun CalendarDay(
    modifier: Modifier,
    date: LocalDate,
    attendance: AttendanceRecord?,
    poyaHoliday: String?,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> CalendarBlue
        poyaHoliday != null -> HolidayBackground
        isToday -> CalendarBlueSoft
        else -> Color.Transparent
    }
    val textColor = when {
        isSelected -> Color.White
        poyaHoliday != null -> PoyaColor
        else -> TextPrimary
    }
    val attendanceColor = when {
        poyaHoliday != null -> PoyaColor
        attendance != null -> getAttendanceColor(attendance.status)
        else -> Color.Transparent
    }

    Column(
        modifier = modifier
            .height(54.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            fontSize = 13.sp,
            fontWeight = if (isToday || isSelected || poyaHoliday != null) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            color = textColor
        )
        Spacer(Modifier.height(4.dp))
        if (attendance != null || poyaHoliday != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        color = if (isSelected) Color.White else attendanceColor,
                        shape = CircleShape
                    )
            )
        } else {
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CalendarLegend(
    color: Color,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.size(4.dp))
        Text(
            text = text,
            fontSize = 9.sp,
            color = TextSecondary
        )
    }
}

@Composable
private fun DetailStatusPill(
    label: String,
    color: Color,
    background: Color
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = 11.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(color, CircleShape)
        )
        Spacer(Modifier.size(7.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = color
        )
    }
}

@Composable
private fun AttendanceDetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f)
        )
    }
}

private fun getAttendanceColor(status: String): Color {
    return when {
        status.equals("Present", ignoreCase = true) -> Success
        status.equals("Late", ignoreCase = true) -> LateColor
        status.equals("Absent", ignoreCase = true) -> AbsentColor
        else -> Color(0xFF9AA4B2)
    }
}
