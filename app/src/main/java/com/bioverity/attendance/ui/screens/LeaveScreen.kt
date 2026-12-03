
package com.bioverity.attendance.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import android.provider.OpenableColumns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.bioverity.attendance.data.model.LeaveApplication
import com.bioverity.attendance.viewmodel.LeaveViewModel

import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale

// ------------------------------------------------------------
// PROFESSIONAL COLOUR PALETTE
// ------------------------------------------------------------

private val LeaveNavy = Color(0xFF142B50)
private val LeaveBlue = Color(0xFF2563EB)
private val LeaveLightBlue = Color(0xFFEAF1FF)
private val LeaveBackground = Color(0xFFF4F7FC)
private val LeaveText = Color(0xFF172B4D)
private val LeaveMuted = Color(0xFF718096)
private val LeaveBorder = Color(0xFFE3EAF3)
private val LeaveGreen = Color(0xFF16845B)
private val LeaveRed = Color(0xFFCC4652)
private val LeaveAmber = Color(0xFFB7791F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    viewModel: LeaveViewModel,
    onBack: () -> Unit,
    isAdminOrManager: Boolean = false,
    onLeaveApproval: () -> Unit = {}
) {
    val context = LocalContext.current

    val leaveApplications by viewModel.leaveApplications.collectAsStateWithLifecycle()
    val leaveBalance by viewModel.leaveBalance.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val successMessage by viewModel.successMessage.collectAsStateWithLifecycle()

    var selectedDate by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(Calendar.getInstance().time)
        )
    }

    var displayDate by remember {
        mutableStateOf(
            SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
                .format(Calendar.getInstance().time)
        )
    }

    var selectedEndDate by remember { mutableStateOf(selectedDate) }
    var displayEndDate by remember { mutableStateOf(displayDate) }

    var reason by remember { mutableStateOf("") }
    var selectedLeaveType by remember { mutableStateOf("Sick Leave") }
    var leaveTypeExpanded by remember { mutableStateOf(false) }
    var shortLeaveHours by remember { mutableStateOf("") }

    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadLeaveApplications()
        viewModel.loadLeaveBalance()
    }

    val filePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri ->
            selectedFileUri = uri
            selectedFileName = uri?.let { getFileName(context, it) }
        }

    Scaffold(
        containerColor = LeaveBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Leave Management",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp
                        )
                        Text(
                            text = "Manage your time away",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            viewModel.loadLeaveApplications()
                            viewModel.loadLeaveBalance()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LeaveNavy
                )
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 18.dp,
                bottom = 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // ------------------------------------------------
            // ADMIN / MANAGER APPROVAL
            // ------------------------------------------------

            if (isAdminOrManager) {
                item {
                    AdminApprovalCard(onClick = onLeaveApproval)
                }
            }

            // ------------------------------------------------
            // LEAVE BALANCE DASHBOARD
            // ------------------------------------------------

            item {
                val balance = leaveBalance

                Column(
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        LeaveNavy,
                                        Color(0xFF234D85),
                                        LeaveBlue
                                    )
                                )
                            )
                            .padding(21.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarMonth,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.size(10.dp))

                                Text(
                                    text = "LEAVE OVERVIEW",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            }

                            Text(
                                text = "My Leave Balance",
                                color = Color.White,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = balance?.year?.let {
                                    "Your leave summary for $it"
                                } ?: "Your annual leave summary",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 13.sp
                            )

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.2f)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Balance status",
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = if (balance != null) "Available" else "Loading",
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 15.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .padding(horizontal = 13.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = balance?.year?.toString() ?: "—",
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Available Leave Categories",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = LeaveText
                    )

                    Text(
                        text = "Track your entitlement, usage and remaining allowance.",
                        fontSize = 12.sp,
                        color = LeaveMuted
                    )

                    if (balance != null) {

                        LeaveBalanceRow(
                            title = "Annual Leave",
                            entitled = balance.annualLeave.entitledDays,
                            used = balance.annualLeave.usedDays,
                            remaining = balance.annualLeave.remainingDays,
                            unit = "days"
                        )

                        LeaveBalanceRow(
                            title = "Casual Leave",
                            entitled = balance.casualLeave.entitledDays,
                            used = balance.casualLeave.usedDays,
                            remaining = balance.casualLeave.remainingDays,
                            unit = "days"
                        )

                        LeaveBalanceRow(
                            title = "Sick Leave",
                            entitled = balance.sickLeave.entitledDays,
                            used = balance.sickLeave.usedDays,
                            remaining = balance.sickLeave.remainingDays,
                            unit = "days"
                        )

                        ShortLeaveBalanceCard(
                            configured = balance.shortLeave.configured,
                            remaining = balance.shortLeave.remainingHours,
                            used = balance.shortLeave.usedHours
                        )

                        UnpaidLeaveBalanceCard(
                            usedDays = balance.unpaidLeave.usedDays
                        )

                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = LeaveBlue
                                )
                                Spacer(modifier = Modifier.size(12.dp))
                                Text(
                                    text = "Loading your leave balance...",
                                    color = LeaveMuted,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // ------------------------------------------------
            // APPLICATION FORM
            // ------------------------------------------------

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(19.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "NEW APPLICATION",
                                color = LeaveBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.1.sp
                            )

                            Text(
                                text = "Apply for Leave",
                                color = LeaveText,
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Complete the details to submit your request.",
                                color = LeaveMuted,
                                fontSize = 13.sp
                            )
                        }

                        HorizontalDivider(color = LeaveBorder)

                        // LEAVE TYPE

                        FormLabel("Leave Type")

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { leaveTypeExpanded = true },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 15.dp,
                                    vertical = 14.dp
                                ),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = LeaveText
                                )
                            ) {
                                Text(
                                    text = selectedLeaveType,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "⌄",
                                    fontSize = 19.sp,
                                    color = LeaveBlue
                                )
                            }

                            DropdownMenu(
                                expanded = leaveTypeExpanded,
                                onDismissRequest = {
                                    leaveTypeExpanded = false
                                }
                            ) {
                                listOf(
                                    "Sick Leave",
                                    "Short Leave",
                                    "Unpaid Leave",
                                    "Annual Leave",
                                    "Casual Leave"
                                ).forEach { leaveType ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = leaveType,
                                                fontSize = 14.sp
                                            )
                                        },
                                        onClick = {
                                            selectedLeaveType = leaveType
                                            leaveTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // START DATE

                        FormLabel("Start Date")

                        OutlinedButton(
                            onClick = {
                                val calendar = Calendar.getInstance()

                                val datePicker = DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val selectedCalendar = Calendar.getInstance()
                                        selectedCalendar.set(year, month, day)

                                        selectedDate = SimpleDateFormat(
                                            "yyyy-MM-dd",
                                            Locale.getDefault()
                                        ).format(selectedCalendar.time)

                                        displayDate = SimpleDateFormat(
                                            "dd MMMM yyyy",
                                            Locale.getDefault()
                                        ).format(selectedCalendar.time)

                                        selectedEndDate = selectedDate
                                        displayEndDate = displayDate
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                )

                                val today = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, 0)
                                    set(Calendar.MINUTE, 0)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                }

                                datePicker.datePicker.minDate = today.timeInMillis
                                datePicker.show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp),
                            contentPadding = PaddingValues(
                                horizontal = 14.dp,
                                vertical = 14.dp
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = LeaveText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = LeaveBlue
                            )
                            Spacer(modifier = Modifier.size(11.dp))
                            Text(
                                text = displayDate,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // END DATE

                        FormLabel("End Date")

                        OutlinedButton(
                            onClick = {
                                val dateFormat = SimpleDateFormat(
                                    "yyyy-MM-dd",
                                    Locale.getDefault()
                                )

                                val initialCalendar = Calendar.getInstance()
                                dateFormat.parse(selectedEndDate)?.let {
                                    initialCalendar.time = it
                                }

                                val datePicker = DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        val selectedCalendar = Calendar.getInstance()
                                        selectedCalendar.set(year, month, day)

                                        selectedEndDate = dateFormat.format(
                                            selectedCalendar.time
                                        )

                                        displayEndDate = SimpleDateFormat(
                                            "dd MMMM yyyy",
                                            Locale.getDefault()
                                        ).format(selectedCalendar.time)
                                    },
                                    initialCalendar.get(Calendar.YEAR),
                                    initialCalendar.get(Calendar.MONTH),
                                    initialCalendar.get(Calendar.DAY_OF_MONTH)
                                )

                                val startCalendar = Calendar.getInstance()
                                dateFormat.parse(selectedDate)?.let {
                                    startCalendar.time = it
                                }

                                startCalendar.set(Calendar.HOUR_OF_DAY, 0)
                                startCalendar.set(Calendar.MINUTE, 0)
                                startCalendar.set(Calendar.SECOND, 0)
                                startCalendar.set(Calendar.MILLISECOND, 0)

                                datePicker.datePicker.minDate =
                                    startCalendar.timeInMillis

                                datePicker.show()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp),
                            contentPadding = PaddingValues(
                                horizontal = 14.dp,
                                vertical = 14.dp
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = LeaveText
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = LeaveBlue
                            )
                            Spacer(modifier = Modifier.size(11.dp))
                            Text(
                                text = displayEndDate,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        // SHORT LEAVE HOURS

                        if (selectedLeaveType == "Short Leave") {
                            FormLabel("Short Leave Hours")

                            OutlinedTextField(
                                value = shortLeaveHours,
                                onValueChange = { value ->
                                    if (
                                        value.isEmpty() ||
                                        value.matches(Regex("^\\d*\\.?\\d*$"))
                                    ) {
                                        shortLeaveHours = value
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Enter hours") },
                                placeholder = { Text("Example: 2") },
                                singleLine = true,
                                shape = RoundedCornerShape(13.dp),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                )
                            )
                        }

                        // REASON

                        FormLabel("Reason for Leave")

                        OutlinedTextField(
                            value = reason,
                            onValueChange = { reason = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4,
                            maxLines = 6,
                            placeholder = {
                                Text("Explain why you need leave...")
                            },
                            shape = RoundedCornerShape(13.dp)
                        )

                        // ATTACHMENT

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FormLabel("Supporting Attachment")

                            Text(
                                text = "Optional · PDF or image",
                                color = LeaveMuted,
                                fontSize = 12.sp
                            )

                            OutlinedButton(
                                onClick = {
                                    filePickerLauncher.launch("*/*")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(13.dp),
                                contentPadding = PaddingValues(13.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = LeaveBlue
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "Choose Attachment",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            selectedFileName?.let { fileName ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(LeaveLightBlue)
                                        .padding(start = 12.dp, end = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = null,
                                        tint = LeaveBlue,
                                        modifier = Modifier.size(19.dp)
                                    )

                                    Spacer(modifier = Modifier.size(8.dp))

                                    Text(
                                        text = fileName,
                                        modifier = Modifier.weight(1f),
                                        color = LeaveNavy,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    IconButton(
                                        onClick = {
                                            selectedFileUri = null
                                            selectedFileName = null
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remove attachment",
                                            tint = LeaveRed
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = LeaveBorder)

                        // SUBMIT

                        Button(
                            onClick = {
                                viewModel.submitLeave(
                                    context = context,
                                    leaveDate = selectedDate,
                                    endDate = selectedEndDate,
                                    leaveType = selectedLeaveType,
                                    shortLeaveHours = shortLeaveHours,
                                    reason = reason,
                                    fileUri = selectedFileUri
                                )

                                // Preserve existing form-clearing behaviour.
                                reason = ""
                                selectedFileUri = null
                                selectedFileName = null
                            },
                            enabled = reason.trim().isNotEmpty() && !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LeaveBlue,
                                disabledContainerColor = Color(0xFFB8C5D9)
                            )
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(21.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Submit Leave Application",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // ------------------------------------------------
            // ERROR MESSAGE
            // ------------------------------------------------

            errorMessage?.let { error ->
                item {
                    MessageCard(
                        message = error,
                        isError = true
                    )
                }
            }

            // ------------------------------------------------
            // SUCCESS MESSAGE
            // ------------------------------------------------

            successMessage?.let { success ->
                item {
                    MessageCard(
                        message = success,
                        isError = false
                    )
                }
            }

            // ------------------------------------------------
            // APPLICATION HISTORY HEADER
            // ------------------------------------------------

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "APPLICATION HISTORY",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = LeaveBlue,
                        letterSpacing = 1.1.sp
                    )

                    Text(
                        text = "My Applications",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = LeaveText
                    )

                    Text(
                        text = "Review the status of your submitted leave requests.",
                        fontSize = 12.sp,
                        color = LeaveMuted
                    )
                }
            }

            // ------------------------------------------------
            // APPLICATION LIST
            // ------------------------------------------------

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LeaveBlue)
                    }
                }
            } else if (leaveApplications.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(25.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = LeaveBlue,
                                modifier = Modifier.size(35.dp)
                            )

                            Text(
                                text = "No Applications Yet",
                                fontWeight = FontWeight.Bold,
                                color = LeaveText,
                                fontSize = 16.sp
                            )

                            Text(
                                text = "Your submitted leave requests will appear here.",
                                fontSize = 12.sp,
                                color = LeaveMuted
                            )
                        }
                    }
                }
            } else {
                items(
                    items = leaveApplications,
                    key = { it.id }
                ) { leave ->
                    LeaveApplicationCard(leave = leave)
                }
            }
        }
    }
}

