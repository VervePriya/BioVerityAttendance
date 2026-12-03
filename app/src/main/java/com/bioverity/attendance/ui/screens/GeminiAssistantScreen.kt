
package com.bioverity.attendance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.bioverity.attendance.data.api.ApiClient
import com.bioverity.attendance.data.model.GeminiRequest
import com.bioverity.attendance.data.model.RefreshTokenRequest
import com.bioverity.attendance.data.session.AppSession
import kotlinx.coroutines.launch
import retrofit2.HttpException

private val AiNavy = Color(0xFF102C63)
private val AiBlue = Color(0xFF2563EB)
private val AiBackground = Color(0xFFF4F7FC)
private val AiText = Color(0xFF172B4D)
private val AiMuted = Color(0xFF718096)
private val AiBorder = Color(0xFFE5EAF2)
private val AiGreen = Color(0xFF16A36A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiAssistantScreen(
    onBack: () -> Unit
) {
    var question by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val answerScrollState = rememberScrollState()
    val pageScrollState = rememberScrollState()

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val suggestions = listOf(
        "Show today's attendance",
        "Monthly attendance summary",
        "Who is absent today?",
        "Employee attendance details"
    )

    Scaffold(
        containerColor = AiBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "BioVerity AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Your intelligent attendance assistant",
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
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI",
                        tint = Color.White,
                        modifier = Modifier.padding(end = 18.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AiNavy
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(pageScrollState)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // AI Welcome Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                AiNavy,
                                AiBlue,
                                Color(0xFF5688E8)
                            )
                        )
                    )
                    .padding(22.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = "AI Assistant",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Text(
                        text = "Hello! How can I help you?",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Ask questions about attendance, employees, leave records and monthly summaries.",
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF72E6B0))
                        )

                        Text(
                            text = "AI Assistant",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Suggested Questions
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Suggested questions",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AiText
                )

                Text(
                    text = "Choose a question or type your own.",
                    fontSize = 13.sp,
                    color = AiMuted
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    suggestions.forEach { suggestion ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                AiBorder
                            ),
                            onClick = {
                                question = suggestion
                                error = ""
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 13.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lightbulb,
                                    contentDescription = null,
                                    tint = AiBlue,
                                    modifier = Modifier.size(19.dp)
                                )

                                Text(
                                    text = suggestion,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AiText,
                                    modifier = Modifier.weight(1f)
                                )

                                Text(
                                    text = "›",
                                    fontSize = 23.sp,
                                    color = AiMuted
                                )
                            }
                        }
                    }
                }
            }

            // Question Input
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ask BioVerity AI",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AiText
                )

                OutlinedTextField(
                    value = question,
                    onValueChange = {
                        question = it
                        error = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            "Type your question here...",
                            color = AiMuted
                        )
                    },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AiBlue,
                        unfocusedBorderColor = AiBorder,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        cursorColor = AiBlue
                    )
                )

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            answer = ""
                            error = ""

                            try {
                                val prompt = question.trim()

                                val accessToken =
                                    AppSession.getAccessToken(context)

                                if (accessToken.isNullOrBlank()) {
                                    error =
                                        "Your login session has expired. Please log in again."
                                    return@launch
                                }

                                // First request with current access token
                                val response = try {
                                    ApiClient.api.askGemini(
                                        authorization = "Bearer $accessToken",
                                        request = GeminiRequest(
                                            prompt = prompt
                                        )
                                    )
                                } catch (e: HttpException) {

                                    if (e.code() != 401) {
                                        throw e
                                    }

                                    // Refresh expired access token
                                    val refreshToken =
                                        AppSession.getRefreshToken(context)

                                    if (refreshToken.isNullOrBlank()) {
                                        error =
                                            "Your login session has expired. Please log in again."
                                        return@launch
                                    }

                                    val refreshResponse = try {
                                        ApiClient.api.refreshAccessToken(
                                            RefreshTokenRequest(refreshToken)
                                        )
                                    } catch (refreshError: Exception) {
                                        error =
                                            "Your login session has expired. Please log in again."
                                        return@launch
                                    }

                                    val newAccessToken =
                                        refreshResponse.accessToken

                                    val newRefreshToken =
                                        refreshResponse.refreshToken

                                    if (
                                        !refreshResponse.success ||
                                        newAccessToken.isNullOrBlank() ||
                                        newRefreshToken.isNullOrBlank()
                                    ) {
                                        error =
                                            "Your login session has expired. Please log in again."
                                        return@launch
                                    }

                                    // Save renewed tokens
                                    AppSession.updateTokens(
                                        context,
                                        newAccessToken,
                                        newRefreshToken
                                    )

                                    // Retry once with the new token
                                    ApiClient.api.askGemini(
                                        authorization = "Bearer $newAccessToken",
                                        request = GeminiRequest(
                                            prompt = prompt
                                        )
                                    )
                                }

                                if (response.success) {
                                    answer =
                                        response.answer ?: "No answer received."
                                } else {
                                    error =
                                        "Unable to generate a response. Please try again."
                                }

                            } catch (e: Exception) {
                                error =
                                    "Unable to connect to AI. Please try again."
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = question.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AiBlue,
                        disabledContainerColor = AiBlue.copy(alpha = 0.4f)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(21.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                        Spacer(Modifier.width(10.dp))

                        Text("Generating response...")
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = null
                        )

                        Spacer(Modifier.width(10.dp))

                        Text(
                            text = "Ask Gemini",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Error Message
            if (error.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF1F1)
                    )
                ) {
                    Text(
                        text = error,
                        color = Color(0xFFCC3333),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Loading Information
            if (isLoading) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = AiBlue,
                            strokeWidth = 2.5.dp
                        )

                        Column {
                            Text(
                                text = "AI is thinking...",
                                fontWeight = FontWeight.Bold,
                                color = AiText
                            )

                            Text(
                                text = "Preparing your response",
                                fontSize = 12.sp,
                                color = AiMuted
                            )
                        }
                    }
                }
            }

            // AI Response
            if (answer.isNotBlank()) {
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
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color(0xFFEAF1FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = AiBlue
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "AI Response",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AiText
                                )

                                Text(
                                    text = "Generated by BioVerity AI",
                                    fontSize = 11.sp,
                                    color = AiMuted
                                )
                            }

                            Surface(
                                color = Color(0xFFE8F7EF),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Ready",
                                    color = AiGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(
                                        horizontal = 11.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }

                        HorizontalDivider(color = AiBorder)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .verticalScroll(answerScrollState)
                        ) {
                            Text(
                                text = answer,
                                fontSize = 14.sp,
                                lineHeight = 23.sp,
                                color = AiText
                            )
                        }
                    }
                }
            }

            // Footer
            Text(
                text = "Powered by BioVerity AI",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                color = AiMuted
            )
        }
    }
}
