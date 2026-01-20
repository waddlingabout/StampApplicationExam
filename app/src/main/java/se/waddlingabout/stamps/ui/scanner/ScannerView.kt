package se.waddlingabout.stamps.ui.scanner

import android.util.Log
import androidx.activity.ComponentActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import se.waddlingabout.stamps.ui.util.BarcodeAnalyser
import java.util.concurrent.Executors

// For the BarcodeAnalyser and the live camera feed I followed this guide
// https://blog.devgenius.io/qr-code-scanner-with-jetpack-compose-camerax-and-ml-kit-8e5a1d4a2fc9
// Then I edited the code to match my needs
/**
 * A view that has a camera feed and uses an image analyzer to detect qr codes
 */
@androidx.camera.core.ExperimentalGetImage
@Composable
fun ScannerView(
    onQrCodeFound: (String) -> Unit
) {
    // Camera magic
    AndroidView(
        { context ->
            val cameraExecutor = Executors.newSingleThreadExecutor()
            val previewView = PreviewView(context).also {
                it.scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                    }

                val imageCapture = ImageCapture.Builder().build()

                // This is where the logic happens
                val imageAnalyzer = ImageAnalysis.Builder().build().also {
                        it.setAnalyzer(cameraExecutor, BarcodeAnalyser { qrCodeValue ->

                            onQrCodeFound(qrCodeValue)

                        })
                    }

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                try {
                    cameraProvider.unbindAll()

                    cameraProvider.bindToLifecycle(
                        context as ComponentActivity,
                        cameraSelector,
                        preview,
                        imageCapture,
                        imageAnalyzer
                    )

                } catch (e: Exception) {
                    Log.e("SCANNERVM", "Use case binding failed. Error:  $e")
                }
            }, ContextCompat.getMainExecutor(context))
            previewView
        }, modifier = Modifier.fillMaxSize()
    )
}