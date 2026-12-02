
package com.bioverity.attendance.ui.screens

import android.app.DatePickerDialog
import android.net.Uri
import android.provider.OpenableColumns

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border

import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.compose.collectAsStateWithLifecycle

import com.bioverity.attendance.data.model.LeaveApplication
import com.bioverity.attendance.viewmodel.LeaveViewModel

import java.text.SimpleDateFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    viewModel: LeaveViewModel,
    onBack: () -> Unit,
    isAdminOrManager: Boolean = false,
    onLeaveApproval: () -> Unit = {}
) {

    val context = LocalContext.current


    /*
     * ============================================================
     * LEAVE APPLICATIONS
     * ============================================================
     */

    val leaveApplications by
    viewModel.leaveApplications
        .collectAsStateWithLifecycle()

    val leaveBalance by
    viewModel.leaveBalance
        .collectAsStateWithLifecycle()


    /*
     * ============================================================
     * LOADING
     * ============================================================
     */

    val isLoading by
    viewModel.isLoading
        .collectAsStateWithLifecycle()


    /*
     * ============================================================
     * SUBMIT LOADING
     * ============================================================
     */

    val isSubmitting by
    viewModel.isSubmitting
        .collectAsStateWithLifecycle()


    /*
     * ============================================================
     * ERROR
     * ============================================================
     */

    val errorMessage by
    viewModel.errorMessage
        .collectAsStateWithLifecycle()


    /*
     * ============================================================
     * SUCCESS
     * ============================================================
     */

    val successMessage by
    viewModel.successMessage
        .collectAsStateWithLifecycle()


    /*
     * ============================================================
     * SELECTED LEAVE DATE
     *
     * Database format:
     * yyyy-MM-dd
     * ============================================================
     */

    var selectedDate by remember {

        mutableStateOf(

            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).format(
                Calendar.getInstance().time
            )
        )
    }


    /*
     * ============================================================
     * DISPLAY DATE
     * ============================================================
     */

    var displayDate by remember {

        mutableStateOf(

            SimpleDateFormat(
                "dd MMMM yyyy",
                Locale.getDefault()
            ).format(
                Calendar.getInstance().time
            )
        )
    }


    /*
     * ============================================================
     * REASON
     * ============================================================
     */

    var reason by remember {
        mutableStateOf("")
    }
    // Leave type
    var selectedLeaveType by remember {
        mutableStateOf("Sick Leave")
    }
    var leaveTypeExpanded by remember {
        mutableStateOf(false)
    }

// End date for multi-day leave
    var selectedEndDate by remember {
        mutableStateOf(selectedDate)
    }

    var displayEndDate by remember {
        mutableStateOf(displayDate)
    }

