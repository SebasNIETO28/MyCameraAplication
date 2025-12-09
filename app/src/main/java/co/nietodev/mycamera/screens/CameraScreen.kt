package co.nietodev.mycamera.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

// ---------------------------------------------------------------------
// Pantalla principal: maneja permisos y muestra la cámara
// ---------------------------------------------------------------------
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
        onNavigateToGallery: () -> Unit
    ) {
    val cameraPermissionState =
        rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    when {
        cameraPermissionState.status.isGranted -> {
            CameraContent(onNavigateToGallery)
        }

        else -> {
            PermissionDeniedScreen(
                onRequestPermission = {
                    cameraPermissionState.launchPermissionRequest()
                }
            )
        }
    }
}

// ---------------------------------------------------------------------
// Pantalla si se deniega el permiso
// ---------------------------------------------------------------------
@Composable
fun PermissionDeniedScreen(onRequestPermission: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Se necesita permiso para usar la cámara",
                style = MaterialTheme.typography.titleLarge
            )
            Button(onClick = onRequestPermission) {
                Text("Otorgar permiso")
            }
        }
    }
}

// ---------------------------------------------------------------------
// Contenido principal de la cámara
// ---------------------------------------------------------------------
@Composable
fun CameraContent(onNavigateToGallery: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var showMessage by remember { mutableStateOf<String?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    val previewView = remember { PreviewView(context) }

    LaunchedEffect(Unit) {
        Log.d("CameraScreen", "Inicializando cámara")
        val cameraProvider = context.getCameraProvider()
        Log.d("CameraScreen", "CameraProvider obtenido")

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        imageCapture = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()

        val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageCapture
            )
            Log.d("CameraScreen", "Cámara enlazada exitosamente")
        } catch (e: Exception) {
            Log.e("CameraScreen", "Error al iniciar la cámara", e)
        }
    }

    // Liberar la cámara al salir de la pantalla
    DisposableEffect(Unit) {
        onDispose {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(context).get()
                cameraProvider.unbindAll()
                Log.d("CameraScreen", "Cámara desenlazada")
            } catch (e: Exception) {
                Log.e("CameraScreen", "Error al desenlazar cámara", e)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // Vista previa
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Controles (Botón de captura + galería)
        CameraControls(
            onNavigateToGallery = onNavigateToGallery,
            onTakePhoto = {
                val capture = imageCapture
                if (capture == null) {
                    showMessage = "Cámara no lista aún"
                    return@CameraControls
                }

                isCapturing = true
                takePhoto(
                    context = context,
                    imageCapture = capture
                ) { success ->
                    isCapturing = false
                    showMessage = if (success) {
                        "Foto guardada correctamente"
                    } else {
                        "Error al guardar la foto"
                    }
                }
            }
        )

        // Indicador de carga mientras captura
        if (isCapturing) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Snackbar de mensaje
        showMessage?.let { message ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { showMessage = null }) {
                        Text("OK")
                    }
                }
            ) {
                Text(message)
            }

            LaunchedEffect(message) {
                delay(3000)
                showMessage = null
            }
        }
    }
}

// ---------------------------------------------------------------------
// Controles de cámara
// ---------------------------------------------------------------------
@Composable
fun BoxScope.CameraControls(
    onNavigateToGallery: () -> Unit,
    onTakePhoto: () -> Unit
) {
    Column(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 32.dp)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Botón de galería
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(Color.White.copy(alpha = 0.7f), CircleShape)
                    .clickable { onNavigateToGallery() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📸",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Botón de captura
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(4.dp, Color.White, CircleShape)
                    .padding(8.dp)
                    .background(Color.White, CircleShape)
                    .clickable { onTakePhoto() }
            )

            Spacer(modifier = Modifier.size(60.dp))
        }
    }
}

// ---------------------------------------------------------------------
// Guardar foto + compresión
// ---------------------------------------------------------------------
private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture,
    onPhotoTaken: (Boolean) -> Unit
) {
    Log.d("CameraScreen", "Capturando foto")

    val photoFile = File(
        context.getExternalFilesDir(null),
        SimpleDateFormat(
            "yyyy-MM-dd-HH-mm-ss-SSS",
            Locale.US
        ).format(System.currentTimeMillis()) + ".jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions
        .Builder(photoFile)
        .build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                Log.d("CameraScreen", "Foto guardada: ${photoFile.absolutePath}")
                // Comprimir después de guardar
                compressImage(photoFile)
                onPhotoTaken(true)
            }

            override fun onError(exception: ImageCaptureException) {
                Log.e("CameraScreen", "Error al guardar la foto", exception)
                onPhotoTaken(false)
            }
        }
    )
}

// Comprimir imagen para ahorrar espacio
private fun compressImage(file: File) {
    try {
        val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        if (bitmap == null) {
            Log.e("Compression", "Bitmap nulo al decodificar")
            return
        }

        FileOutputStream(file).use { out ->
            // 85% de calidad suele ser un buen equilibrio
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }

        bitmap.recycle()
        Log.d("Compression", "Imagen comprimida: ${file.length() / 1024} KB")
    } catch (e: Exception) {
        Log.e("Compression", "Error al comprimir", e)
    }
}

// ---------------------------------------------------------------------
// Obtener instancia de CameraProvider
// ---------------------------------------------------------------------
private suspend fun Context.getCameraProvider(): ProcessCameraProvider =
    suspendCoroutine { continuation ->
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            continuation.resume(future.get())
        }, ContextCompat.getMainExecutor(this))
    }
