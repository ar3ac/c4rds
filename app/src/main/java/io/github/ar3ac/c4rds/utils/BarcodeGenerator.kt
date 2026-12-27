package io.github.ar3ac.c4rds.utils

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.util.EnumMap

object BarcodeGenerator {

    fun generateBarcode(
        value: String,
        formatName: String,
        width: Int = 1000,
        height: Int = 500
    ): Bitmap? {
        if (value.isBlank()) return null

        val zxingFormat = resolveFormat(value, formatName)

        val is2D = zxingFormat == BarcodeFormat.QR_CODE || zxingFormat == BarcodeFormat.DATA_MATRIX
        val actualHeight = if (is2D) {
            width
        } else {
            height
        }

        return try {
            // ISO/IEC and GS1 standards specify a quiet zone of at least 10 modules for 1D barcodes.
            // For 2D barcodes (QR, Data Matrix), 2-4 modules are standard.
            val margin = if (is2D) 2 else 10
            val hints = EnumMap<EncodeHintType, Any>(EncodeHintType::class.java).apply {
                put(EncodeHintType.MARGIN, margin)
                put(EncodeHintType.CHARACTER_SET, "UTF-8")
            }

            val writer = MultiFormatWriter()
            val bitMatrix: BitMatrix = writer.encode(value, zxingFormat, width, actualHeight, hints)

            val matrixWidth = bitMatrix.width
            val matrixHeight = bitMatrix.height
            val pixels = IntArray(matrixWidth * matrixHeight)

            for (y in 0 until matrixHeight) {
                val offset = y * matrixWidth
                for (x in 0 until matrixWidth) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }

            val bitmap = Bitmap.createBitmap(matrixWidth, matrixHeight, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, matrixWidth, 0, 0, matrixWidth, matrixHeight)
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /** Guesses the format of a typed code. EAN/UPC are only used when their check digit is right. */
    fun detectFormat(value: String): String {
        if (!hasValidCheckDigit(value)) return "CODE_128"
        return when (value.length) {
            13 -> "EAN_13"
            12 -> "UPC_A"
            8 -> "EAN_8"
            else -> "CODE_128"
        }
    }

    /** Returns the format to draw, which can differ from the saved one when that cannot hold [value]. */
    fun resolveFormat(value: String, formatName: String): BarcodeFormat {
        val saved = mapFormatNameToZxing(formatName) ?: BarcodeFormat.CODE_128
        // Cards saved as UPC_A with 13 digits (leading 0) are EAN_13 codes.
        val format = if (saved == BarcodeFormat.UPC_A && value.length == 13) BarcodeFormat.EAN_13 else saved
        val fullLength = when (format) {
            BarcodeFormat.EAN_13 -> 13
            BarcodeFormat.UPC_A -> 12
            BarcodeFormat.EAN_8 -> 8
            else -> return format
        }
        // ZXing refuses a wrong check digit, so store-specific numbers are drawn as CODE_128.
        return if (value.length == fullLength && !hasValidCheckDigit(value)) BarcodeFormat.CODE_128 else format
    }

    /** GS1 mod-10 check: from the right, digits before the check digit weigh 3, 1, 3, 1... */
    private fun hasValidCheckDigit(value: String): Boolean {
        if (value.length < 2 || value.any { it !in '0'..'9' }) return false
        val sum = value.dropLast(1).reversed().withIndex().sumOf { (index, digit) ->
            (digit - '0') * if (index % 2 == 0) 3 else 1
        }
        return (10 - sum % 10) % 10 == value.last() - '0'
    }

    fun mapFormatNameToZxing(formatName: String): BarcodeFormat? {
        return try {
            when (formatName.uppercase()) {
                "EAN_13", "EAN13" -> BarcodeFormat.EAN_13
                "EAN_8", "EAN8" -> BarcodeFormat.EAN_8
                "CODE_128", "CODE128" -> BarcodeFormat.CODE_128
                "CODE_39", "CODE39" -> BarcodeFormat.CODE_39
                "UPC_A", "UPCA" -> BarcodeFormat.UPC_A
                "UPC_E", "UPCE" -> BarcodeFormat.UPC_E
                "QR_CODE", "QR", "QRCODE" -> BarcodeFormat.QR_CODE
                "ITF" -> BarcodeFormat.ITF
                "PDF_417", "PDF417" -> BarcodeFormat.PDF_417
                "CODABAR" -> BarcodeFormat.CODABAR
                "DATA_MATRIX" -> BarcodeFormat.DATA_MATRIX
                else -> try { BarcodeFormat.valueOf(formatName) } catch (e: Exception) { null }
            }
        } catch (e: Exception) {
            BarcodeFormat.CODE_128
        }
    }

    val supportedFormats = listOf(
        "EAN_13",
        "EAN_8",
        "CODE_128",
        "CODE_39",
        "UPC_A",
        "UPC_E",
        "QR_CODE",
        "ITF",
        "PDF_417",
        "CODABAR",
        "DATA_MATRIX"
    )
}