// Short leave duration
    var shortLeaveHours by remember {
        mutableStateOf("")
    }


    /*
     * ============================================================
     * SELECTED FILE
     * ============================================================
     */

    var selectedFileUri by remember {
        mutableStateOf<Uri?>(null)
    }


    /*
     * ============================================================
     * SELECTED FILE NAME
     * ============================================================
     */

    var selectedFileName by remember {
        mutableStateOf<String?>(null)
    }


    /*
     * ============================================================
     * LOAD LEAVE APPLICATIONS
     * ============================================================
     */

    LaunchedEffect(Unit) {

        viewModel.loadLeaveApplications()


            viewModel.loadLeaveBalance()

    }


    /*
     * ============================================================
     * FILE PICKER
     * ============================================================
     */

    val filePickerLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts.GetContent()

        ) { uri ->

            selectedFileUri = uri

            selectedFileName =
                uri?.let {

                    getFileName(
                        context,
                        it
                    )
                }
        }


    /*
     * ============================================================
     * SCREEN
     * ============================================================
     */

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text = "Leave",
                        fontWeight =
                            FontWeight.Bold
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,
                            contentDescription =
                                "Back"
                        )
                    }
                },

                actions = {

                    /*
                     * Refresh
                     */
                    IconButton(

                        onClick = {

                            viewModel
                                .loadLeaveApplications()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Refresh,
                            contentDescription =
                                "Refresh"
                        )
                    }
                }
            )
        }

    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),

            contentPadding =
                PaddingValues(

                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 32.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {


            /*
             * ====================================================
             * ADMIN / MANAGER APPROVAL BUTTON
             * ====================================================
             */

            if (isAdminOrManager) {

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        shape =
                            RoundedCornerShape(16.dp),

                        colors =
                            CardDefaults.cardColors(

                                containerColor =
                                    MaterialTheme
                                        .colorScheme
                                        .primaryContainer
                            )
                    ) {

                        Row(

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Default.Verified,

                                contentDescription =
                                    null,

                                modifier =
                                    Modifier.size(28.dp),

                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .onPrimaryContainer
                            )

                            Spacer(
                                modifier =
                                    Modifier.size(12.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(

                                    text =
                                        "Leave Approval",

                                    fontSize = 17.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        MaterialTheme
                                            .colorScheme
                                            .onPrimaryContainer
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(3.dp)
                                )

                                Text(

                                    text =
                                        "Review and manage employee leave requests.",

                                    fontSize = 13.sp,

                                    color =
                                        MaterialTheme
                                            .colorScheme
                                            .onPrimaryContainer
                                )
                            }

                            Spacer(
                                modifier =
                                    Modifier.size(8.dp)
                            )

                            Button(

                                onClick =
                                    onLeaveApproval,

                                shape =
                                    RoundedCornerShape(10.dp)
                            ) {

                                Text(
                                    text = "Review"
                                )
                            }
                        }
                    }
                }
            }


            /*
             * ====================================================
             * EMPLOYEE LEAVE BALANCE DASHBOARD
             * ====================================================
             */



                item {

                    val balance = leaveBalance

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // Dashboard heading

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 0.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = "LEAVE MANAGEMENT",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                Text(
                                    text = "My Leave Balance",
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Text(
                                    text = balance?.year?.let {
                                        "Your leave summary for $it"
                                    } ?: "Loading your leave summary...",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        if (balance != null) {

                            Text(
                                text = "Available Leave Categories",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "View your entitlement, usage and remaining balance.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            // Annual Leave

                            LeaveBalanceRow(
                                title = "Annual Leave",
                                entitled = balance.annualLeave.entitledDays,
                                used = balance.annualLeave.usedDays,
                                remaining = balance.annualLeave.remainingDays,
                                unit = "days"
                            )

                            // Casual Leave

                            LeaveBalanceRow(
                                title = "Casual Leave",
                                entitled = balance.casualLeave.entitledDays,
                                used = balance.casualLeave.usedDays,
                                remaining = balance.casualLeave.remainingDays,
                                unit = "days"
                            )

                            // Sick Leave

                            LeaveBalanceRow(
                                title = "Sick Leave",
                                entitled = balance.sickLeave.entitledDays,
                                used = balance.sickLeave.usedDays,
                                remaining = balance.sickLeave.remainingDays,
                                unit = "days"
                            )

                            // Short Leave

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        text = "Short Leave",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (balance.shortLeave.configured) {

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {

                                            Column {
                                                Text(
                                                    text = "Remaining",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${balance.shortLeave.remainingHours ?: 0.0} hrs",
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Column(
                                                horizontalAlignment = Alignment.End
                                            ) {
                                                Text(
                                                    text = "Used",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = "${balance.shortLeave.usedHours} hrs",
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                    } else {

                                        Text(
                                            text = "Used: ${balance.shortLeave.usedHours} hours",
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )

                                        Text(
                                            text = "Allowance not configured",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }

                            // Unpaid Leave

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor =
                                        MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 2.dp
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Text(
                                        text = "Unpaid Leave",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "${balance.unpaidLeave.usedDays} days",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Text(
                                        text = "Approved unpaid leave used",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                        } else {

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {

                                Text(
                                    text = "Leave balance is not available. Please refresh.",
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }







            /*
             * ====================================================
             * APPLY FOR LEAVE - FORM CARD
             * ====================================================
             */

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement =
                            androidx.compose.foundation.layout.Arrangement.spacedBy(14.dp)
                    ) {

                        // FORM HEADER

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(5.dp)
                        ) {

                            Text(
                                text = "NEW LEAVE REQUEST",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Text(
                                text = "Apply for Leave",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Complete the details below to submit your leave application.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider()

                        // LEAVE TYPE

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Leave Type",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Box(modifier = Modifier.fillMaxWidth()) {

                                OutlinedButton(
                                    onClick = {
                                        leaveTypeExpanded = true
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 14.dp,
                                        vertical = 14.dp
                                    )
                                ) {

                                    Text(
                                        text = selectedLeaveType,
                                        modifier = Modifier.weight(1f)
                                    )

                                    Text("⌄")
                                }

                                androidx.compose.material3.DropdownMenu(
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

                                        androidx.compose.material3.DropdownMenuItem(
                                            text = {
                                                Text(leaveType)
                                            },
                                            onClick = {
                                                selectedLeaveType = leaveType
                                                leaveTypeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // START DATE

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Start Date",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedButton(
                                onClick = {

                                    val calendar = Calendar.getInstance()

                                    val year = calendar.get(Calendar.YEAR)
                                    val month = calendar.get(Calendar.MONTH)
                                    val day = calendar.get(Calendar.DAY_OF_MONTH)

                                    val datePicker = DatePickerDialog(
                                        context,
                                        { _, selectedYear, selectedMonth, selectedDay ->

                                            val selectedCalendar = Calendar.getInstance()

                                            selectedCalendar.set(
                                                selectedYear,
                                                selectedMonth,
                                                selectedDay
                                            )

                                            selectedDate = SimpleDateFormat(
                                                "yyyy-MM-dd",
                                                Locale.getDefault()
                                            ).format(selectedCalendar.time)

                                            displayDate = SimpleDateFormat(
                                                "dd MMMM yyyy",
                                                Locale.getDefault()
                                            ).format(selectedCalendar.time)

                                            // Reset end date when start date changes
                                            selectedEndDate = selectedDate
                                            displayEndDate = displayDate
                                        },
                                        year,
                                        month,
                                        day
                                    )

                                    val today = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, 0)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }

                                    datePicker.datePicker.minDate =
                                        today.timeInMillis

                                    datePicker.show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 14.dp,
                                    vertical = 14.dp
                                )
                            ) {

                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.size(10.dp))

                                Text(
                                    text = displayDate,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // END DATE

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "End Date",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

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
                                        { _, selectedYear, selectedMonth, selectedDay ->

                                            val selectedCalendar = Calendar.getInstance()

                                            selectedCalendar.set(
                                                selectedYear,
                                                selectedMonth,
                                                selectedDay
                                            )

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
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(
                                    horizontal = 14.dp,
                                    vertical = 14.dp
                                )
                            ) {

                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.size(10.dp))

                                Text(
                                    text = displayEndDate,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // SHORT LEAVE HOURS

                        if (selectedLeaveType == "Short Leave") {

                            Column(
                                verticalArrangement =
                                    androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                            ) {

                                Text(
                                    text = "Short Leave Hours",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )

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
                                    label = {
                                        Text("Enter hours")
                                    },
                                    placeholder = {
                                        Text("Example: 2")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    keyboardOptions =
                                        androidx.compose.foundation.text.KeyboardOptions(
                                            keyboardType =
                                                androidx.compose.ui.text.input.KeyboardType.Decimal
                                        )
                                )
                            }
                        }

                        // REASON

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Reason for Leave",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            OutlinedTextField(
                                value = reason,
                                onValueChange = {
                                    reason = it
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4,
                                maxLines = 6,
                                placeholder = {
                                    Text("Explain why you need leave...")
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // ATTACHMENT

                        Column(
                            verticalArrangement =
                                androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Supporting Attachment",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Optional. You can attach a PDF or image.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    filePickerLauncher.launch("*/*")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "Attach file"
                                )

                                Spacer(modifier = Modifier.size(8.dp))

                                Text("Choose File")
                            }

                            selectedFileName?.let { fileName ->

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor =
                                            MaterialTheme.colorScheme.secondaryContainer
                                    )
                                ) {

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Icon(
                                            imageVector = Icons.Default.AttachFile,
                                            contentDescription = null
                                        )

                                        Spacer(modifier = Modifier.size(8.dp))

                                        Text(
                                            text = fileName,
                                            modifier = Modifier.weight(1f),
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
                                                contentDescription = "Remove attachment"
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider()

                        // SUBMIT BUTTON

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

                                // Preserve existing form-clearing behaviour
                                reason = ""
                                selectedFileUri = null
                                selectedFileName = null
                            },
                            enabled = reason.trim().isNotEmpty() && !isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            if (isSubmitting) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )

                            } else {

                                Text(
                                    text = "Submit Leave Application",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }



            /*
             * ====================================================
             * ERROR MESSAGE
             * ====================================================
             */

            errorMessage?.let { error ->

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(

                                containerColor =
                                    MaterialTheme
                                        .colorScheme
                                        .errorContainer
                            ),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Row(

                            modifier =
                                Modifier.padding(12.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Default.Error,

                                contentDescription =
                                    null,

                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .onErrorContainer
                            )

                            Spacer(
                                modifier =
                                    Modifier.size(8.dp)
                            )

                            Text(

                                text =
                                    error,

                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onErrorContainer
                            )
                        }
                    }
                }
            }


            /*
             * ====================================================
             * SUCCESS MESSAGE
             * ====================================================
             */

            successMessage?.let { success ->

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(

                                containerColor =
                                    MaterialTheme
                                        .colorScheme
                                        .primaryContainer
                            ),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Text(

                            text =
                                success,

                            modifier =
                                Modifier.padding(12.dp),

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onPrimaryContainer,

                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }
                }
            }


            /*
             * ====================================================
             * MY APPLICATIONS
             * ====================================================
             */

            item {

                Divider()

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(

                    text =
                        "My Applications",

                    fontSize = 20.sp,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            /*
             * ====================================================
             * APPLICATION LIST
             * ====================================================
             */

            if (isLoading) {

                item {

                    Box(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        CircularProgressIndicator()
                    }
                }

            } else if (
                leaveApplications.isEmpty()
            ) {

                item {

                    Text(

                        text =
                            "No leave applications yet.",

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,

                        modifier =
                            Modifier.padding(
                                vertical = 16.dp
                            )
                    )
                }

            } else {

                items(

                    items =
                        leaveApplications,

                    key = {
                        it.id
                    }

                ) { leave ->

                    LeaveApplicationCard(
                        leave = leave
                    )
                }
            }
        }
    }
}


@Composable
private fun LeaveBalanceRow(
    title: String,
    entitled: Int?,
    used: Int,
    remaining: Int?,
    unit: String
) {
    val configured =
        entitled != null && remaining != null

    val progress =
        if (configured && entitled!! > 0) {
            (used.toFloat() / entitled.toFloat())
                .coerceIn(0f, 1f)
        } else {
            0f
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant.copy(
                    alpha = 0.45f
                )
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            if (configured) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Available",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$remaining $unit",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Used",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$used $unit",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Entitled",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$entitled $unit",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .background(
                            MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(7.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(10.dp)
                            )
                    )
                }

            } else {

                Text(
                    text = "Used: $used $unit",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Leave allowance not configured",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}




/*
 * ==============================================================
 * LEAVE APPLICATION CARD
 * ==============================================================
 */

@Composable
private fun LeaveApplicationCard(
    leave: LeaveApplication
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(14.dp),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface
            ),

        elevation =
            CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
    ) {

        Column(

            modifier =
                Modifier.padding(16.dp)
        ) {

            /*
             * Date + status
             */

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Column(

                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(

                        text =
                            formatLeaveDate(
                                leave.leaveDate
                            ),

                        fontSize = 17.sp,

                        fontWeight =
                            FontWeight.Bold
                    )

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(

                        text =
                            leave.reason,

                        fontSize = 14.sp,

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }


                LeaveStatusBadge(
                    status =
                        leave.status
                )
            }


            /*
             * Attachment
             */

            if (
                !leave.attachmentUrl
                    .isNullOrBlank()
            ) {

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Row(

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.AttachFile,

                        contentDescription =
                            null,

                        modifier =
                            Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier =
                            Modifier.size(4.dp)
                    )

                    Text(

                        text =
                            "Attachment included",

                        fontSize = 12.sp,

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
            }


            /*
             * Created timestamp
             */

            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )

            Text(

                text =
                    "Submitted: ${
                        formatSriLankaDateTime(
                            leave.createdAt
                        )
                    }",

                fontSize = 12.sp,

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            /*
             * Updated timestamp
             */

            Text(

                text =
                    "Last updated: ${
                        formatSriLankaDateTime(
                            leave.updatedAt
                        )
                    }",

                fontSize = 12.sp,

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }
    }
}


/*
 * ==============================================================
 * STATUS BADGE
 * ==============================================================
 */

@Composable
private fun LeaveStatusBadge(
    status: String
) {

    val normalizedStatus =
        status.uppercase()


    val backgroundColor =
        when (normalizedStatus) {

            "APPROVED" ->
                MaterialTheme
                    .colorScheme
                    .primaryContainer

            "REJECTED" ->
                MaterialTheme
                    .colorScheme
                    .errorContainer

            else ->
                MaterialTheme
                    .colorScheme
                    .secondaryContainer
        }


    val textColor =
        when (normalizedStatus) {

            "APPROVED" ->
                MaterialTheme
                    .colorScheme
                    .onPrimaryContainer

            "REJECTED" ->
                MaterialTheme
                    .colorScheme
                    .onErrorContainer

            else ->
                MaterialTheme
                    .colorScheme
                    .onSecondaryContainer
        }


    val icon =
        when (normalizedStatus) {

            "APPROVED" ->
                Icons.Default.CheckCircle

            "REJECTED" ->
                Icons.Default.Close

            else ->
                Icons.Default.Schedule
        }


    Box(

        modifier =
            Modifier
                .background(

                    color =
                        backgroundColor,

                    shape =
                        RoundedCornerShape(20.dp)
                )

                .padding(

                    horizontal = 10.dp,

                    vertical = 6.dp
                )
    ) {

        Row(

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(

                imageVector =
                    icon,

                contentDescription =
                    null,

                modifier =
                    Modifier.size(15.dp),

                tint =
                    textColor
            )

            Spacer(
                modifier =
                    Modifier.size(4.dp)
            )

            Text(

                text =
                    normalizedStatus,

                fontSize = 11.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    textColor
            )
        }
    }
}


/*
 * ==============================================================
 * FORMAT LEAVE DATE
 * ==============================================================
 */

private fun formatLeaveDate(
    date: String
): String {

    return try {

        val inputFormat =
            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            )

        val outputFormat =
            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            )

        val parsedDate =
            inputFormat.parse(date)

        if (parsedDate != null) {

            outputFormat.format(
                parsedDate
            )

        } else {

            date
        }

    } catch (_: Exception) {

        date
    }
}


/*
 * ==============================================================
 * FORMAT SUPABASE TIMESTAMP
 *
 * Converts the timestamp to Sri Lankan time.
 * ==============================================================
 */

private fun formatSriLankaDateTime(
    value: String?
): String {

    if (value.isNullOrBlank()) {
        return "-"
    }

    return try {

        val sriLankaZone =
            ZoneId.of("Asia/Colombo")

        val formatter =
            DateTimeFormatter.ofPattern(
                "dd MMM yyyy, hh:mm a",
                Locale.ENGLISH
            )

        OffsetDateTime
            .parse(value)
            .atZoneSameInstant(
                sriLankaZone
            )
            .format(formatter)

    } catch (_: Exception) {

        "-"
    }
}


/*
 * ==============================================================
 * GET FILE NAME
 * ==============================================================
 */

private fun getFileName(
    context: android.content.Context,
    uri: Uri
): String? {

    var fileName: String? = null

    context
        .contentResolver
        .query(
            uri,
            null,
            null,
            null,
            null
        )
        ?.use { cursor ->

            val nameIndex =
                cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )

            if (
                nameIndex >= 0 &&
                cursor.moveToFirst()
            ) {

                fileName =
                    cursor.getString(
                        nameIndex
                    )
            }
        }

    return fileName
}

