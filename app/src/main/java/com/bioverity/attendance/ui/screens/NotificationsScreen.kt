
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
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
// PROFESSIONAL BLUE COLOUR PALETTE
// ============================================================

private val Navy = Color(0xFF102A43)
private val NavyDark = Color(0xFF0B1F33)

private val PrimaryBlue = Color(0xFF1976D2)
private val SecondaryBlue = Color(0xFF2196F3)
private val LightBlue = Color(0xFFEAF4FC)
private val BlueTint = Color(0xFFD6E9FA)

private val Background = Color(0xFFF4F8FC)
private val SurfaceColor = Color.White

private val TextPrimary = Color(0xFF183B56)
private val TextSecondary = Color(0xFF627D98)

private val DividerColor = Color(0xFFE3EDF5)

// Notification colours

private val SuccessColor = Color(0xFF198754)
private val SuccessBackground = Color(0xFFEAF7F0)

private val WarningColor = Color(0xFFB7791F)
private val WarningBackground = Color(0xFFFFF7E6)

private val LocationColor = Color(0xFF6750A4)
private val LocationBackground = Color(0xFFF1EDFA)

private val SystemColor = Color(0xFF1976D2)
private val SystemBackground = Color(0xFFEAF4FC)

private val ErrorColor = Color(0xFFD32F2F)
private val ErrorBackground = Color(0xFFFFEEEE)


// ============================================================
// DELETE BUTTON COLOURS
// ============================================================

private val DeleteColor = Color(0xFFD32F2F)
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
            .withZone(
                java.time.ZoneId.of("Asia/Colombo")
            )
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

    val notifications by
    viewModel.notifications.collectAsState()

    val isLoading by
    viewModel.isLoading.collectAsState()

    val error by
    viewModel.error.collectAsState()

    val unreadCount = notifications.count {
        !it.isRead
    }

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

                    Column {

                        Text(
                            text = "Notifications",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = NavyDark
                        )

                        Text(
                            text = when {

                                unreadCount > 0 ->
                                    "$unreadCount unread notifications"

                                notifications.isNotEmpty() ->
                                    "You're all caught up"

                                else ->
                                    "Stay updated"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                    }
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryBlue
                        )
                    }
                },

                actions = {

                    if (unreadCount > 0) {

                        Text(
                            text = "Mark all read",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryBlue,
                            modifier = Modifier
                                .clip(
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable {

                                    viewModel.markAllAsRead(
                                        personId
                                    )
                                }
                                .padding(
                                    horizontal = 12.dp,
                                    vertical = 10.dp
                                )
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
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
                    message = error
                        ?: "Unable to load notifications"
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
                        start = 16.dp,
                        end = 16.dp,
                        top = 18.dp,
                        bottom = 30.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)

                ) {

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
                }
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

    val style = notificationStyle(
        notification.type
    )

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    val cardColor = if (notification.isRead) {
        SurfaceColor
    } else {
        Color(0xFFF1F7FE)
    }

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(18.dp),

        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = if (notification.isRead) 1.dp else 2.dp
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),

            verticalAlignment = Alignment.Top

        ) {

            // NOTIFICATION ICON

            NotificationIcon(
                style = style
            )

            Spacer(
                modifier = Modifier.width(13.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                // TITLE AND DELETE ACTION

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Text(
                                text = notification.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (!notification.isRead) {

                                Spacer(
                                    modifier = Modifier.width(7.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryBlue)
                                )
                            }
                        }
                    }

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    // IMPROVED DELETE BUTTON

                    IconButton(

                        onClick = {
                            showDeleteDialog = true
                        },

                        modifier = Modifier
                            .size(40.dp)
                            .clip(
                                RoundedCornerShape(12.dp)
                            )
                            .background(DeleteBackground)

                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.DeleteOutline,

                            contentDescription =
                                "Delete notification",

                            modifier = Modifier.size(21.dp),

                            tint = DeleteColor
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(5.dp)
                )

                // MESSAGE

                Text(
                    text = notification.message,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = TextSecondary
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                // TYPE BADGE AND TIME

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(7.dp)
                            )
                            .background(style.badgeBackground)
                            .padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                    ) {

                        Text(
                            text = style.label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = style.iconColor
                        )
                    }

                    Spacer(
                        modifier = Modifier.width(9.dp)
                    )

                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = TextSecondary
                    )

                    Spacer(
                        modifier = Modifier.width(5.dp)
                    )

                    Text(
                        text = formatSriLankanTime(
                            notification.time
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    // DELETE CONFIRMATION DIALOG

    if (showDeleteDialog) {

        AlertDialog(

            onDismissRequest = {
                showDeleteDialog = false
            },

            icon = {

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(DeleteBackground),
                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = DeleteColor,
                        modifier = Modifier.size(27.dp)
                    )
                }
            },

            title = {

                Text(
                    text = "Delete Notification",
                    color = Navy,
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Text(
                    text = "Are you sure you want to delete this notification? This action cannot be undone.",
                    color = TextSecondary,
                    fontSize = 14.sp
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
// NOTIFICATION STYLE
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

                label = "Reminder"
            )

        NotificationType.CHECK_OUT_REMINDER ->

            NotificationStyle(

                icon = Icons.Default.Schedule,

                iconColor = WarningColor,

                iconBackground = WarningBackground,

                badgeBackground = WarningBackground,

                label = "Reminder"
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
            .clip(
                RoundedCornerShape(15.dp)
            )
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
            modifier = Modifier.size(36.dp),
            strokeWidth = 3.dp,
            color = PrimaryBlue
        )

        Spacer(
            modifier = Modifier.height(17.dp)
        )

        Text(
            text = "Loading notifications...",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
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
                .size(88.dp)
                .clip(CircleShape)
                .background(LightBlue),

            contentAlignment = Alignment.Center

        ) {

            Icon(
                imageVector =
                    Icons.Default.NotificationsNone,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = PrimaryBlue
            )
        }

        Spacer(
            modifier = Modifier.height(22.dp)
        )

        Text(
            text = "You're all caught up",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = "You don't have any new notifications.",
            fontSize = 14.sp,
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
                .size(80.dp)
                .clip(CircleShape)
                .background(ErrorBackground),

            contentAlignment = Alignment.Center

        ) {

            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = ErrorColor
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        Text(
            text = "Unable to load notifications",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Navy
        )

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        Text(
            text = message,
            fontSize = 13.sp,
            color = TextSecondary
        )
    }
}
