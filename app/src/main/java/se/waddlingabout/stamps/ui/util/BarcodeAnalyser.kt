package se.waddlingabout.stamps.ui.util

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

/**
 * An image analyzer that detects barcodes, and executes [onQrCodeFound] when it detects one
 */
class BarcodeAnalyser(
    val onQrCodeFound: (String) -> Unit
) : ImageAnalysis.Analyzer {
    /**
     * The analyzing function.
     */
    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        // The QRCODE mode activated
        val options =
            BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()

        // Start a client
        val scanner = BarcodeScanning.getClient(options)
        val mediaImage = imageProxy.image
        mediaImage?.let {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            // Client process the image, and when it detects what we specified in options it fires
            // a success event that this listener hears and does the lambda
            // At least that's what I think is happening...
            scanner.process(image).addOnSuccessListener { barcodes ->
                    if (barcodes.isNotEmpty()) {
                        val value = barcodes[0].rawValue
                        if (value != null) {
                            onQrCodeFound(value)
                        }
                    }
                }
        }
        imageProxy.close()
    }
}