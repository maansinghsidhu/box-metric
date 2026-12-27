package com.northfield.boxmetric.ui.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraHudViewfinder(
    hasCameraPermission: Boolean,
    frozenPhoto: Bitmap?,
    onImageCaptureReady: (ImageCapture?) -> Unit,
    onCameraUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    if (frozenPhoto != null) {
        Image(
            bitmap = frozenPhoto.asImageBitmap(),
            contentDescription = "Captured parcel calibration photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize(),
        )
        return
    }

    if (!hasCameraPermission) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF171D24), Color(0xFF101419)),
                    ),
                ),
        )
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner, hasCameraPermission) {
        var isDisposed = false
        var boundProvider: ProcessCameraProvider? = null
        val providerFuture = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (providerFuture == null) {
            onCameraUnavailable()
            onImageCaptureReady(null)
            return@DisposableEffect onDispose {}
        }

        val listener = Runnable {
            bindCameraPreview(
                providerFuture = providerFuture,
                isDisposed = { isDisposed },
                lifecycleOwner = lifecycleOwner,
                previewView = previewView,
                onBoundProvider = { boundProvider = it },
                onImageCaptureReady = onImageCaptureReady,
                onCameraUnavailable = onCameraUnavailable,
            )
        }
        providerFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            isDisposed = true
            runCatching { boundProvider?.unbindAll() }
            onImageCaptureReady(null)
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier.fillMaxSize(),
    )
}

private fun bindCameraPreview(
    providerFuture: com.google.common.util.concurrent.ListenableFuture<ProcessCameraProvider>,
    isDisposed: () -> Boolean,
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    previewView: PreviewView,
    onBoundProvider: (ProcessCameraProvider) -> Unit,
    onImageCaptureReady: (ImageCapture?) -> Unit,
    onCameraUnavailable: () -> Unit,
) {
    runCatching {
        val provider = providerFuture.get()
        if (isDisposed()) {
            provider.unbindAll()
        } else {
            onBoundProvider(provider)
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                capture,
            )
            onImageCaptureReady(capture)
        }
    }.onFailure {
        if (!isDisposed()) {
            onImageCaptureReady(null)
            onCameraUnavailable()
        }
    }
}

fun captureFrameBitmap(
    context: Context,
    imageCapture: ImageCapture,
    onCaptured: (Bitmap) -> Unit,
    onError: () -> Unit,
) {
    imageCapture.takePicture(
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bmp = runCatching {
                    val raw = image.toBitmap()
                    val rot = image.imageInfo.rotationDegrees
                    if (rot == 0) {
                        raw
                    } else {
                        val m = Matrix().apply { postRotate(rot.toFloat()) }
                        Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, m, true)
                    }
                }.getOrNull()
                image.close()
                if (bmp != null) onCaptured(bmp) else onError()
            }

            override fun onError(exception: ImageCaptureException) {
                onError()
            }
        },
    )
}
