
package com.bioverity.attendance.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bioverity.attendance.data.model.AttendanceRecord
import com.bioverity.attendance.ui.theme.Navy
import com.bioverity.attendance.ui.theme.NavyDark

private val HeaderGradient = Brush.horizontalGradient(
    colors = listOf(
        NavyDark,
        Navy,
        Color(0xFF44358C)
    )
)

@Composable
fun AttendanceStatusCard(
    attendance: AttendanceRecord,
    onMarkAttendance: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient)
                .padding(22.dp)
        ) {

            // Attendance Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Attendance",
                        color = Color.White.copy(alpha = 0.75f),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = attendance.status,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "Attendance",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Attendance Details
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AttendanceTime(
                    title = "Check In",
                    value = attendance.checkIn ?: "--:--"
                )

                AttendanceTime(
                    title = "Check Out",
                    value = attendance.checkOut ?: "--:--"
                )

                AttendanceTime(
                    title = "Hours",
                    value = attendance.workingHours
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Mark Attendance Button
            Button(
                onClick = onMarkAttendance,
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
                    imageVector = Icons.Default.Face,
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Mark Attendance",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun AttendanceTime(
    title: String,
    value: String
) {
    Column {
        Text(
            text = title,
            color = Color.White.copy(alpha = 0.70f),
            style = MaterialTheme.typography.labelSmall
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = value,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
