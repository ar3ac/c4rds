package io.github.ar3ac.c4rds.ui.scan

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.zxing.*
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer

data class ScannedBarcode(val value: String, val format: String)

/** Smallest power-of-two sample size that brings the longest side within [maxSide]. */
internal fun calculateSampleSize(width: Int, height: Int, maxSide: Int): Int {
    var sampleSize = 1
    while (maxOf(width, height) / sampleSize > maxSide) sampleSize *= 2
    return sampleSize
}

class BarcodeScannerEngine {

    companion object {
        private const val TAG = "BarcodeScannerEngine"
    }

    // Fast reader for real-time video frames (30 FPS, no TRY_HARDER to prevent frame drops)
    private val videoReader = MultiFormatReader().apply {
        val hints = mapOf<DecodeHintType, Any>(
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.CODE_128,
                BarcodeFormat.CODE_39,
                BarcodeFormat.UPC_A,
                BarcodeFormat.UPC_E,
                BarcodeFormat.QR_CODE,
                BarcodeFormat.ITF,
                BarcodeFormat.DATA_MATRIX
            )
        )
        setHints(hints)
    }

    // Thorough reader for static gallery images (uses TRY_HARDER)
    internal val stillReader = MultiFormatReader().apply {
        val hints = mapOf<DecodeHintType, Any>(
            DecodeHintType.POSSIBLE_FORMATS to listOf(
                BarcodeFormat.EAN_13,
                BarcodeFormat.EAN_8,
                BarcodeFormat.CODE_128,
                BarcodeFormat.CODE_39,
                BarcodeFormat.UPC_A,
                BarcodeFormat.UPC_E,
                BarcodeFormat.QR_CODE,
                BarcodeFormat.ITF,
                BarcodeFormat.PDF_417,
                BarcodeFormat.CODABAR,
                BarcodeFormat.DATA_MATRIX
            ),
            DecodeHintType.TRY_HARDER to java.lang.Boolean.TRUE,
            // Keep the Codabar start/stop letters: some readers expect them
            DecodeHintType.RETURN_CODABAR_START_END to java.lang.Boolean.TRUE
        )
        setHints(hints)
    }

    // Preallocated byte buffers reused across frames to prevent GC pauses
    private var yuvBuffer: ByteArray? = null
    private var rotatedBuffer: ByteArray? = null

    @Synchronized
    fun scanImageProxy(
        imageProxy: ImageProxy,
        isAlreadyDetected: Boolean,
        onSuccess: (value: String, format: String) -> Unit,
        onComplete: () -> Unit
    ) {
        if (isAlreadyDetected) {
            onComplete()
            return
        }

        var detectedResult: Result? = null

        try {
            val yPlane = imageProxy.planes[0]
            val yBuffer = yPlane.buffer
            val rowStride = yPlane.rowStride
            val width = imageProxy.width
            val height = imageProxy.height
            val rotation = imageProxy.imageInfo.rotationDegrees

            // Always rewind buffer to ensure correct position
            yBuffer.rewind()

            val requiredSize = width * height
            var data = yuvBuffer
            if (data == null || data.size != requiredSize) {
                data = ByteArray(requiredSize)
                yuvBuffer = data
            }

            // Copy Y-plane bytes taking rowStride padding into account
            if (rowStride == width) {
                yBuffer.get(data, 0, requiredSize)
            } else {
                var offset = 0
                for (row in 0 until height) {
                    yBuffer.position(row * rowStride)
                    yBuffer.get(data, offset, width)
                    offset += width
                }
            }

            var finalData = data
            var finalWidth = width
            var finalHeight = height

            if (rotation != 0) {
                var rotated = rotatedBuffer
                if (rotated == null || rotated.size != requiredSize) {
                    rotated = ByteArray(requiredSize)
                    rotatedBuffer = rotated
                }
                rotateYuv(data, rotated, width, height, rotation)
                finalData = rotated
                if (rotation == 90 || rotation == 270) {
                    finalWidth = height
                    finalHeight = width
                }
            }

            // 1. FAST PASS: Viewfinder central region (100% width, center 60% height in display orientation)
            // Scanning 60% height takes only ~20ms, ensuring silky smooth 30 FPS analysis
            val cropHeight = (finalHeight * 0.60f).toInt().coerceIn(1, finalHeight)
            val cropTop = ((finalHeight - cropHeight) / 2).coerceIn(0, finalHeight - cropHeight)
            val croppedSource = PlanarYUVLuminanceSource(
                finalData,
                finalWidth,
                finalHeight,
                0,
                cropTop,
                finalWidth,
                cropHeight,
                false
            )
            detectedResult = decodeLuminance(videoReader, croppedSource)

            // 2. FALLBACK PASS: Full-frame in display orientation (if barcode is outside central 60%)
            if (detectedResult == null) {
                val fullSource = PlanarYUVLuminanceSource(
                    finalData,
                    finalWidth,
                    finalHeight,
                    0,
                    0,
                    finalWidth,
                    finalHeight,
                    false
                )
                detectedResult = decodeLuminance(videoReader, fullSource)
            }

            // 3. ORTHOGONAL PASS: Unrotated sensor frame (90° offset detects vertically held barcodes)
            if (detectedResult == null && rotation != 0) {
                val sensorSource = PlanarYUVLuminanceSource(
                    data,
                    width,
                    height,
                    0,
                    0,
                    width,
                    height,
                    false
                )
                detectedResult = decodeLuminance(videoReader, sensorSource)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Frame analysis exception: ${e.message}")
        } finally {
            onComplete()
        }

        // Deliver result outside internal frame decoding block
        if (detectedResult != null) {
            toScannedBarcode(detectedResult)?.let { barcode ->
                Log.d(TAG, "Barcode successfully detected (${barcode.format})")
                onSuccess(barcode.value, barcode.format)
            }
        }
    }

    internal fun decodeLuminanceSource(source: LuminanceSource): Result? {
        return decodeLuminance(videoReader, source)
    }

    internal fun decodeLuminance(reader: MultiFormatReader, source: LuminanceSource): Result? {
        // 1. GlobalHistogramBinarizer: Primary and fastest binarizer for 1D retail barcodes
        try {
            reader.reset()
            return reader.decodeWithState(BinaryBitmap(GlobalHistogramBinarizer(source)))
        } catch (_: ReaderException) {
        } catch (_: Exception) {}

        // 2. HybridBinarizer: Optimized for 2D matrix codes (QR Code, DataMatrix)
        try {
            reader.reset()
            return reader.decodeWithState(BinaryBitmap(HybridBinarizer(source)))
        } catch (_: ReaderException) {
        } catch (_: Exception) {}

        // 3. Inverted GlobalHistogramBinarizer: Light-on-dark / inverted barcodes (dark mode cards)
        try {
            reader.reset()
            return reader.decodeWithState(BinaryBitmap(GlobalHistogramBinarizer(source.invert())))
        } catch (_: ReaderException) {
        } catch (_: Exception) {}

        return null
    }

    /**
     * Decodes a barcode from an image. Blocking: call from a background thread.
     * Large photos are downsampled to keep memory bounded, retrying at a higher resolution if needed.
     */
    @Synchronized
    fun scanUri(context: Context, uri: Uri): ScannedBarcode? {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sampleSizes = listOf(2048, 4096)
                .map { calculateSampleSize(bounds.outWidth, bounds.outHeight, it) }
                .distinct()
            for (sampleSize in sampleSizes) {
                val result = decodeSampled(context, uri, sampleSize) ?: continue
                return toScannedBarcode(result)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error scanning URI", e)
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "Image too large to scan", e)
        } finally {
            stillReader.reset()
        }
        return null
    }

    private fun decodeSampled(context: Context, uri: Uri, sampleSize: Int): Result? {
        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val bitmap = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        bitmap.recycle()

        decodeLuminance(stillReader, RGBLuminanceSource(width, height, pixels))?.let { return it }

        // If not found, try rotated 90 degrees
        val rotatedPixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                rotatedPixels[x * height + (height - y - 1)] = pixels[x + y * width]
            }
        }
        return decodeLuminance(stillReader, RGBLuminanceSource(height, width, rotatedPixels))
    }

    private fun toScannedBarcode(result: Result): ScannedBarcode? {
        val value = result.text ?: ""
        if (value.isBlank()) return null
        // Fix UPC-A to EAN-13 (leading 0)
        if (result.barcodeFormat == BarcodeFormat.UPC_A && value.length == 12) {
            return ScannedBarcode("0$value", "EAN_13")
        }
        return ScannedBarcode(value, mapFormatToString(result.barcodeFormat))
    }

    private fun rotateYuv(
        src: ByteArray,
        dst: ByteArray,
        width: Int,
        height: Int,
        rotation: Int
    ) {
        when (rotation) {
            90 -> {
                for (y in 0 until height) {
                    for (x in 0 until width) {
                        dst[x * height + (height - y - 1)] = src[x + y * width]
                    }
                }
            }
            180 -> {
                val lastIdx = src.size - 1
                for (i in src.indices) {
                    dst[lastIdx - i] = src[i]
                }
            }
            270 -> {
                for (y in 0 until height) {
                    for (x in 0 until width) {
                        dst[(width - x - 1) * height + y] = src[x + y * width]
                    }
                }
            }
            else -> {
                System.arraycopy(src, 0, dst, 0, src.size)
            }
        }
    }

    private fun mapFormatToString(format: BarcodeFormat): String {
        return when (format) {
            BarcodeFormat.EAN_13 -> "EAN_13"
            BarcodeFormat.EAN_8 -> "EAN_8"
            BarcodeFormat.CODE_128 -> "CODE_128"
            BarcodeFormat.CODE_39 -> "CODE_39"
            BarcodeFormat.UPC_A -> "UPC_A"
            BarcodeFormat.UPC_E -> "UPC_E"
            BarcodeFormat.QR_CODE -> "QR_CODE"
            BarcodeFormat.ITF -> "ITF"
            BarcodeFormat.PDF_417 -> "PDF_417"
            BarcodeFormat.CODABAR -> "CODABAR"
            BarcodeFormat.DATA_MATRIX -> "DATA_MATRIX"
            else -> "CODE_128"
        }
    }
}
