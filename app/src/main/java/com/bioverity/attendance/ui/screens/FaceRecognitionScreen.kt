@file:Suppress("UnsafeOptInUsageError")

package com.bioverity.attendance.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.os.Handler
import android.os.Looper

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

import androidx.core.content.ContextCompat

import androidx.lifecycle.compose.LocalLifecycleOwner

import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

import com.bioverity.attendance.viewmodel.AttendanceViewModel

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

import org.json.JSONObject

import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.concurrent.Executors


private const val FACE_API_URL =

    "https://bioverity-attendance-api-6ad86f0d.fastapicloud.dev"


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceRecognitionScreen(

    onBack: () -> Unit,

    onFaceDetected: () -> Unit,

    attendanceViewModel: AttendanceViewModel

) {

    // ============================================================
    // ATTENDANCE STATE
    // ============================================================

    val todayAttendance by
    attendanceViewModel.todayAttendance.collectAsState()

    val todayWorkPlan by
    attendanceViewModel.todayWorkPlan.collectAsState()

    val todayCheckoutNote by
    attendanceViewModel.todayCheckoutNote.collectAsState()


    val context =
        LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current


    // ============================================================
    // CAMERA PERMISSION
    // ============================================================

    var hasCameraPermission by remember {

        mutableStateOf(

            ContextCompat.checkSelfPermission(

                context,

                Manifest.permission.CAMERA

            ) == PackageManager.PERMISSION_GRANTED
        )
    }


    // ============================================================
    // FACE STATE
    // ============================================================

    var faceCount by remember {
        mutableIntStateOf(0)
    }

    var statusText by remember {

        mutableStateOf(
            "Position your face inside the camera"
        )
    }

    var resultText by remember {
        mutableStateOf("")
    }

    var isVerifying by remember {
        mutableStateOf(false)
    }

    var latestJpeg by remember {
        mutableStateOf<ByteArray?>(null)
    }


    // ============================================================
    // RECOGNIZED EMPLOYEE DETAILS
    // ============================================================

    var recognizedPersonId by remember {
        mutableStateOf<String?>(null)
    }

    var recognizedPersonName by remember {
        mutableStateOf<String?>(null)
    }

    var recognizedConfidence by remember {
        mutableStateOf(0.0)
    }


    // ============================================================
    // ATTENDANCE ACTION STATE
    // ============================================================

    var attendanceMessage by remember {
        mutableStateOf("")
    }


    // ============================================================
    // CAMERA PERMISSION LAUNCHER
    // ============================================================

    val permissionLauncher =
        rememberLauncherForActivityResult(

            ActivityResultContracts.RequestPermission()

        ) { granted ->

            hasCameraPermission =
                granted

            if (!granted) {

                statusText =
                    "Camera permission is required"
            }
        }


    // ============================================================
    // REQUEST CAMERA PERMISSION
    // ============================================================

    LaunchedEffect(Unit) {

        if (!hasCameraPermission) {

            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }


    // ============================================================
    // CAMERA EXECUTOR
    // ============================================================

    val cameraExecutor =
        remember {

            Executors.newSingleThreadExecutor()
        }


    DisposableEffect(Unit) {

        onDispose {

            cameraExecutor.shutdown()
        }
    }


    // ============================================================
    // FACE VERIFICATION
    // ============================================================

    fun verifyEmployee() {

        if (isVerifying) {
            return
        }

        val jpegBytes =
            latestJpeg

        if (jpegBytes == null) {

            resultText =
                "No camera frame available"

            return
        }

        if (faceCount != 1) {

            resultText =

                when {

                    faceCount == 0 ->
                        "No face detected"

                    faceCount > 1 ->
                        "Please keep only one person in the camera"

                    else ->
                        "Face not ready"
                }

            return
        }

        isVerifying =
            true

        resultText =
            "Verifying..."

        recognizedPersonId =
            null

        recognizedPersonName =
            null

        recognizedConfidence =
            0.0

        attendanceMessage =
            ""


        Thread {

            try {

                val client =
                    OkHttpClient()


                val imageBody =
                    jpegBytes.toRequestBody(
                        "image/jpeg".toMediaType()
                    )


                val multipartBody =
                    MultipartBody.Builder()

                        .setType(
                            MultipartBody.FORM
                        )

                        .addFormDataPart(

                            "image",

                            "face.jpg",

                            imageBody
                        )

                        .build()


                val request =
                    Request.Builder()

                        .url(
                            "${FACE_API_URL.trimEnd('/')}/recognize-face"
                        )

                        .post(
                            multipartBody
                        )

                        .build()


                println(
                    "FACE_API: Sending image to " +
                            "${FACE_API_URL.trimEnd('/')}/recognize-face"
                )


                client
                    .newCall(request)
                    .execute()
                    .use { response ->


                        val responseText =
                            response.body.string()


                        println(
                            "FACE_API: HTTP ${response.code}"
                        )


                        println(
                            "FACE_API: Response = " +
                                    responseText
                        )


                        if (!response.isSuccessful) {

                            throw Exception(

                                "HTTP ${response.code}: " +
                                        responseText
                            )
                        }


                        val json =
                            JSONObject(
                                responseText
                            )


                        val recognized =
                            json.optBoolean(
                                "recognized",
                                false
                            )


                        val reason =
                            json.optString(
                                "reason",
                                "unknown"
                            )


                        // ==================================================
                        // RECOGNIZED
                        // ==================================================

                        if (recognized) {

                            val personId =
                                json.optString(
                                    "person_id",
                                    ""
                                )


                            val name =
                                json.optString(
                                    "name",
                                    "Unknown"
                                )


                            val confidence =
                                json.optDouble(
                                    "confidence",
                                    0.0
                                )


                            Handler(
                                Looper.getMainLooper()
                            ).post {


                                recognizedPersonId =
                                    personId


                                recognizedPersonName =
                                    name


                                recognizedConfidence =
                                    confidence


                                resultText =

                                    "✓ Verified\n\n" +
                                            "Employee: $name\n" +
                                            "Confidence: ${
                                                String.format(
                                                    Locale.US,
                                                    "%.4f",
                                                    confidence
                                                )
                                            }"


                                attendanceMessage =
                                    ""


                                isVerifying =
                                    false


                                onFaceDetected()
                            }
                        }


                        // ==================================================
                        // BELOW THRESHOLD
                        // ==================================================

                        else if (
                            reason ==
                            "below_threshold"
                        ) {

                            val bestMatchName =
                                json.optString(
                                    "best_match_name",
                                    "Unknown"
                                )


                            val bestMatchScore =
                                json.optDouble(

                                    "best_match_score",

                                    json.optDouble(
                                        "confidence",
                                        0.0
                                    )
                                )


                            Handler(
                                Looper.getMainLooper()
                            ).post {


                                resultText =

                                    "⚠ Not verified\n\n" +
                                            "Best match: " +
                                            bestMatchName +
                                            "\n" +
                                            "Similarity: ${
                                                String.format(
                                                    Locale.US,
                                                    "%.4f",
                                                    bestMatchScore
                                                )
                                            }\n\n" +
                                            "Below recognition threshold"


                                recognizedPersonId =
                                    null

                                recognizedPersonName =
                                    null

                                recognizedConfidence =
                                    0.0

                                attendanceMessage =
                                    ""

                                isVerifying =
                                    false
                            }
                        }


                        // ==================================================
                        // OTHER FACE ERRORS
                        // ==================================================

                        else {

                            Handler(
                                Looper.getMainLooper()
                            ).post {


                                resultText =

                                    when (reason) {

                                        "no_face" ->
                                            "No face detected"

                                        "multiple_faces" ->
                                            "Multiple faces detected"

                                        "no_registered_faces" ->
                                            "No registered employees"

                                        "embedding_failed" ->
                                            "Face embedding failed"

                                        "empty_image" ->
                                            "Empty image received"

                                        "invalid_image" ->
                                            "Invalid image received"

                                        else ->
                                            "Face not recognized\n" +
                                                    "Reason: $reason"
                                    }


                                recognizedPersonId =
                                    null

                                recognizedPersonName =
                                    null

                                recognizedConfidence =
                                    0.0

                                attendanceMessage =
                                    ""

                                isVerifying =
                                    false
                            }
                        }
                    }

            } catch (e: Exception) {

                println(
                    "FACE_API ERROR: ${e.message}"
                )


                Handler(
                    Looper.getMainLooper()
                ).post {


                    resultText =
                        "Recognition failed:\n" +
                                "${e.message}"


                    recognizedPersonId =
                        null

                    recognizedPersonName =
                        null

                    recognizedConfidence =
                        0.0

                    attendanceMessage =
                        ""

                    isVerifying =
                        false
                }
            }

        }.start()
    }


    // ============================================================
    // SAVE ATTENDANCE
    // ============================================================

    fun saveAttendance(
        attendanceType: String
    ) {

        val personId =
            recognizedPersonId

        val personName =
            recognizedPersonName


        if (
            personId.isNullOrBlank() ||
            personName.isNullOrBlank()
        ) {

            attendanceMessage =
                "Employee is not verified"

            return
        }


        attendanceMessage =
            "Saving ${
                attendanceType.replace(
                    "_",
                    " "
                )
            }..."


        Thread {

            try {

                val client =
                    OkHttpClient()


                // ========================================================
                // ATTENDANCE REQUEST JSON
                // ========================================================

                val jsonBody =
                    JSONObject().apply {

                        put(
                            "person_id",
                            personId
                        )

                        put(
                            "person_name",
                            personName
                        )

                        put(
                            "attendance_type",
                            attendanceType
                        )


                        // ==================================================
                        // NOTE
                        //
                        // CHECK_IN:
                        //     Today's Work Plan
                        //
                        // CHECK_OUT:
                        //     Today's Work Note
                        // ==================================================

                        val note =
                            if (
                                attendanceType ==
                                "CHECK_IN"
                            ) {

                                todayWorkPlan.trim()

                            } else {

                                todayCheckoutNote.trim()
                            }


                        if (note.isNotBlank()) {

                            put(
                                "note",
                                note
                            )
                        }
                    }


                println(
                    "ATTENDANCE_API: Request = " +
                            jsonBody.toString()
                )


                val requestBody =
                    jsonBody
                        .toString()
                        .toRequestBody(

                            "application/json"
                                .toMediaType()
                        )


                val request =
                    Request.Builder()

                        .url(
                            "$FACE_API_URL/attendance"
                        )

                        .post(
                            requestBody
                        )

                        .build()


                println(
                    "ATTENDANCE_API: Sending " +
                            attendanceType
                )


                client
                    .newCall(request)
                    .execute()
                    .use { response ->


                        val responseText =
                            response.body.string()


                        println(
                            "ATTENDANCE_API: HTTP ${response.code}"
                        )


                        println(
                            "ATTENDANCE_API: Response = " +
                                    responseText
                        )


                        if (!response.isSuccessful) {

                            throw Exception(

                                "HTTP ${response.code}: " +
                                        responseText
                            )
                        }


                        val json =
                            JSONObject(
                                responseText
                            )


                        val success =
                            json.optBoolean(
                                "success",
                                false
                            )


                        val message =
                            json.optString(
                                "message",
                                ""
                            )


                        Handler(
                            Looper.getMainLooper()
                        ).post {


                            if (success) {


                                // ==================================================
                                // UPDATE ATTENDANCE VIEW MODEL
                                // ==================================================

                                attendanceViewModel
                                    .markAttendance()


                                // ==================================================
                                // CLEAR SAVED NOTE
                                // ==================================================

                                if (
                                    attendanceType ==
                                    "CHECK_IN"
                                ) {

                                    attendanceViewModel
                                        .clearTodayWorkPlan()

                                } else {

                                    attendanceViewModel
                                        .clearTodayCheckoutNote()
                                }


                                attendanceMessage =

                                    if (
                                        message.isNotBlank()
                                    ) {

                                        "✓ $message"

                                    } else {

                                        "✓ ${
                                            attendanceType.replace(
                                                "_",
                                                " "
                                            )
                                        } successful"
                                    }


                                // ==================================================
                                // CLEAR RECOGNIZED EMPLOYEE
                                // ==================================================

                                recognizedPersonId =
                                    null

                                recognizedPersonName =
                                    null

                                recognizedConfidence =
                                    0.0

                            } else {


                                val reason =
                                    json.optString(

                                        "reason",

                                        "Unknown error"
                                    )


                                attendanceMessage =

                                    "Attendance failed:\n" +
                                            reason
                            }
                        }
                    }

            } catch (e: Exception) {

                println(
                    "ATTENDANCE_API ERROR: " +
                            e.message
                )


                Handler(
                    Looper.getMainLooper()
                ).post {


                    attendanceMessage =
                        "Attendance failed:\n" +
                                e.message
                }
            }

        }.start()
    }


    // ============================================================
    // CALM, PROFESSIONAL UI
    // ============================================================

    val screenBackground = Color(0xFFF4F7FC)
    val primaryBlue = Color(0xFF2855A6)
    val darkNavy = Color(0xFF18345B)
    val mutedText = Color(0xFF64748B)
    val softBlue = Color(0xFFEAF1FC)

    Scaffold(
        containerColor = screenBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Face Verification",
                            style = MaterialTheme.typography.titleLarge,
                            color = darkNavy
                        )
                        Text(
                            text = "Secure attendance",
                            style = MaterialTheme.typography.labelMedium,
                            color = mutedText
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = darkNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = darkNavy,
                    navigationIconContentColor = darkNavy
                )
            )
        }
    ) { paddingValues ->

        if (!hasCameraPermission) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenBackground)
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Camera access needed",
                            style = MaterialTheme.typography.titleLarge,
                            color = darkNavy
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Allow camera access to verify your identity and record attendance securely.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = mutedText
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryBlue
                            )
                        ) {
                            Text("Allow Camera")
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(screenBackground)
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Ready when you are",
                        style = MaterialTheme.typography.titleMedium,
                        color = darkNavy
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Look at the camera and keep your face within the frame.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText
                    )
                }

                // Camera preview
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(26.dp))
                        .background(darkNavy)
                        .border(
                            width = 1.dp,
                            color = Color(0xFFDCE5F2),
                            shape = RoundedCornerShape(26.dp)
                        )
                ) {
                    AndroidView(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(26.dp)),
                        factory = { ctx ->
                            val previewView = PreviewView(ctx)
                            val cameraProviderFuture =
                                ProcessCameraProvider.getInstance(ctx)

                            cameraProviderFuture.addListener(
                                {
                                    val cameraProvider = cameraProviderFuture.get()

                                    val preview = Preview.Builder()
                                        .build()
                                        .also {
                                            it.surfaceProvider = previewView.surfaceProvider
                                        }

                                    val faceDetector = FaceDetection.getClient(
                                        FaceDetectorOptions.Builder()
                                            .setPerformanceMode(
                                                FaceDetectorOptions.PERFORMANCE_MODE_FAST
                                            )
                                            .setLandmarkMode(
                                                FaceDetectorOptions.LANDMARK_MODE_NONE
                                            )
                                            .setClassificationMode(
                                                FaceDetectorOptions.CLASSIFICATION_MODE_NONE
                                            )
                                            .build()
                                    )

                                    val imageAnalyzer = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(
                                            ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                                        )
                                        .build()

                                    imageAnalyzer.setAnalyzer(cameraExecutor) { imageProxy ->
                                        processCameraFrame(
                                            imageProxy = imageProxy,
                                            faceDetector = faceDetector,
                                            onFaceCount = { faceCount = it },
                                            onJpegAvailable = { latestJpeg = it },
                                            onStatus = { statusText = it }
                                        )
                                    }

                                    try {
                                        cameraProvider.unbindAll()
                                        cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            CameraSelector.DEFAULT_FRONT_CAMERA,
                                            preview,
                                            imageAnalyzer
                                        )
                                    } catch (e: Exception) {
                                        println("CAMERA ERROR: ${e.message}")
                                    }
                                },
                                ContextCompat.getMainExecutor(ctx)
                            )
                            previewView
                        }
                    )

                    // Soft status pill over the camera
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(14.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = statusText,
                            color = darkNavy,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    Text(
                        text = "Position your face in the centre",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp)
                            .background(
                                color = darkNavy.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(50.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        color = Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                // Result and attendance actions
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (resultText.isNotEmpty()) {
                            Text(
                                text = resultText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (recognizedPersonId != null) {
                                    Color(0xFF24734A)
                                } else {
                                    darkNavy
                                }
                            )
                        }

                        if (
                            recognizedPersonId != null &&
                            recognizedPersonName != null
                        ) {
                            Text(
                                text = "Attendance for $recognizedPersonName",
                                style = MaterialTheme.typography.titleMedium,
                                color = darkNavy
                            )

                            when {
                                todayAttendance.checkIn == null -> {
                                    if (todayWorkPlan.isNotBlank()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    softBlue,
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = "Today's Work Plan",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = primaryBlue
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = todayWorkPlan,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = darkNavy
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { saveAttendance("CHECK_IN") },
                                        enabled = attendanceMessage.isEmpty() ||
                                                !attendanceMessage.contains("Saving"),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = primaryBlue
                                        )
                                    ) {
                                        Text(
                                            if (attendanceMessage.contains("Saving")) {
                                                "Please wait..."
                                            } else {
                                                "Confirm Check In"
                                            }
                                        )
                                    }
                                }

                                todayAttendance.checkOut == null -> {
                                    Text(
                                        text = "Checked in at ${todayAttendance.checkIn}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = mutedText
                                    )

                                    OutlinedTextField(
                                        value = todayCheckoutNote,
                                        onValueChange = {
                                            attendanceViewModel.setTodayCheckoutNote(it)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Today's Work Note (Optional)") },
                                        placeholder = {
                                            Text("Add a short note about your completed work")
                                        },
                                        minLines = 2,
                                        maxLines = 4,
                                        shape = RoundedCornerShape(16.dp)
                                    )

                                    OutlinedButton(
                                        onClick = { saveAttendance("CHECK_OUT") },
                                        enabled = attendanceMessage.isEmpty() ||
                                                !attendanceMessage.contains("Saving"),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(16.dp)
                                    ) {
                                        Text(
                                            if (attendanceMessage.contains("Saving")) {
                                                "Please wait..."
                                            } else {
                                                "Confirm Check Out"
                                            },
                                            color = primaryBlue
                                        )
                                    }
                                }

                                else -> {
                                    Text(
                                        text = "Today's attendance is complete",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF24734A)
                                    )
                                    Text(
                                        text = "Check In: ${todayAttendance.checkIn}\n" +
                                                "Check Out: ${todayAttendance.checkOut}\n" +
                                                "Working Hours: ${todayAttendance.workingHours}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = darkNavy
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Identity check",
                                style = MaterialTheme.typography.titleMedium,
                                color = darkNavy
                            )
                            Text(
                                text = "Once one face is detected, you can verify your employee identity.",
                                style = MaterialTheme.typography.bodySmall,
                                color = mutedText
                            )
                            Button(
                                onClick = { verifyEmployee() },
                                enabled = !isVerifying && faceCount == 1,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = primaryBlue
                                )
                            ) {
                                Text(
                                    if (isVerifying) "Verifying..." else "Verify Employee"
                                )
                            }
                        }

                        if (attendanceMessage.isNotEmpty()) {
                            Text(
                                text = attendanceMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (
                                    attendanceMessage.startsWith("✓")
                                ) {
                                    Color(0xFF24734A)
                                } else {
                                    Color(0xFFB54747)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


/* ========================================================================
 * CAMERA FRAME PROCESSING
 * ======================================================================== */

private fun processCameraFrame(

    imageProxy: ImageProxy,

    faceDetector:
    com.google.mlkit.vision.face.FaceDetector,

    onFaceCount: (Int) -> Unit,

    onJpegAvailable:
        (ByteArray) -> Unit,

    onStatus: (String) -> Unit
) {

    val mediaImage =
        imageProxy.image


    if (mediaImage == null) {

        imageProxy.close()

        return
    }


    val rotationDegrees =
        imageProxy.imageInfo.rotationDegrees


    val inputImage =
        InputImage.fromMediaImage(

            mediaImage,

            rotationDegrees
        )


    val jpegBytes =
        imageProxyToJpeg(

            imageProxy,

            rotationDegrees
        )


    if (jpegBytes != null) {

        onJpegAvailable(
            jpegBytes
        )
    }


    faceDetector

        .process(
            inputImage
        )

        .addOnSuccessListener { faces ->


            onFaceCount(
                faces.size
            )


            when {


                faces.isEmpty() ->

                    onStatus(
                        "No face detected"
                    )


                faces.size > 1 ->

                    onStatus(
                        "Multiple faces detected"
                    )


                else ->

                    onStatus(
                        "Face detected - ready to verify"
                    )
            }
        }

        .addOnFailureListener { e ->


            onStatus(

                "Face detection error: " +
                        e.message
            )
        }

        .addOnCompleteListener {


            imageProxy.close()
        }
}


/* ========================================================================
 * YUV -> JPEG
 * ======================================================================== */

private fun imageProxyToJpeg(

    imageProxy: ImageProxy,

    rotationDegrees: Int

): ByteArray? {


    return try {


        if (
            imageProxy.format !=
            ImageFormat.YUV_420_888
        ) {

            return null
        }


        val image =
            imageProxy.image
                ?: return null


        val yBuffer =
            image.planes[0].buffer


        val uBuffer =
            image.planes[1].buffer


        val vBuffer =
            image.planes[2].buffer


        val ySize =
            yBuffer.remaining()


        val uSize =
            uBuffer.remaining()


        val vSize =
            vBuffer.remaining()


        val nv21 =
            ByteArray(
                ySize +
                        uSize +
                        vSize
            )


        yBuffer.get(

            nv21,

            0,

            ySize
        )


        val uBytes =
            ByteArray(uSize)


        val vBytes =
            ByteArray(vSize)


        uBuffer.get(
            uBytes
        )


        vBuffer.get(
            vBytes
        )


        var position =
            ySize


        var i = 0


        while (i < vSize) {


            nv21[position++] =
                vBytes[i]


            if (i < uSize) {

                nv21[position++] =
                    uBytes[i]
            }


            i++
        }


        val yuvImage =
            YuvImage(

                nv21,

                ImageFormat.NV21,

                image.width,

                image.height,

                null
            )


        val outputStream =
            ByteArrayOutputStream()


        yuvImage.compressToJpeg(

            Rect(

                0,

                0,

                image.width,

                image.height
            ),

            90,

            outputStream
        )


        outputStream.toByteArray()


    } catch (e: Exception) {


        println(

            "JPEG conversion error: " +
                    e.message
        )


        null
    }
}