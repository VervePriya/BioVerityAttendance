
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.bioverity.attendance.data.model.Employee
import com.bioverity.attendance.data.session.AppSession
import com.bioverity.attendance.ui.theme.NavyDark
import com.bioverity.attendance.viewmodel.ProfileViewModel

// ============================================================
// PROFESSIONAL PROFILE COLOURS
// ============================================================

private val ProfileNavy = Color(0xFF102A43)
private val ProfileNavyDark = Color(0xFF091D32)
private val ProfileBlue = Color(0xFF2563EB)
private val ProfileBlueDark = Color(0xFF174A9C)
private val ProfileBlueLight = Color(0xFFEAF2FF)
private val ProfileBackground = Color(0xFFF3F6FC)
private val ProfileText = Color(0xFF18324F)
private val ProfileMuted = Color(0xFF718096)
private val ProfileDivider = Color(0xFFE7EDF5)
private val ProfileLogout = Color(0xFFDC3545)
private val ProfileLogoutDark = Color(0xFFB42332)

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
            .background(ProfileBackground)
    ) {

        // TOP HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 15.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onNavigate(0) }
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = NavyDark
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "My Profile",
                    color = ProfileNavy,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Personal and employment information",
                    color = ProfileMuted,
                    fontSize = 11.sp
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
        modifier = Modifier.fillMaxSize()
    ) {

        // SCROLLABLE PROFILE INFORMATION

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(18.dp))

            ProfileHeaderCard(employee)

            Spacer(modifier = Modifier.height(24.dp))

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
                    value = employee.employeeId ?: "Not available"
                )

                ProfileDivider()

                ProfileInfoRow(
                    icon = Icons.Default.Email,
                    label = "Email Address",
                    value = employee.email ?: "Not available"
                )

                ProfileDivider()

                ProfileInfoRow(
                    icon = Icons.Default.Phone,
                    label = "Phone Number",
                    value = employee.phone ?: "Not available"
                )
            }

            Spacer(modifier = Modifier.height(23.dp))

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
                    value = employee.position ?: "Not available"
                )

                ProfileDivider()

                ProfileInfoRow(
                    icon = Icons.Default.Business,
                    label = "Department",
                    value = employee.department ?: "Not available"
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        // ====================================================
        // FIXED LOGOUT AREA
        // Always visible, even when profile content is scrolled.
        // ====================================================

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 17.dp,
                        vertical = 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = ProfileBlue,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(modifier = Modifier.width(7.dp))

                    Text(
                        text = "Account & Security",
                        color = ProfileText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    Text(
                        text = "LOGOUT",
                        color = ProfileLogout,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Button(
                    onClick = {
                        showLogoutDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileLogout,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 5.dp,
                        pressedElevation = 1.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(11.dp))

                    Text(
                        text = "LOG OUT OF ACCOUNT",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp
                    )
                }

                Text(
                    text = "You will need to sign in again to access your account.",
                    modifier = Modifier.fillMaxWidth(),
                    color = ProfileMuted,
                    fontSize = 10.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }

    // LOGOUT CONFIRMATION

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            icon = {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFE9EB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        tint = ProfileLogout,
                        modifier = Modifier.size(27.dp)
                    )
                }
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
                    text = "Are you sure you want to log out of your BioVerity account?",
                    color = ProfileMuted,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfileLogout
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "Yes, Logout",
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
                        color = ProfileBlue
                    )
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(22.dp)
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
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = ProfileNavy
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF102A43),
                            Color(0xFF174A85),
                            Color(0xFF2563EB)
                        )
                    )
                )
        ) {
            // Subtle decorative background
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 15.dp, end = 18.dp)
                    .size(105.dp)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.10f),
                        CircleShape
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 65.dp, bottom = 10.dp)
                    .size(55.dp)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.08f),
                        CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(19.dp)
            ) {
                Text(
                    text = "EMPLOYEE PROFILE",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(17.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfilePhoto(
                        name = employee.name,
                        imageUrl = employee.imageUrl,
                        size = 88
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = employee.name.ifBlank {
                                "Employee"
                            },
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = employee.position
                                ?: "Employee",
                            color = Color(0xFFDCE9FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (!employee.department.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = employee.department,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!employee.employeeId.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(18.dp))

                    Surface(
                        color = Color.White.copy(alpha = 0.13f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.border(
                            1.dp,
                            Color.White.copy(alpha = 0.18f),
                            RoundedCornerShape(10.dp)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = "EMPLOYEE ID",
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.7.sp
                            )

                            Spacer(modifier = Modifier.width(9.dp))

                            Text(
                                text = employee.employeeId,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFFB9E4FF),
                        modifier = Modifier.size(14.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "BIOVERITY EMPLOYEE",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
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
    imageUrl: String?,
    size: Int = 88
) {
    var imageLoadFailed by remember(imageUrl) {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .size(size.dp)
            .border(
                width = 3.dp,
                color = Color.White,
                shape = CircleShape
            )
            .padding(4.dp)
            .clip(CircleShape)
            .background(ProfileBlueLight),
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
                    .trim()
                    .take(1)
                    .uppercase()
                    .ifBlank { "E" },
                color = ProfileBlueDark,
                fontSize = 29.sp,
                fontWeight = FontWeight.Bold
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
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            color = ProfileNavy,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            color = ProfileMuted,
            fontSize = 12.sp
        )
    }
}

// ============================================================
// INFORMATION CARD
// ============================================================

@Composable
private fun ProfileInformationCard(
    content: @Composable ColumnScope.() -> Unit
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
                .size(45.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(ProfileBlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(21.dp),
                tint = ProfileBlueDark
            )
        }

        Spacer(modifier = Modifier.width(13.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                color = ProfileMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )

            Text(
                text = value,
                color = ProfileText,
                fontSize = 14.sp,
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
            .background(ProfileDivider)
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
            .background(ProfileBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = ProfileBlue,
                strokeWidth = 3.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Loading employee information...",
                color = ProfileMuted,
                fontSize = 13.sp,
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
            .background(ProfileBackground)
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(85.dp)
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
            fontSize = 15.sp,
            color = ProfileText,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { onNavigate(0) },
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ProfileBlue
            )
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Back to Home")
        }
    }
}
