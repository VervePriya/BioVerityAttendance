
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bioverity.attendance.viewmodel.NotificationViewModel

// ============================================================
// PROFESSIONAL CORPORATE BLUE THEME
// ============================================================

private val Navy = Color(0xFF102A43)
private val NavyDark = Color(0xFF0B1F33)
private val PrimaryBlue = Color(0xFF2563EB)
private val LightBlue = Color(0xFFEEF4FF)

private val Background = Color(0xFFF4F7FB)
private val SurfaceColor = Color.White

private val TextPrimary = Color(0xFF172B4D)
private val TextSecondary = Color(0xFF718096)

private val DividerColor = Color(0xFFE8EDF4)

private val SuccessColor = Color(0xFF16865B)
private val SuccessBackground = Color(0xFFEAF7F0)

private val WarningColor = Color(0xFFB7791F)
private val WarningBackground = Color(0xFFFFF6E5)

private val LocationColor = Color(0xFF7053B5)
private val LocationBackground = Color(0xFFF1EDFA)

private val SystemColor = Color(0xFF2563EB)
private val SystemBackground = Color(0xFFEEF4FF)

private val ErrorColor = Color(0xFFD64545)
private val ErrorBackground = Color(0xFFFFEEEE)

private val DeleteColor = Color(0xFFD64545)
private val DeleteBackground = Color(0xFFFFEEEE)


// ============================================================
// NOTIFICATION MODEL
// ============================================================

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val time: String,
    val isRead: Boolean
)

enum class NotificationType {
    ATTENDANCE_SUCCESS,
    CHECK_IN_REMINDER,
    CHECK_OUT_REMINDER,
    LOCATION_VERIFICATION_FAILED,
    SYSTEM_NOTIFICATION
}


// ============================================================
// SRI LANKAN TIME FORMAT
// ============================================================

private fun formatSriLankanTime(time: String): String {
    return try {
        val instant = java.time.Instant.parse(time)

        java.time.format.DateTimeFormatter
            .ofPattern("hh.mma", java.util.Locale.ENGLISH)
            .withZone(java.time.ZoneId.of("Asia/Colombo"))
            .format(instant)
            .lowercase()

    } catch (e: Exception) {
        time
    }
}


// ============================================================
// NOTIFICATIONS SCREEN
// ============================================================

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    personId: String,
    viewModel: NotificationViewModel,
    onBack: () -> Unit
) {

    val notifications by viewModel.notifications.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    val unreadCount = notifications.count { !it.isRead }

    LaunchedEffect(personId) {
        if (personId.isNotBlank()) {
            viewModel.loadNotifications(personId)
        }
    }

    Scaffold(
        containerColor = Background,

        topBar = {
            TopAppBar(
                title = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "Notifications",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = when {
                                unreadCount > 0 ->
                                    "$unreadCount unread notifications"

                                notifications.isNotEmpty() ->
                                    "You're all caught up"

                                else ->
                                    "Stay updated with your activity"
                            },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                },

                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },

                actions = {
                    if (unreadCount > 0) {
                        Text(
                            text = "Mark all read",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    viewModel.markAllAsRead(personId)
                                }
                                .padding(
                                    horizontal = 11.dp,
                                    vertical = 10.dp
                                )
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyDark
                )
            )
        }
    ) { paddingValues ->

        when {

            isLoading -> {
                NotificationLoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            error != null && notifications.isEmpty() -> {
                NotificationErrorState(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    message = error ?: "Unable to load notifications"
                )
            }

            notifications.isEmpty() -> {
                EmptyNotifications(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                )
            }

            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),

                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 18.dp
                    ),

                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // SUMMARY HEADER

                    item {
                        NotificationSummary(
                            totalCount = notifications.size,
                            unreadCount = unreadCount
                        )
                    }

                    item {
                        Text(
                            text = "Recent activity",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.padding(
                                top = 7.dp,
                                bottom = 2.dp
                            )
                        )
                    }

                    items(
                        items = notifications,
                        key = { it.id }
                    ) { notification ->

                        NotificationCard(
                            notification = notification,

                            onClick = {
                                if (!notification.isRead) {
                                    viewModel.markAsRead(
                                        notification.id,
                                        personId
                                    )
                                }
                            },

                            onDelete = {
                                viewModel.deleteNotification(
                                    notification.id
                                )
                            }
                        )
                    }

                    item {
                        Text(
                            text = "BioVerity Attendance",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}


// ============================================================
// NOTIFICATION SUMMARY
// ============================================================

@Composable
private fun NotificationSummary(
    totalCount: Int,
    unreadCount: Int
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(19.dp),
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
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(49.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(LightBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsNone,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Your notifications",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Text(
                    text = "$totalCount total notifications",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = unreadCount.toString(),
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (unreadCount > 0) PrimaryBlue else SuccessColor
                )

                Text(
                    text = "UNREAD",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 0.7.sp
                )
            }
        }
    }
}


// ============================================================
// NOTIFICATION CARD
// ============================================================

