package com.bioverity.attendance.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bioverity.attendance.data.model.LeaveApplication
import com.bioverity.attendance.viewmodel.LeaveViewModel
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val PageBackground = Color(0xFFF4F7FC)
private val BrandBlue = Color(0xFF2563EB)
private val DeepBlue = Color(0xFF173B70)
private val TextPrimary = Color(0xFF172B4D)
private val TextSecondary = Color(0xFF718096)
private val SoftBlue = Color(0xFFEAF1FF)
private val SoftGreen = Color(0xFFE8F6EF)
private val GreenText = Color(0xFF16804A)
private val SoftRed = Color(0xFFFFEEEE)
private val RedText = Color(0xFFB93838)
private val SoftAmber = Color(0xFFFFF5DF)
private val AmberText = Color(0xFF9A6700)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveApprovalScreen(
    viewModel: LeaveViewModel,
    onBack: () -> Unit
) {
    val leaves by viewModel.allLeaveApplications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isProcessing by viewModel.isProcessingApproval.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadAllLeaveApplications()
    }

    val pendingLeaves = leaves.count {
        it.status.equals("PENDING", ignoreCase = true)
    }
    val reviewedLeaves = leaves.size - pendingLeaves
    val sortedLeaves = leaves.sortedBy {
        if (it.status.equals("PENDING", ignoreCase = true)) 0 else 1
    }

    Scaffold(
        containerColor = PageBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Leave Management",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Review and manage employee requests",
                            color = TextSecondary,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = DeepBlue
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.refreshAllLeaves() },
                        enabled = !isLoading
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh leave requests",
                            tint = BrandBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(PageBackground),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = 18.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LeaveOverviewCard(
                    total = leaves.size,
                    pending = pendingLeaves,
                    reviewed = reviewedLeaves
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    MessageCard(
                        message = errorMessage.orEmpty(),
                        isError = true
                    )
                }
            }

            if (!successMessage.isNullOrBlank()) {
                item {
                    MessageCard(
                        message = successMessage.orEmpty(),
                        isError = false
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Employee Requests",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (leaves.isEmpty()) {
                                "No applications to display"
                            } else {
                                "${leaves.size} application(s) received"
                            },
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (isLoading && leaves.isNotEmpty()) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .width(20.dp)
                                .height(20.dp),
                            color = BrandBlue,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            when {
                isLoading && leaves.isEmpty() -> {
                    item {
                        LoadingLeaveState()
                    }
                }

                leaves.isEmpty() -> {
                    item {
                        EmptyLeaveState()
                    }
                }

                else -> {
                    items(
                        items = sortedLeaves,
                        key = { it.id }
                    ) { leave ->
                        LeaveApprovalCard(
                            leave = leave,
                            isProcessing = isProcessing,
                            onApprove = { viewModel.approveLeave(leave.id) },
                            onReject = { viewModel.rejectLeave(leave.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaveOverviewCard(
    total: Int,
    pending: Int,
    reviewed: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DeepBlue),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Request overview",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "A clear view of employee leave applications",
                    color = Color.White.copy(alpha = 0.76f),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    value = total.toString(),
                    label = "Total",
                    background = Color.White.copy(alpha = 0.12f)
                )
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    value = pending.toString(),
                    label = "Pending",
                    background = Color(0xFF365A91)
                )
                OverviewMetric(
                    modifier = Modifier.weight(1f),
                    value = reviewed.toString(),
                    label = "Reviewed",
                    background = Color(0xFF2F6380)
                )
            }
        }
    }
}

@Composable
private fun OverviewMetric(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    background: Color
) {
    Surface(
        modifier = modifier,
        color = background,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 13.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun LeaveApprovalCard(
    leave: LeaveApplication,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val isPending = leave.status.equals("PENDING", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Leave application",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Employee ID: ${leave.personId}",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                StatusBadge(status = leave.status)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PageBackground,
                shape = RoundedCornerShape(15.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailRow(
                        label = "Leave date",
                        value = leave.leaveDate
                    )
                    DetailRow(
                        label = "Reason",
                        value = leave.reason
                    )
                    DetailRow(
                        label = "Submitted",
                        value = formatSriLankaDateTime(leave.createdAt)
                    )
                    DetailRow(
                        label = "Last updated",
                        value = formatSriLankaDateTime(leave.updatedAt)
                    )
                }
            }

            if (!leave.attachmentUrl.isNullOrBlank()) {
                Surface(
                    color = SoftBlue,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Attachment included",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),
                        color = BrandBlue,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (isPending) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = RedText
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("Reject", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onApprove,
                        enabled = !isProcessing,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(7.dp))
                        Text("Approve", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: String) {
    val normalized = status.uppercase(Locale.ENGLISH)
    val (container, content) = when (normalized) {
        "APPROVED" -> SoftGreen to GreenText
        "REJECTED" -> SoftRed to RedText
        "PENDING" -> SoftAmber to AmberText
        else -> SoftBlue to BrandBlue
    }

    Surface(
        color = container,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = normalized,
            modifier = Modifier.padding(
                horizontal = 11.dp,
                vertical = 6.dp
            ),
            color = content,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            color = TextSecondary,
            fontWeight = FontWeight.Medium,
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = value.ifBlank { "-" },
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun MessageCard(
    message: String,
    isError: Boolean
) {
    val background = if (isError) SoftRed else SoftGreen
    val foreground = if (isError) RedText else GreenText

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = background,
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(14.dp),
            color = foreground,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun LoadingLeaveState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            color = BrandBlue,
            strokeWidth = 3.dp
        )
        Text(
            text = "Loading leave requests...",
            color = TextSecondary,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun EmptyLeaveState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = SoftBlue,
                shape = RoundedCornerShape(18.dp)
            ) {
                Text(
                    text = "—",
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 9.dp
                    ),
                    color = BrandBlue,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            Text(
                text = "No leave requests yet",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "New employee applications will appear here when submitted.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun formatSriLankaDateTime(value: String?): String {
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
