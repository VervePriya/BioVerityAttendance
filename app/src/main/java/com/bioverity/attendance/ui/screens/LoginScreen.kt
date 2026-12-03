
package com.bioverity.attendance.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bioverity.attendance.R
import com.bioverity.attendance.ui.screens.login.LoginViewModel

// ============================================================
// PROFESSIONAL CORPORATE BLUE THEME
// ============================================================

private val LoginNavy = Color(0xFF102A43)
private val LoginNavyDark = Color(0xFF0B1F33)
private val LoginBlue = Color(0xFF2563EB)
private val LoginLightBlue = Color(0xFFEEF4FF)

private val LoginBackground = Color(0xFFF3F6FB)
private val LoginText = Color(0xFF172B4D)
private val LoginSecondary = Color(0xFF718096)
private val LoginBorder = Color(0xFFE2E8F0)
private val LoginError = Color(0xFFDC2626)


// ============================================================
// LOGIN SCREEN
// ============================================================

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = viewModel()
) {

    val uiState by viewModel.uiState.collectAsState()

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    // Navigate only after successful authentication.
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            onLoginSuccess()
            viewModel.clearLoginSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(LoginBackground)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // ====================================================
            // HEADER
            // ====================================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                LoginNavyDark,
                                LoginNavy,
                                Color(0xFF2455A5)
                            )
                        )
                    )
                    .padding(
                        horizontal = 26.dp,
                        vertical = 32.dp
                    )
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // LOGO CONTAINER

                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {

                        Image(
                            painter = painterResource(
                                id = R.drawable.logo
                            ),
                            contentDescription = "BioVerity logo",
                            modifier = Modifier
                                .size(70.dp)
                                .padding(5.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(Modifier.height(19.dp))

                    Text(
                        text = "BIOVERITY",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "ATTENDANCE MANAGEMENT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.78f),
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Welcome Back",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Spacer(Modifier.height(7.dp))

                    Text(
                        text = "Sign in to access your employee dashboard",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.82f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ====================================================
            // LOGIN FORM
            // ====================================================

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 22.dp,
                        vertical = 25.dp
                    )
            ) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(23.dp),
                    color = Color.White,
                    shadowElevation = 3.dp
                ) {

                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // FORM HEADING

                        Text(
                            text = "Sign In",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = LoginText
                        )

                        Text(
                            text = "Enter your account credentials to continue.",
                            fontSize = 13.sp,
                            color = LoginSecondary
                        )

                        Spacer(Modifier.height(3.dp))

                        // EMAIL FIELD

                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {

                            Text(
                                text = "Email Address",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LoginText
                            )

                            OutlinedTextField(
                                value = uiState.email,
                                onValueChange = {
                                    viewModel.updateEmail(it)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !uiState.isLoading,
                                placeholder = {
                                    Text(
                                        "Enter your email",
                                        fontSize = 13.sp,
                                        color = LoginSecondary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = "Email",
                                        tint = LoginBlue
                                    )
                                },
                                shape = RoundedCornerShape(13.dp),
                                isError = uiState.errorMessage != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LoginBlue,
                                    unfocusedBorderColor = LoginBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    cursorColor = LoginBlue,
                                    disabledBorderColor = LoginBorder
                                )
                            )
                        }

                        // PASSWORD FIELD

                        Column(
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {

                            Text(
                                text = "Password",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LoginText
                            )

                            OutlinedTextField(
                                value = uiState.password,
                                onValueChange = {
                                    viewModel.updatePassword(it)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !uiState.isLoading,
                                placeholder = {
                                    Text(
                                        "Enter your password",
                                        fontSize = 13.sp,
                                        color = LoginSecondary
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Password",
                                        tint = LoginBlue
                                    )
                                },
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            passwordVisible = !passwordVisible
                                        },
                                        enabled = !uiState.isLoading
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) {
                                                Icons.Default.VisibilityOff
                                            } else {
                                                Icons.Default.Visibility
                                            },
                                            contentDescription = if (passwordVisible) {
                                                "Hide password"
                                            } else {
                                                "Show password"
                                            },
                                            tint = LoginSecondary
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                shape = RoundedCornerShape(13.dp),
                                isError = uiState.errorMessage != null,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = LoginBlue,
                                    unfocusedBorderColor = LoginBorder,
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    cursorColor = LoginBlue,
                                    disabledBorderColor = LoginBorder
                                )
                            )
                        }

                        // ERROR MESSAGE

                        if (uiState.errorMessage != null) {

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(11.dp),
                                color = Color(0xFFFFEEEE)
                            ) {

                                Text(
                                    text = uiState.errorMessage!!,
                                    modifier = Modifier.padding(12.dp),
                                    color = LoginError,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }

                        // FORGOT PASSWORD

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {

                            Text(
                                text = "Forgot Password?",
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .clickable(
                                        enabled = !uiState.isLoading
                                    ) {
                                        onForgotPassword()
                                    }
                                    .padding(5.dp),
                                color = LoginBlue,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // LOGIN BUTTON

                        Button(
                            onClick = {
                                viewModel.login()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LoginBlue,
                                disabledContainerColor = LoginBlue.copy(
                                    alpha = 0.55f
                                )
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 0.dp
                            )
                        ) {

                            if (uiState.isLoading) {

                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )

                                Spacer(Modifier.width(11.dp))

                                Text(
                                    text = "Signing in...",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                            } else {

                                Text(
                                    text = "Sign In",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.width(10.dp))

                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                // SECURITY INFORMATION

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = null,
                        tint = LoginSecondary,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(7.dp))

                    Text(
                        text = "Secure Employee Attendance",
                        fontSize = 12.sp,
                        color = LoginSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "BIOVERITY ATTENDANCE SYSTEM",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 10.sp,
                    color = Color(0xFF9AA7B6),
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))
            }
        }
    }
}
