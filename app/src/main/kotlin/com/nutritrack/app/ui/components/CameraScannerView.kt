package com.nutritrack.app.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlipCameraIos
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.NutritionLabelOcrParser
import com.nutritrack.app.ui.screens.SearchTabMode
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.coroutines.resume

@Composable
fun CameraScannerView(
    modifier: Modifier = Modifier,
    mode: SearchTabMode,
    onBarcodeScanned: (String) -> Unit,
    onNutritionLabelScanned: (FoodItem) -> Unit,
    onStatusMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    // Keep updated state references so CameraX / callbacks always see current values
    val currentMode by rememberUpdatedState(mode)
    val currentOnBarcodeScanned by rememberUpdatedState(onBarcodeScanned)
    val currentOnNutritionLabelScanned by rememberUpdatedState(onNutritionLabelScanned)
    val currentOnStatusMessage by rememberUpdatedState(onStatusMessage)

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            currentOnStatusMessage("Camera permission granted!")
        } else {
            currentOnStatusMessage("Camera permission denied. You can still pick photos or enter codes.")
        }
    }

    var torchOn by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var activeCamera by remember { mutableStateOf<Camera?>(null) }
    var activeImageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var isNativeScannerOpen by remember { mutableStateOf(false) }
    var lastScannedCode by remember { mutableStateOf<String?>(null) }
    var lastScannedTimestamp by remember { mutableStateOf(0L) }
    var ocrScanFeedback by remember { mutableStateOf<String?>(null) }

    // Default Android Barcode Scanner via Google Play Services (no camera permission needed)
    fun launchNativeAndroidBarcodeScanner() {
        if (isNativeScannerOpen) return
        isNativeScannerOpen = true
        try {
            val options = GmsBarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
                .enableAutoZoom()
                .build()
            val scanner = GmsBarcodeScanning.getClient(context, options)
            scanner.startScan()
                .addOnSuccessListener { barcode ->
                    isNativeScannerOpen = false
                    val raw = barcode.rawValue?.trim()
                    if (!raw.isNullOrBlank()) {
                        lastScannedCode = raw
                        lastScannedTimestamp = System.currentTimeMillis()
                        currentOnStatusMessage("Scanned barcode: $raw")
                        currentOnBarcodeScanned(raw)
                    } else {
                        currentOnStatusMessage("Barcode detected, but no code value was readable.")
                    }
                }
                .addOnCanceledListener {
                    isNativeScannerOpen = false
                    currentOnStatusMessage("Barcode scan canceled.")
                }
                .addOnFailureListener { exc ->
                    isNativeScannerOpen = false
                    currentOnStatusMessage(
                        "Android scanner unavailable (${exc.localizedMessage ?: "error"}). Try Pick Photo or enter barcode manually."
                    )
                }
        } catch (exc: Exception) {
            isNativeScannerOpen = false
            currentOnStatusMessage(
                "Could not launch Android scanner (${exc.localizedMessage ?: "error"}). Try Pick Photo or manual entry."
            )
        }
    }

    // Auto-launch native Android barcode scanner in BARCODE mode, or request camera permission in OCR_LABEL mode
    LaunchedEffect(mode) {
        if (mode == SearchTabMode.BARCODE) {
            launchNativeAndroidBarcodeScanner()
        } else if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ML Kit Clients for gallery barcode photos and nutrition label OCR
    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }
    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            barcodeScanner.close()
            textRecognizer.close()
        }
    }

    // PreviewView with COMPATIBLE texture mode to prevent black viewport artifacts in Compose
    val previewView = remember {
        PreviewView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    // Bind CameraX ONLY in Nutrition Label mode; unbind in BARCODE mode so Android's native scanner owns the camera
    LaunchedEffect(lifecycleOwner, hasCameraPermission, useFrontCamera, mode) {
        val cameraProvider = withContext(Dispatchers.IO) {
            ProcessCameraProvider.getInstance(context).get()
        }

        if (mode == SearchTabMode.BARCODE || !hasCameraPermission) {
            try {
                cameraProvider.unbindAll()
                activeCamera = null
                activeImageCapture = null
            } catch (_: Exception) {}
            return@LaunchedEffect
        }

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()

        val cameraSelector = if (useFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }

        try {
            cameraProvider.unbindAll()
            val camera = cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
            activeCamera = camera
            activeImageCapture = imageCapture
            try {
                camera.cameraControl.enableTorch(torchOn)
            } catch (_: Exception) {}
        } catch (exc: Exception) {
            exc.printStackTrace()
        }
    }

    // Toggle torch state whenever user taps the torch button
    LaunchedEffect(torchOn, activeCamera) {
        try {
            activeCamera?.cameraControl?.enableTorch(torchOn)
        } catch (_: Exception) {}
    }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(context).get()
                cameraProvider.unbindAll()
            } catch (_: Exception) {}
        }
    }

    // Shared bitmap analyzer used by both the camera shutter button and the gallery picker
    suspend fun analyzeBitmap(bitmap: Bitmap, sourceLabel: String) {
        var handledByAi = false
        if (currentMode != SearchTabMode.BARCODE && com.nutritrack.app.data.GeminiLabelVisionService.isConfigured) {
            currentOnStatusMessage("Reading label with AI Vision...")
            val aiParsed = com.nutritrack.app.data.GeminiLabelVisionService.analyzeNutritionLabel(bitmap)
            if (aiParsed != null) {
                val food = aiParsed.toFoodItem("AI Vision Label")
                lastScannedTimestamp = System.currentTimeMillis()
                ocrScanFeedback = "Detected: ${food.calories} kcal • P:${food.proteinGrams.toInt()}g C:${food.carbsGrams.toInt()}g F:${food.fatGrams.toInt()}g"
                currentOnStatusMessage("AI Vision parsed ${food.name}!")
                currentOnNutritionLabelScanned(food)
                handledByAi = true
            }
        }
        if (!handledByAi) {
            processBitmapWithMlKit(
                bitmap = bitmap,
                mode = currentMode,
                sourceLabel = sourceLabel,
                barcodeScanner = barcodeScanner,
                textRecognizer = textRecognizer,
                onBarcodeFound = { code ->
                    lastScannedTimestamp = System.currentTimeMillis()
                    currentOnStatusMessage("Found barcode: $code")
                    currentOnBarcodeScanned(code)
                },
                onLabelFound = { food ->
                    lastScannedTimestamp = System.currentTimeMillis()
                    ocrScanFeedback = "Detected: ${food.calories} kcal • P:${food.proteinGrams.toInt()}g C:${food.carbsGrams.toInt()}g F:${food.fatGrams.toInt()}g"
                    currentOnStatusMessage("Parsed nutrition facts for ${food.name}!")
                    currentOnNutritionLabelScanned(food)
                },
                onNotFound = { msg ->
                    ocrScanFeedback = msg
                    currentOnStatusMessage(msg)
                }
            )
        }
    }

    // Shutter capture handler for Nutrition Label mode
    fun captureNutritionLabelPhoto() {
        if (isProcessing) return
        val capture = activeImageCapture
        isProcessing = true
        ocrScanFeedback = null
        currentOnStatusMessage("Capturing nutrition label...")

        if (capture == null) {
            val fallbackBitmap = previewView.bitmap
            coroutineScope.launch {
                if (fallbackBitmap != null) {
                    analyzeBitmap(fallbackBitmap, "Camera Photo Label")
                } else {
                    currentOnStatusMessage("Camera not ready yet. Please try again.")
                }
                isProcessing = false
            }
            return
        }

        capture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    val bitmap = try {
                        val raw = imageProxy.toBitmap()
                        val rotation = imageProxy.imageInfo.rotationDegrees
                        if (rotation != 0) {
                            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                            Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                        } else {
                            raw
                        }
                    } catch (_: Exception) {
                        null
                    } finally {
                        imageProxy.close()
                    }

                    coroutineScope.launch(Dispatchers.Main) {
                        if (bitmap != null) {
                            analyzeBitmap(bitmap, "Camera Photo Label")
                        } else {
                            currentOnStatusMessage("Could not decode captured photo. Please try again.")
                        }
                        isProcessing = false
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    coroutineScope.launch(Dispatchers.Main) {
                        val fallbackBitmap = previewView.bitmap
                        if (fallbackBitmap != null) {
                            analyzeBitmap(fallbackBitmap, "Camera Photo Label")
                        } else {
                            currentOnStatusMessage("Capture failed: ${exception.localizedMessage ?: "try again"}")
                        }
                        isProcessing = false
                    }
                }
            }
        )
    }

    // Gallery Photo Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                isProcessing = true
                ocrScanFeedback = null
                currentOnStatusMessage("Analyzing photo...")
                val bitmap = loadBitmapFromUri(context, uri)
                if (bitmap != null) {
                    analyzeBitmap(bitmap, "Gallery Photo Label")
                } else {
                    currentOnStatusMessage("Could not load selected photo.")
                }
                isProcessing = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(if (mode == SearchTabMode.BARCODE) 205.dp else 280.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF10141D))
    ) {
        if (mode == SearchTabMode.BARCODE) {
            // Native Android Barcode Scanner Card (Google Play Services Code Scanner)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = PrimaryFixedMint.copy(alpha = 0.18f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = PrimaryFixedMint,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Android Barcode Scanner",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 15.sp
                )
                Text(
                    text = "Uses Android's built-in Google scanner with auto-zoom & flash.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { launchNativeAndroidBarcodeScanner() },
                        enabled = !isNativeScannerOpen && !isProcessing,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Scan Barcode", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        enabled = !isProcessing,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pick Photo", fontSize = 12.sp)
                    }
                }
            }
            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryFixedMint, modifier = Modifier.size(36.dp))
                }
            }
        } else if (!hasCameraPermission) {
            // Camera Permission Needed State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Live Scanner Camera",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = "Scan barcodes (EAN-13, UPC) or live nutrition facts tables directly from food packages.",
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Enable Camera", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { galleryLauncher.launch("image/*") },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pick Photo", fontSize = 12.sp)
                    }
                }
            }
        } else {
            // Live CameraX Preview
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { previewView }
            )

            // Animated Scanning Reticle: Corner Brackets + Sweeping Laser Scanline + Lock-On Flash
            val laserTransition = androidx.compose.animation.core.rememberInfiniteTransition(label = "laser_scan")
            val laserYFraction by laserTransition.animateFloat(
                initialValue = 0.08f,
                targetValue = 0.92f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(1600, easing = androidx.compose.animation.core.FastOutSlowInEasing),
                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                ),
                label = "laser_y"
            )
            val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
            var justLocked by remember { mutableStateOf(false) }
            LaunchedEffect(lastScannedTimestamp) {
                if (lastScannedTimestamp > 0L) {
                    haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                    justLocked = true
                    delay(450)
                    justLocked = false
                }
            }

            val reticleColor by androidx.compose.animation.animateColorAsState(
                targetValue = when {
                    justLocked -> Color(0xFF22C55E)
                    mode == SearchTabMode.BARCODE -> PrimaryFixedMint
                    else -> SecondaryFixedPeach
                },
                label = "reticle_color"
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(
                    modifier = Modifier.size(width = 256.dp, height = 140.dp)
                ) {
                    val cornerLen = 24.dp.toPx()
                    val strokeW = if (justLocked) 4.dp.toPx() else 3.dp.toPx()
                    val w = size.width
                    val h = size.height

                    // Four crisp viewfinder corner brackets
                    val brackets = listOf(
                        // Top-left
                        Pair(androidx.compose.ui.geometry.Offset(0f, cornerLen), androidx.compose.ui.geometry.Offset(0f, 0f)),
                        Pair(androidx.compose.ui.geometry.Offset(0f, 0f), androidx.compose.ui.geometry.Offset(cornerLen, 0f)),
                        // Top-right
                        Pair(androidx.compose.ui.geometry.Offset(w - cornerLen, 0f), androidx.compose.ui.geometry.Offset(w, 0f)),
                        Pair(androidx.compose.ui.geometry.Offset(w, 0f), androidx.compose.ui.geometry.Offset(w, cornerLen)),
                        // Bottom-left
                        Pair(androidx.compose.ui.geometry.Offset(0f, h - cornerLen), androidx.compose.ui.geometry.Offset(0f, h)),
                        Pair(androidx.compose.ui.geometry.Offset(0f, h), androidx.compose.ui.geometry.Offset(cornerLen, h)),
                        // Bottom-right
                        Pair(androidx.compose.ui.geometry.Offset(w - cornerLen, h), androidx.compose.ui.geometry.Offset(w, h)),
                        Pair(androidx.compose.ui.geometry.Offset(w, h - cornerLen), androidx.compose.ui.geometry.Offset(w, h))
                    )
                    brackets.forEach { (start, end) ->
                        drawLine(
                            color = reticleColor,
                            start = start,
                            end = end,
                            strokeWidth = strokeW,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }

                    // Sweeping glowing laser scanline only in live BARCODE mode
                    if (mode == SearchTabMode.BARCODE) {
                        val ly = h * laserYFraction
                        drawLine(
                            brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, reticleColor.copy(alpha = 0.95f), Color.Transparent)
                            ),
                            start = androidx.compose.ui.geometry.Offset(12.dp.toPx(), ly),
                            end = androidx.compose.ui.geometry.Offset(w - 12.dp.toPx(), ly),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }

                    if (justLocked) {
                        drawRoundRect(
                            color = Color(0xFF22C55E).copy(alpha = 0.18f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx())
                        )
                    }
                }
            }

            // Top Status Bar Inside Camera Viewport
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (mode == SearchTabMode.BARCODE) PrimaryFixedMint else SecondaryFixedPeach)
                        )
                        Text(
                            text = if (mode == SearchTabMode.BARCODE) "Camera Barcode Scanner" else "Nutrition Label Camera",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Controls: Torch, Camera Flip, Gallery Pick with accessible 44dp touch targets
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable {
                                torchOn = !torchOn
                            },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (torchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                contentDescription = "Toggle Flash",
                                tint = if (torchOn) SecondaryFixedPeach else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { useFrontCamera = !useFrontCamera },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FlipCameraIos,
                                contentDescription = "Flip Camera",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { galleryLauncher.launch("image/*") },
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Select from Gallery",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Shutter Button for Nutrition Label mode (tap-to-capture instead of continuous scanning)
            if (mode != SearchTabMode.BARCODE) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ocrScanFeedback?.let { feedback ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.Black.copy(alpha = 0.85f)
                        ) {
                            Text(
                                text = feedback,
                                color = PrimaryFixedMint,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .border(3.dp, Color.White, CircleShape)
                            .clickable(enabled = !isProcessing) {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                captureNutritionLabelPhoto()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isProcessing) Color.White.copy(alpha = 0.5f) else Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Capture Nutrition Label",
                                tint = Color(0xFF10141D),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            } else {
                // Bottom Real-time Feedback Banner in Barcode mode
                ocrScanFeedback?.let { feedback ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp, start = 14.dp, end = 14.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.85f)
                    ) {
                        Text(
                            text = feedback,
                            color = PrimaryFixedMint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (isProcessing) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PrimaryFixedMint, modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
private fun processLiveFrame(
    imageProxy: ImageProxy,
    mode: SearchTabMode,
    isPaused: Boolean,
    lastScannedCode: String?,
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    textRecognizer: com.google.mlkit.vision.text.TextRecognizer,
    onBarcodeFound: (String) -> Unit,
    onNutritionFactsFound: (FoodItem) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage == null || isPaused) {
        imageProxy.close()
        return
    }

    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

    if (mode == SearchTabMode.BARCODE) {
        barcodeScanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                val firstBarcode = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                if (firstBarcode != null) {
                    val raw = firstBarcode.rawValue!!
                    if (raw != lastScannedCode) {
                        onBarcodeFound(raw)
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        textRecognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val text = visionText.text
                if (text.isNotBlank()) {
                    val lower = text.lowercase()
                    if (lower.contains("calories") || lower.contains("nutrition") || lower.contains("nutricional") ||
                        lower.contains("protein") || lower.contains("proteina") || lower.contains("fat") ||
                        lower.contains("energia") || lower.contains("energetico") || lower.contains("energético") ||
                        lower.contains("lipido") || lower.contains("hidratos") || lower.contains("carboidrato") ||
                        lower.contains("gordura") || lower.contains("sal") || lower.contains("sodio") ||
                        lower.contains("sódio") || lower.contains("glucide") || lower.contains("fett") ||
                        lower.contains("brennwert") || lower.contains("quilocalori")
                    ) {
                        val parsed = NutritionLabelOcrParser.parseVisionText(visionText)
                        if (parsed.calories > 0 || parsed.proteinGrams > 0.0 || parsed.carbsGrams > 0.0) {
                            onNutritionFactsFound(parsed.toFoodItem())
                        }
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}

private suspend fun processBitmapWithMlKit(
    bitmap: Bitmap,
    mode: SearchTabMode,
    sourceLabel: String = "Gallery Photo Label",
    barcodeScanner: com.google.mlkit.vision.barcode.BarcodeScanner,
    textRecognizer: com.google.mlkit.vision.text.TextRecognizer,
    onBarcodeFound: (String) -> Unit,
    onLabelFound: (FoodItem) -> Unit,
    onNotFound: (String) -> Unit
) = withContext(Dispatchers.Default) {
    val inputImage = InputImage.fromBitmap(bitmap, 0)
    suspendCancellableCoroutine<Unit> { cont ->
        if (mode == SearchTabMode.BARCODE) {
            barcodeScanner.process(inputImage)
                .addOnSuccessListener { barcodes ->
                    val found = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                    if (found != null) {
                        onBarcodeFound(found.rawValue!!)
                    } else {
                        onNotFound("No barcode detected in selected image.")
                    }
                }
                .addOnFailureListener {
                    onNotFound("Could not scan barcode from image.")
                }
                .addOnCompleteListener {
                    if (cont.isActive) cont.resume(Unit)
                }
        } else {
            textRecognizer.process(inputImage)
                .addOnSuccessListener { visionText ->
                    val text = visionText.text
                    if (text.isNotBlank()) {
                        val parsed = NutritionLabelOcrParser.parseVisionText(visionText)
                        if (parsed.calories > 0 || parsed.proteinGrams > 0.0 || parsed.carbsGrams > 0.0 || parsed.fatGrams > 0.0) {
                            onLabelFound(parsed.toFoodItem(sourceLabel))
                        } else {
                            onNotFound("Could not extract nutrition facts numbers from image.")
                        }
                    } else {
                        onNotFound("No legible text recognized in photo.")
                    }
                }
                .addOnFailureListener {
                    onNotFound("Text recognition failed on image.")
                }
                .addOnCompleteListener {
                    if (cont.isActive) cont.resume(Unit)
                }
        }
    }
}

@Suppress("DEPRECATION")
private fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (_: Exception) {
        null
    }
}
