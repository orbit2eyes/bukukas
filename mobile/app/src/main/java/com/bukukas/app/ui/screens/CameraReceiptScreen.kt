package com.bukukas.app.ui.screens

import android.Manifest
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

data class ScanResult(
    val rawText: String,
    val lines: List<String>,
    val amounts: List<Double>,
    val likelyAmount: Double? = null
)

// OCR — posts result to main thread
private fun runOcr(bitmap: Bitmap, onResult: (ScanResult) -> Unit) {
    val image = InputImage.fromBitmap(bitmap, 0)
    val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    recognizer.process(image)
        .addOnSuccessListener { visionText ->
            val lines = visionText.textBlocks.flatMap { it.lines }.map { it.text }
            val amounts = mutableListOf<Double>()
            lines.forEach { line ->
                Regex("""Rp?\s*([\d,]+(?:\.\d{2})?)""", RegexOption.IGNORE_CASE).find(line)?.let {
                    it.groupValues[1].replace(",", "").toDoubleOrNull()?.let { d -> amounts.add(d) }
                }
            }
            Handler(Looper.getMainLooper()).post {
                onResult(ScanResult(visionText.text, lines, amounts,
                    if (amounts.isNotEmpty()) amounts.maxOrNull() else null))
            }
        }
        .addOnFailureListener {
            Handler(Looper.getMainLooper()).post {
                onResult(ScanResult("OCR: ${it.message}", emptyList(), emptyList()))
            }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraReceiptScreen(
    onResult: (ScanResult) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    val processing = remember { AtomicBoolean(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    var cameraReady by remember { mutableStateOf(false) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var denied by remember { mutableStateOf(false) }
    var showResult by remember { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    var scanResult by remember { mutableStateOf<ScanResult?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> denied = !granted }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            if (processing.compareAndSet(false, true)) {
                mainHandler.post { scanning = true }
                cameraExecutor.execute {
                    try {
                        val bitmap = context.contentResolver.openInputStream(it)?.use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                        if (bitmap != null) {
                            runOcr(bitmap) { result ->
                                scanResult = result; showResult = true; scanning = false; processing.set(false)
                            }
                        } else {
                            mainHandler.post { errorMsg = "Could not load image"; scanning = false; processing.set(false) }
                        }
                    } catch (e: Exception) {
                        mainHandler.post { errorMsg = e.message; scanning = false; processing.set(false) }
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) { permissionLauncher.launch(Manifest.permission.CAMERA) }

    fun capturePhoto(capture: ImageCapture) {
        if (!processing.compareAndSet(false, true)) return
        val photoFile = File(context.cacheDir, "receipt_${System.currentTimeMillis()}.jpg")
        val opts = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        capture.takePicture(opts, cameraExecutor, object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                mainHandler.post { scanning = true }
                cameraExecutor.execute {
                    try {
                        val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                        if (bitmap != null) {
                            runOcr(bitmap) { result ->
                                scanResult = result; showResult = true; scanning = false; processing.set(false)
                            }
                        } else {
                            mainHandler.post { errorMsg = "Bad image"; scanning = false; processing.set(false) }
                        }
                    } catch (e: Exception) {
                        mainHandler.post { errorMsg = e.message; scanning = false; processing.set(false) }
                    }
                }
            }
            override fun onError(e: ImageCaptureException) {
                mainHandler.post { errorMsg = e.message; processing.set(false) }
            }
        })
    }

    // ─── UI ───
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Scan Receipt") },
            navigationIcon = { TextButton(onClick = { cameraExecutor.shutdown(); onCancel() }) { Text("Back") } },
            actions = {
                if (showResult && scanResult != null) {
                    TextButton(onClick = { cameraExecutor.shutdown(); onResult(scanResult!!) }) { Text("Use") }
                }
            }
        )
    }) { pad ->
        Box(modifier = Modifier.fillMaxSize().padding(pad)) {
            when {
                denied || errorMsg != null -> {
                    Column(Modifier.align(Alignment.Center).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        if (denied) Text("Camera permission denied", style = MaterialTheme.typography.titleSmall)
                        if (errorMsg != null) {
                            Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(onClick = { errorMsg = null; processing.set(false) }) { Text("Retry") }
                        }
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = { galleryLauncher.launch("image/*") }) { Text("Choose from Gallery") }
                    }
                }

                showResult && scanResult != null -> {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Text("Recognized:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Card(Modifier.fillMaxWidth()) {
                            Text(scanResult!!.rawText, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                        }
                        scanResult!!.likelyAmount?.let {
                            Spacer(Modifier.height(8.dp))
                            Text("Amount: Rp${it.toLong()}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedButton(onClick = { showResult = false; scanResult = null }) { Text("Retake") }
                            Button(onClick = { cameraExecutor.shutdown(); onResult(scanResult!!) }) { Text("Use") }
                        }
                    }
                }

                else -> {
                    Box(Modifier.fillMaxSize()) {
                        AndroidView(
                            factory = { ctx ->
                                val pv = PreviewView(ctx)
                                ProcessCameraProvider.getInstance(ctx).addListener({
                                    try {
                                        val cp = ProcessCameraProvider.getInstance(ctx).get()
                                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(pv.surfaceProvider) }
                                        val capture = ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
                                        imageCapture = capture
                                        cp.unbindAll()
                                        cp.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                                        cameraReady = true
                                    } catch (e: Exception) {
                                        errorMsg = "Camera init: ${e.message}"
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                pv
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (scanning) {
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = Color.White)
                                    Spacer(Modifier.height(12.dp))
                                    Text("Scanning...", color = Color.White)
                                }
                            }
                        }

                        Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            if (cameraReady && !scanning && !showResult) {
                                Button(
                                    onClick = { imageCapture?.let { capturePhoto(it) } },
                                    modifier = Modifier.size(64.dp).clip(CircleShape),
                                    contentPadding = PaddingValues(0.dp)
                                ) { Box(Modifier.size(36.dp)) }
                                Spacer(Modifier.height(8.dp))
                                Text("Tap to capture", style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { galleryLauncher.launch("image/*") },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                            ) { Text("Choose from Gallery") }
                        }
                    }
                }
            }
        }
    }
}