@Composable
private fun NotificationCard(
    notification: AppNotification,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {

    val style = notificationStyle(notification.type)

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            }
            .then(
                if (!notification.isRead) {
                    Modifier.border(
                        width = 1.dp,
                        color = Color(0xFFD5E5FF),
                        shape = RoundedCornerShape(17.dp)
                    )
                } else {
                    Modifier
                }
            ),

        shape = RoundedCornerShape(17.dp),

        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) {
                SurfaceColor
            } else {
                Color(0xFFF8FAFF)
            }
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = if (notification.isRead) 1.dp else 2.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {

            NotificationIcon(style)

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                // TITLE AND UNREAD INDICATOR

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = notification.title,
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!notification.isRead) {
                        Spacer(Modifier.width(7.dp))

                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(PrimaryBlue)
                        )
                    }

                    Spacer(Modifier.width(5.dp))

                    IconButton(
                        onClick = {
                            showDeleteDialog = true
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DeleteBackground)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete notification",
                            tint = DeleteColor,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                // MESSAGE

                Text(
                    text = notification.message,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = TextSecondary
                )

                HorizontalDivider(
                    color = DividerColor,
                    thickness = 0.7.dp
                )

                // TYPE AND TIME

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(style.badgeBackground)
                            .padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                    ) {
                        Text(
                            text = style.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = style.iconColor
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = TextSecondary
                    )

                    Spacer(Modifier.width(5.dp))

                    Text(
                        text = formatSriLankanTime(notification.time),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    // DELETE CONFIRMATION

    if (showDeleteDialog) {

        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
            },

            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(DeleteBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = DeleteColor,
                        modifier = Modifier.size(27.dp)
                    )
                }
            },

            title = {
                Text(
                    text = "Delete notification?",
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },

            text = {
                Text(
                    text = "Are you sure you want to delete this notification? This action cannot be undone.",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete()
                    }
                ) {
                    Text(
                        text = "Delete",
                        color = DeleteColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                    }
                ) {
                    Text(
                        text = "Cancel",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },

            containerColor = Color.White,
            shape = RoundedCornerShape(22.dp)
        )
    }
}


// ============================================================
// NOTIFICATION STYLE MODEL
// ============================================================

private data class NotificationStyle(
    val icon: ImageVector,
    val iconColor: Color,
    val iconBackground: Color,
    val badgeBackground: Color,
    val label: String
)


// ============================================================
// NOTIFICATION TYPE STYLES
// ============================================================

private fun notificationStyle(
    type: NotificationType
): NotificationStyle {

    return when (type) {

        NotificationType.ATTENDANCE_SUCCESS ->
            NotificationStyle(
                icon = Icons.Default.CheckCircle,
                iconColor = SuccessColor,
                iconBackground = SuccessBackground,
                badgeBackground = SuccessBackground,
                label = "Attendance"
            )

        NotificationType.CHECK_IN_REMINDER ->
            NotificationStyle(
                icon = Icons.Default.NotificationsNone,
                iconColor = WarningColor,
                iconBackground = WarningBackground,
                badgeBackground = WarningBackground,
                label = "Check-in reminder"
            )

        NotificationType.CHECK_OUT_REMINDER ->
            NotificationStyle(
                icon = Icons.Default.Schedule,
                iconColor = WarningColor,
                iconBackground = WarningBackground,
                badgeBackground = WarningBackground,
                label = "Check-out reminder"
            )

        NotificationType.LOCATION_VERIFICATION_FAILED ->
            NotificationStyle(
                icon = Icons.Default.LocationOn,
                iconColor = LocationColor,
                iconBackground = LocationBackground,
                badgeBackground = LocationBackground,
                label = "Location"
            )

        NotificationType.SYSTEM_NOTIFICATION ->
            NotificationStyle(
                icon = Icons.Default.SystemUpdate,
                iconColor = SystemColor,
                iconBackground = SystemBackground,
                badgeBackground = SystemBackground,
                label = "System"
            )
    }
}


// ============================================================
// NOTIFICATION ICON
// ============================================================

@Composable
private fun NotificationIcon(
    style: NotificationStyle
) {

    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(style.iconBackground),
        contentAlignment = Alignment.Center
    ) {

        Icon(
            imageVector = style.icon,
            contentDescription = null,
            modifier = Modifier.size(23.dp),
            tint = style.iconColor
        )
    }
}


// ============================================================
// LOADING STATE
// ============================================================

@Composable
private fun NotificationLoadingState(
    modifier: Modifier
) {

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        CircularProgressIndicator(
            modifier = Modifier.size(38.dp),
            strokeWidth = 3.dp,
            color = PrimaryBlue
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Loading notifications",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = "Please wait while we fetch your updates.",
            fontSize = 12.sp,
            color = TextSecondary
        )
    }
}


// ============================================================
// EMPTY NOTIFICATIONS STATE
// ============================================================

@Composable
private fun EmptyNotifications(
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .background(LightBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.NotificationsNone,
                contentDescription = null,
                modifier = Modifier.size(43.dp),
                tint = PrimaryBlue
            )
        }

        Spacer(Modifier.height(22.dp))

        Text(
            text = "You're all caught up!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "You don't have any notifications right now.",
            fontSize = 13.sp,
            color = TextSecondary
        )
    }
}


// ============================================================
// ERROR STATE
// ============================================================

@Composable
private fun NotificationErrorState(
    modifier: Modifier,
    message: String
) {

    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(ErrorBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = ErrorColor
            )
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Unable to load notifications",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(Modifier.height(9.dp))

        Text(
            text = message,
            fontSize = 13.sp,
            color = TextSecondary,
            lineHeight = 20.sp
        )
    }
}