// ------------------------------------------------------------
// FORM LABEL
// ------------------------------------------------------------

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = LeaveText
    )
}

// ------------------------------------------------------------
// ADMIN APPROVAL CARD
// ------------------------------------------------------------

@Composable
private fun AdminApprovalCard(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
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
                    .clip(RoundedCornerShape(13.dp))
                    .background(LeaveLightBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = LeaveBlue,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Leave Approval",
                    color = LeaveText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Text(
                    text = "Review employee leave requests.",
                    color = LeaveMuted,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = onClick,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(
                    horizontal = 14.dp,
                    vertical = 9.dp
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LeaveNavy
                )
            ) {
                Text(
                    text = "Review",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// ------------------------------------------------------------
// LEAVE BALANCE CARD
// ------------------------------------------------------------

@Composable
private fun LeaveBalanceRow(
    title: String,
    entitled: Int?,
    used: Int,
    remaining: Int?,
    unit: String
) {
    val configured = entitled != null && remaining != null
    val entitlement = entitled ?: 0
    val available = remaining ?: 0

    val progress = if (configured && entitlement > 0) {
        (used.toFloat() / entitlement.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LeaveLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = LeaveBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.size(10.dp))

                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = LeaveText
                )

                if (configured) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(LeaveLightBlue)
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "Available",
                            color = LeaveBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (configured) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceValue(
                        label = "Remaining",
                        value = "$available $unit",
                        highlight = true
                    )

                    BalanceValue(
                        label = "Used",
                        value = "$used $unit"
                    )

                    BalanceValue(
                        label = "Entitled",
                        value = "$entitlement $unit",
                        alignEnd = true
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(LeaveLightBlue)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(LeaveBlue)
                    )
                }

                Text(
                    text = "${(progress * 100).toInt()}% of entitlement used",
                    color = LeaveMuted,
                    fontSize = 10.sp
                )
            } else {
                Text(
                    text = "Used: $used $unit",
                    color = LeaveText,
                    fontSize = 14.sp
                )

                Text(
                    text = "Leave allowance not configured",
                    color = LeaveAmber,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun BalanceValue(
    label: String,
    value: String,
    highlight: Boolean = false,
    alignEnd: Boolean = false
) {
    Column(
        horizontalAlignment = if (alignEnd) {
            Alignment.End
        } else {
            Alignment.Start
        },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = LeaveMuted,
            fontSize = 10.sp
        )

        Text(
            text = value,
            color = if (highlight) LeaveBlue else LeaveText,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

// ------------------------------------------------------------
// SHORT LEAVE BALANCE
// ------------------------------------------------------------

@Composable
private fun ShortLeaveBalanceCard(
    configured: Boolean,
    remaining: Double?,
    used: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Short Leave",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = LeaveText
            )

            if (configured) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BalanceValue(
                        label = "Remaining",
                        value = "${remaining ?: 0.0} hrs",
                        highlight = true
                    )

                    BalanceValue(
                        label = "Used",
                        value = "$used hrs",
                        alignEnd = true
                    )
                }
            } else {
                Text(
                    text = "Used: $used hours",
                    color = LeaveText,
                    fontSize = 14.sp
                )

                Text(
                    text = "Allowance not configured",
                    color = LeaveAmber,
                    fontSize = 11.sp
                )
            }
        }
    }
}

// ------------------------------------------------------------
// UNPAID LEAVE BALANCE
// ------------------------------------------------------------

@Composable
private fun UnpaidLeaveBalanceCard(
    usedDays: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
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
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFFFFF4E5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = LeaveAmber
                )
            }

            Spacer(modifier = Modifier.size(11.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Unpaid Leave",
                    color = LeaveText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Approved unpaid leave used",
                    color = LeaveMuted,
                    fontSize = 11.sp
                )
            }

            Text(
                text = "$usedDays days",
                color = LeaveNavy,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ------------------------------------------------------------
// MESSAGE CARD
// ------------------------------------------------------------

@Composable
private fun MessageCard(
    message: String,
    isError: Boolean
) {
    val background = if (isError) {
        Color(0xFFFFEEEE)
    } else {
        Color(0xFFE8F6EF)
    }

    val foreground = if (isError) {
        LeaveRed
    } else {
        LeaveGreen
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) {
                    Icons.Default.Error
                } else {
                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = foreground
            )

            Spacer(modifier = Modifier.size(9.dp))

            Text(
                text = message,
                color = foreground,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ------------------------------------------------------------
// LEAVE APPLICATION CARD
// ------------------------------------------------------------

@Composable
private fun LeaveApplicationCard(
    leave: LeaveApplication
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(39.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(LeaveLightBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = LeaveBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.size(11.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = formatLeaveDate(leave.leaveDate),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = LeaveText
                    )

                    Text(
                        text = "Leave request",
                        color = LeaveMuted,
                        fontSize = 11.sp
                    )
                }

                LeaveStatusBadge(status = leave.status)
            }

            HorizontalDivider(color = LeaveBorder)

            Text(
                text = leave.reason,
                fontSize = 13.sp,
                color = LeaveText
            )

            if (!leave.attachmentUrl.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = null,
                        tint = LeaveBlue,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(modifier = Modifier.size(5.dp))

                    Text(
                        text = "Attachment included",
                        fontSize = 11.sp,
                        color = LeaveBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            HorizontalDivider(color = LeaveBorder)

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Submitted: ${formatSriLankaDateTime(leave.createdAt)}",
                    fontSize = 11.sp,
                    color = LeaveMuted
                )

                Text(
                    text = "Last updated: ${formatSriLankaDateTime(leave.updatedAt)}",
                    fontSize = 11.sp,
                    color = LeaveMuted
                )
            }
        }
    }
}

// ------------------------------------------------------------
// STATUS BADGE
// ------------------------------------------------------------

@Composable
private fun LeaveStatusBadge(
    status: String
) {
    val normalizedStatus = status.uppercase()

    val backgroundColor = when (normalizedStatus) {
        "APPROVED" -> Color(0xFFE5F5ED)
        "REJECTED" -> Color(0xFFFFEAEA)
        else -> Color(0xFFFFF3DC)
    }

    val textColor = when (normalizedStatus) {
        "APPROVED" -> LeaveGreen
        "REJECTED" -> LeaveRed
        else -> LeaveAmber
    }

    val icon = when (normalizedStatus) {
        "APPROVED" -> Icons.Default.CheckCircle
        "REJECTED" -> Icons.Default.Close
        else -> Icons.Default.Schedule
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 9.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = textColor,
            modifier = Modifier.size(13.dp)
        )

        Text(
            text = normalizedStatus,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

// ------------------------------------------------------------
// FORMAT LEAVE DATE
// ------------------------------------------------------------

private fun formatLeaveDate(date: String): String {
    return try {
        val inputFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val outputFormat = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        )

        val parsedDate = inputFormat.parse(date)

        if (parsedDate != null) {
            outputFormat.format(parsedDate)
        } else {
            date
        }
    } catch (_: Exception) {
        date
    }
}

// ------------------------------------------------------------
// FORMAT SUPABASE TIMESTAMP - SRI LANKA TIME
// ------------------------------------------------------------

private fun formatSriLankaDateTime(
    value: String?
): String {
    if (value.isNullOrBlank()) return "-"

    return try {
        val sriLankaZone = ZoneId.of("Asia/Colombo")

        val formatter = DateTimeFormatter.ofPattern(
            "dd MMM yyyy, hh:mm a",
            Locale.ENGLISH
        )

        OffsetDateTime
            .parse(value)
            .atZoneSameInstant(sriLankaZone)
            .format(formatter)
    } catch (_: Exception) {
        "-"
    }
}

// ------------------------------------------------------------
// GET SELECTED FILE NAME
// ------------------------------------------------------------

private fun getFileName(
    context: android.content.Context,
    uri: Uri
): String? {
    var fileName: String? = null

    context.contentResolver
        .query(
            uri,
            null,
            null,
            null,
            null
        )
        ?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(
                OpenableColumns.DISPLAY_NAME
            )

            if (nameIndex >= 0 && cursor.moveToFirst()) {
                fileName = cursor.getString(nameIndex)
            }
        }

    return fileName
}
