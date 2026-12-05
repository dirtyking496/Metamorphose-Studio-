package com.metamorphose.studio.ai

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

private data class FaceOverlay(val left: Float, val top: Float, val right: Float, val bottom: Float, val contours: Map<Int, List<androidx.compose.ui.geometry.Offset>>)
private enum class FaceLook(val title: String) { TRACK("Suivi"), NEON("Néon"), ART("Artistique"), HOLO("Halo 3D") }

@Composable
fun LiveFaceCamera(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var boxes by remember { mutableStateOf(emptyList<FaceBox>()) }
    var status by remember { mutableStateOf("Prêt à démarrer") }
    var look by remember { mutableStateOf(FaceLook.TRACK) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        status = if (it) "Caméra autorisée" else "Autorisation caméra refusée"
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("EFFETS EN DIRECT", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FaceLook.values().forEach { item -> FilterChip(selected = look == item, onClick = { look = item }, label = { Text(item.title) }) }
        }
        if (!granted) {
            Text("Autorisation caméra requise pour détecter les visages.")
            Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) { Text("Autoriser la caméra") }
        } else {
            Box(Modifier.fillMaxWidth().height(420.dp)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val providerFuture = ProcessCameraProvider.getInstance(ctx)
                        val executor = Executors.newSingleThreadExecutor()
                        val options = FaceDetectorOptions.Builder()
                            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                            .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                            .enableTracking()
                            .build()
                        val detector: FaceDetector = FaceDetection.getClient(options)
                        val analyzing = AtomicBoolean(false)
                        providerFuture.addListener({
                            val provider = providerFuture.get()
                            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                            val analysis = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                            analysis.setAnalyzer(executor) { proxy ->
                                val mediaImage = proxy.image
                                if (mediaImage == null || !analyzing.compareAndSet(false, true)) {
                                    proxy.close()
                                } else {
                                    val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                                    detector.process(image)
                                        .addOnSuccessListener { faces ->
                                            val w = image.width.toFloat().coerceAtLeast(1f)
                                            val h = image.height.toFloat().coerceAtLeast(1f)
                                            boxes = faces.map { face ->
                                                val b = face.boundingBox
                                                val contours = face.allContours.associate { contour ->
                                                    contour.faceContourType to contour.points.map { point ->
                                                        androidx.compose.ui.geometry.Offset(
                                                            (point.x / w).coerceIn(0f, 1f),
                                                            (point.y / h).coerceIn(0f, 1f)
                                                        )
                                                    }
                                                }
                                                FaceOverlay((b.left / w).coerceIn(0f,1f), (b.top / h).coerceIn(0f,1f),
                                                    (b.right / w).coerceIn(0f,1f), (b.bottom / h).coerceIn(0f,1f), contours)
                                            }
                                            status = if (faces.isEmpty()) "Aucun visage détecté" else "${faces.size} visage(s) suivi(s) • repères faciaux actifs"
                                        }
                                        .addOnFailureListener { status = "Erreur de détection faciale" }
                                        .addOnCompleteListener {
                                            analyzing.set(false)
                                            proxy.close()
                                        }
                                }
                            }
                            try {
                                provider.unbindAll()
                                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
                            } catch (e: Exception) {
                                status = "Caméra indisponible sur cet appareil"
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    }
                )
                Canvas(Modifier.fillMaxSize()) {
                    boxes.forEach { face ->
                        val left = face.left * size.width
                        val top = face.top * size.height
                        val width = (face.right-face.left) * size.width
                        val height = (face.bottom-face.top) * size.height
                        val color = when (look) {
                            FaceLook.TRACK -> Color(0xFF16A5FF)
                            FaceLook.NEON -> Color(0xFF00E5FF)
                            FaceLook.ART -> Color(0xFFFF4FA3)
                            FaceLook.HOLO -> Color(0xFFB388FF)
                        }
                        drawRoundRect(color, androidx.compose.ui.geometry.Offset(left, top),
                            androidx.compose.ui.geometry.Size(width, height),
                            androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()), style = Stroke(3.dp.toPx()))
                        face.contours.values.forEach { points ->
                            if (points.size > 1) {
                                val path = androidx.compose.ui.graphics.Path().apply {
                                    moveTo(points.first().x * size.width, points.first().y * size.height)
                                    points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                                }
                                drawPath(path, color, style = Stroke(2.dp.toPx()))
                            }
                        }
                        if (look == FaceLook.HOLO) {
                            drawCircle(color.copy(alpha = 0.45f), width * 0.62f,
                                androidx.compose.ui.geometry.Offset(left + width / 2f, top + height / 2f), style = Stroke(2.dp.toPx()))
                        }
                    }
                }
            }
        }
        Text(status, color = Color(0xFF087BDE), style = MaterialTheme.typography.bodySmall)
        Text("Contours des yeux, du nez, des lèvres et du visage issus des points ML Kit. Les filtres de couleur sont des surimpressions; le remplacement génératif du visage demande un modèle dédié.", style = MaterialTheme.typography.bodySmall)
    }
}
