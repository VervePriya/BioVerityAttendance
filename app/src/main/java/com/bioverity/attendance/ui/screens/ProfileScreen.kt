
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.bioverity.attendance.data.model.Employee
import com.bioverity.attendance.data.session.AppSession
import com.bioverity.attendance.viewmodel.ProfileViewModel

// ============================================================
// PROFILE COLOUR PALETTE
// ============================================================

private val ProfileNavy = Color(0xFF102A43)
private val ProfileNavyDark = Color(0xFF0B1F33)
private val ProfileBlue = Color(0xFF2196F3)
private val ProfileBlueStrong = Color(0xFF1976D2)
private val ProfileBlueDark = Color(0xFF0D47A1)
private val ProfileBlueTint = Color(0xFFEAF4FC)
private val ProfileBlueLight = Color(0xFFD6E9FA)
private val ProfileTextDark = Color(0xFF183B56)
private val ProfileTextMuted = Color(0xFF627D98)
private val ProfileDividerColor = Color(0xFFE3EDF5)
private val ProfileLogout = Color(0xFF1976D2)

// ============================================================
// PROFILE SCREEN
// ============================================================

@Composable
fun ProfileScreen(
    personId: String?,
    onNavigate: (Int) -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {

    val context = androidx.compose.ui.platform.LocalContext.current

    val sessionPersonId = AppSession.getPersonId(context)
    val actualPersonId = personId ?: sessionPersonId

    LaunchedEffect(actualPersonId) {
        if (!actualPersonId.isNullOrBlank()) {
            viewModel.loadEmployee(actualPersonId)
        }
    }

    val employee = viewModel.employee

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBlueTint)
    ) {

        // TOP BAR

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            IconButton(
                onClick = { onNavigate(0) }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ProfileBlueStrong
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Column {

                Text(
                    text = "Profile",
                    color = ProfileNavy,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Employee information",
                    color = ProfileTextMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // LOADING STATE

        if (viewModel.isLoading && employee == null) {

            ProfileLoadingState()
            return@Column
        }

        // ERROR STATE

        if (viewModel.errorMessage != null && employee == null) {

            EmptyProfileState(
                message = viewModel.errorMessage
                    ?: "Unable to load employee information",
                onNavigate = onNavigate
            )

            return@Column
        }

        // NO DATA STATE

        if (employee == null) {

            EmptyProfileState(
                message = "Employee information not found",
                onNavigate = onNavigate
            )

            return@Column
        }

        // PROFILE DETAILS

        ProfileContent(
            employee = employee,
            onLogout = onLogout
        )
    }
}

// ============================================================
// PROFILE CONTENT
// ============================================================

@Composable
private fun ProfileContent(
    employee: Employee,
    onLogout: () -> Unit
) {

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(18.dp))

        // PROFILE HEADER

        ProfileHeaderCard(
            employee = employee
        )

        Spacer(modifier = Modifier.height(26.dp))

        // PERSONAL INFORMATION

        ProfileSectionTitle(
            title = "Personal Information",
            subtitle = "Your personal contact details"
        )

        Spacer(modifier = Modifier.height(12.dp))

        ProfileInformationCard {

            ProfileInfoRow(
                icon = Icons.Default.Person,
                label = "Employee ID",
                value = employee.employeeId
                    ?: "Not available"
            )

            ProfileDivider()

            ProfileInfoRow(
                icon = Icons.Default.Email,
                label = "Email Address",
                value = employee.email
                    ?: "Not available"
            )

            ProfileDivider()

            ProfileInfoRow(
                icon = Icons.Default.Phone,
                label = "Phone Number",
                value = employee.phone
                    ?: "Not available"
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // WORK INFORMATION

        ProfileSectionTitle(
            title = "Work Information",
            subtitle = "Your employment details"
        )

        Spacer(modifier = Modifier.height(12.dp))

        ProfileInformationCard {

            ProfileInfoRow(
                icon = Icons.Default.Work,
                label = "Position",
                value = employee.position
                    ?: "Not available"
            )

            ProfileDivider()

            ProfileInfoRow(
                icon = Icons.Default.Business,
                label = "Department",
                value = employee.department
                    ?: "Not available"
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // LOGOUT BUTTON

        Button(
            onClick = {
                showLogoutDialog = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ProfileLogout,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 2.dp
            )
        ) {

            Icon(
                imageVector = Icons.Default.Logout,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = "Logout",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // LOGOUT CONFIRMATION DIALOG

    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {

                Text(
                    text = "Confirm Logout",
                    color = ProfileNavy,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {

                Text(
                    text = "Are you sure you want to log out of your account?",
                    color = ProfileTextMuted
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {

                    Text(
                        text = "Logout",
                        color = ProfileLogout,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {

                    Text(
                        text = "Cancel",
                        color = ProfileBlueStrong
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(20.dp)
        )
    }
}

// ============================================================
// PROFILE HEADER CARD
// ============================================================

@Composable
private fun ProfileHeaderCard(
    employee: Employee
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = ProfileNavy
        )
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ProfileNavyDark,
                            ProfileNavy,
                            ProfileBlueDark,
                            ProfileBlueStrong
                        )
                    )
                )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 28.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                ProfilePhoto(
                    name = employee.name,
                    imageUrl = employee.imageUrl
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = employee.name,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = employee.position ?: "Employee",
                    color = Color(0xFFD6E9FA),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )

                if (!employee.employeeId.isNullOrBlank()) {

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = RoundedCornerShape(50.dp)
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 9.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = employee.employeeId,
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// PROFILE PHOTO
// ============================================================

@Composable
private fun ProfilePhoto(
    name: String,
    imageUrl: String?
) {

    Box(
        modifier = Modifier
            .size(122.dp)
            .border(
                width = 3.dp,
                color = Color.White.copy(alpha = 0.85f),
                shape = CircleShape
            )
            .padding(5.dp)
            .clip(CircleShape)
            .background(ProfileBlueLight),
        contentAlignment = Alignment.Center
    ) {

        if (!imageUrl.isNullOrBlank()) {

            AsyncImage(
                model = imageUrl,
                contentDescription = "$name profile photo",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )

        } else {

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "$name profile photo",
                modifier = Modifier.size(62.dp),
                tint = ProfileBlueDark
            )
        }
    }
}

// ============================================================
// SECTION TITLE
// ============================================================

@Composable
private fun ProfileSectionTitle(
    title: String,
    subtitle: String
) {

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Text(
            text = title,
            color = ProfileNavy,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            text = subtitle,
            color = ProfileTextMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// ============================================================
// INFORMATION CARD
// ============================================================

@Composable
private fun ProfileInformationCard(
    content: @Composable
    androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 5.dp
            ),
            content = content
        )
    }
}

// ============================================================
// INFORMATION ROW
// ============================================================

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(ProfileBlueTint),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = ProfileBlueStrong
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = label,
                color = ProfileTextMuted,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                color = ProfileTextDark,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================
// DIVIDER
// ============================================================

@Composable
private fun ProfileDivider() {

    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(ProfileDividerColor)
    )
}

// ============================================================
// LOADING STATE
// ============================================================

@Composable
private fun ProfileLoadingState() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBlueTint),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            CircularProgressIndicator(
                color = ProfileBlueStrong,
                strokeWidth = 3.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Loading employee information...",
                color = ProfileTextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// ============================================================
// EMPTY / ERROR STATE
// ============================================================

@Composable
private fun EmptyProfileState(
    message: String,
    onNavigate: (Int) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfileBlueTint)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Box(
            modifier = Modifier
                .size(84.dp)
                .clip(CircleShape)
                .background(ProfileBlueLight),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(42.dp),
                tint = ProfileBlueDark
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = ProfileTextDark,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            onClick = { onNavigate(0) },
            shape = RoundedCornerShape(14.dp),
            color = ProfileBlueStrong
        ) {

            Row(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Back to Home",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
