package com.example.forensic

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.LocalMetadataReport
import com.example.model.MediaScanType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import kotlin.math.max
import kotlin.math.roundToInt

data class PreparedForensicPayload(
    val mediaType: MediaScanType,
    val inputLabel: String,
    val metadata: LocalMetadataReport,
    val bitmap: Bitmap? = null,
    val videoFrames: List<Bitmap> = emptyList(),
    val inlineBytes: ByteArray? = null,
    val inlineMimeType: String? = null,
    val textInput: String? = null
)

object LocalMetadataExtractor {

    private const val MAX_INLINE_BYTES = 14 * 1024 * 1024 // Keep well under 20MB Firebase AI limit
    private const val MAX_SCAN_BYTES = 512 * 1024
    private const val MAX_IMAGE_DIM = 1280

    suspend fun prepareTextOrLink(
        rawText: String,
        mediaType: MediaScanType
    ): PreparedForensicPayload = withContext(Dispatchers.IO) {
        val trimmed = rawText.trim()
        val hash = sha256Hex(trimmed.toByteArray(Charsets.UTF_8))
        val label = if (trimmed.length > 64) trimmed.take(61) + "..." else trimmed

        val standalonePhone = GlobalPhoneDetector.inspectStandalone(trimmed)
        val embeddedPhones = if (standalonePhone == null) {
            GlobalPhoneDetector.extractPhoneNumbers(trimmed)
        } else {
            emptyList()
        }
        val effectiveType = if (standalonePhone != null) MediaScanType.PHONE_NUMBER else mediaType

        val lower = trimmed.lowercase()
        val hasLookalikeTld = listOf(".xyz", ".top", ".buzz", ".click", ".gq", ".tk", "bit.ly/", "tinyurl.com/")
            .any { it in lower }
        val hasUrgentMoney = listOf("mpesa", "m-pesa", "pin", "otp", "reversal", "ksh", "naira", "momo", "telebirr", "claim", "bonus", "loan", "urgent")
            .count { it in lower }

        val metaSummary = buildString {
            append("Input type: ${effectiveType.label}. ")
            append("Length: ${trimmed.length} chars. ")
            if (standalonePhone != null) {
                append("Country lookup: ${standalonePhone.countryLabel}")
                if (standalonePhone.callingCode != null) append(" (${standalonePhone.callingCode})")
                append(". Digits: ${standalonePhone.digitCount}. Format only — owner cannot be verified. ")
            } else if (embeddedPhones.isNotEmpty()) {
                val codes = embeddedPhones.take(2).joinToString(", ") {
                    it.callingCode ?: "local"
                }
                append("Contains ${embeddedPhones.size} phone number(s) ($codes) — owner cannot be verified. ")
            }
            if (hasLookalikeTld) append("Suspicious short/promo domain TLD detected. ")
            if (hasUrgentMoney >= 2) append("High-urgency financial keywords ($hasUrgentMoney hits). ")
            append("SHA-256: ${hash.take(16)}...")
        }

        val watermarkSummary = if (standalonePhone != null) {
            "Global phone format check only (carrier ownership cannot be checked)"
        } else {
            "Not applicable for raw text/URL"
        }

        val report = LocalMetadataReport(
            contentHash = hash,
            fileName = label,
            mimeType = "text/plain",
            sizeBytes = trimmed.toByteArray(Charsets.UTF_8).size.toLong(),
            cameraMakeModel = null,
            captureDate = null,
            softwareTag = null,
            durationMs = null,
            c2paDetected = false,
            synthIdOrDigitalSourceDetected = false,
            watermarkSummary = watermarkSummary,
            metadataSummary = metaSummary
        )

        PreparedForensicPayload(
            mediaType = effectiveType,
            inputLabel = label,
            metadata = report,
            textInput = trimmed
        )
    }

    suspend fun prepareUri(
        context: Context,
        uri: Uri,
        mediaType: MediaScanType
    ): PreparedForensicPayload = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val fileName = resolveFileName(context, uri)
        val mimeType = resolver.getType(uri) ?: guessMime(mediaType)

        val allBytes = resolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArrayOutputStream()
            val chunk = ByteArray(16384)
            var total = 0
            while (true) {
                val read = input.read(chunk)
                if (read <= 0) break
                total += read
                if (total <= MAX_INLINE_BYTES) {
                    buffer.write(chunk, 0, read)
                }
            }
            buffer.toByteArray()
        } ?: ByteArray(0)

        val contentHash = if (allBytes.isNotEmpty()) {
            sha256Hex(allBytes)
        } else {
            sha256Hex(uri.toString().toByteArray(Charsets.UTF_8))
        }

        val scanSlice = if (allBytes.size > MAX_SCAN_BYTES) {
            allBytes.copyOf(MAX_SCAN_BYTES)
        } else {
            allBytes
        }
        val asciiHeader = String(scanSlice, Charsets.ISO_8859_1)

        val c2paDetected = listOf("c2pa", "jumb", "c2ma", "ContentCredentials", "contentauth")
            .any { asciiHeader.contains(it, ignoreCase = true) }
        val synthIdOrDigitalSource = listOf(
            "SynthID",
            "trainedAlgorithmicMedia",
            "compositeWithTrainedAlgorithmicMedia",
            "Google DeepMind",
            "DigitalSourceType"
        ).any { asciiHeader.contains(it, ignoreCase = true) }

        val editorMarkers = listOf(
            "Midjourney", "DALL-E", "Stable Diffusion", "Adobe Photoshop",
            "Canva", "GIMP", "Sora", "ElevenLabs", "iLovePDF", "PicsArt"
        ).filter { asciiHeader.contains(it, ignoreCase = true) }

        var cameraMakeModel: String? = null
        var captureDate: String? = null
        var softwareTag: String? = editorMarkers.firstOrNull()
        var durationMs: Long? = null
        var decodedBitmap: Bitmap? = null
        val videoFrames = mutableListOf<Bitmap>()

        if (mediaType == MediaScanType.PHOTO || mediaType == MediaScanType.MPESA_SCREENSHOT) {
            try {
                resolver.openInputStream(uri)?.use { exifStream ->
                    val exif = ExifInterface(exifStream)
                    val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim().orEmpty()
                    val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim().orEmpty()
                    val combined = "$make $model".trim()
                    if (combined.isNotEmpty()) cameraMakeModel = combined
                    captureDate = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                        ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                    val sw = exif.getAttribute(ExifInterface.TAG_SOFTWARE)?.trim()
                    if (!sw.isNullOrEmpty()) softwareTag = sw
                }
            } catch (_: Exception) {
                // Non-EXIF image format (e.g. PNG screenshot)
            }

            decodedBitmap = resolver.openInputStream(uri)?.use { stream ->
                decodeScaledBitmap(stream.readBytes())
            }
        } else if (mediaType == MediaScanType.VIDEO || mediaType == MediaScanType.AUDIO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                captureDate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE)
                val writer = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_WRITER)
                if (!writer.isNullOrBlank()) softwareTag = writer

                if (mediaType == MediaScanType.VIDEO) {
                    val dur = durationMs ?: 3000L
                    val timesUs = listOf(0L, (dur * 500L), (dur * 850L))
                    for (t in timesUs) {
                        val frame = retriever.getFrameAtTime(t, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        if (frame != null) {
                            videoFrames.add(scaleBitmap(frame, 800))
                        }
                    }
                }
            } catch (_: Exception) {
                // Ignore retriever errors on unsupported codecs
            } finally {
                try {
                    retriever.release()
                } catch (_: Exception) {
                }
            }
        }

        val watermarkSummary = when {
            c2paDetected && synthIdOrDigitalSource -> "ALERT: Both C2PA Content Credentials & SynthID/IPTC AI provenance found."
            c2paDetected -> "C2PA Content Credentials manifest found in file header."
            synthIdOrDigitalSource -> "SynthID / IPTC DigitalSourceType AI marker detected."
            else -> "No embedded C2PA or SynthID header markers detected (visual/audio forensics still apply)."
        }

        val metadataSummary = buildString {
            append("File: $fileName (${formatSize(allBytes.size.toLong())}). ")
            if (cameraMakeModel != null) {
                append("Camera: $cameraMakeModel. ")
            } else if (mediaType == MediaScanType.PHOTO) {
                append("Camera EXIF: Missing (common in AI exports or WhatsApp forwards). ")
            }
            if (captureDate != null) append("Made: $captureDate. ")
            if (softwareTag != null) append("Software/Editor: $softwareTag. ")
            if (durationMs != null) append("Duration: ${durationMs / 1000}s. ")
            append("SHA-256: ${contentHash.take(16)}...")
        }

        val report = LocalMetadataReport(
            contentHash = contentHash,
            fileName = fileName,
            mimeType = mimeType,
            sizeBytes = allBytes.size.toLong(),
            cameraMakeModel = cameraMakeModel,
            captureDate = captureDate,
            softwareTag = softwareTag,
            durationMs = durationMs,
            c2paDetected = c2paDetected,
            synthIdOrDigitalSourceDetected = synthIdOrDigitalSource,
            watermarkSummary = watermarkSummary,
            metadataSummary = metadataSummary
        )

        val inlineBytes = if ((mediaType == MediaScanType.AUDIO || mediaType == MediaScanType.DOCUMENT || mediaType == MediaScanType.VIDEO) && allBytes.isNotEmpty()) {
            allBytes
        } else null

        PreparedForensicPayload(
            mediaType = mediaType,
            inputLabel = fileName,
            metadata = report,
            bitmap = decodedBitmap,
            videoFrames = videoFrames,
            inlineBytes = inlineBytes,
            inlineMimeType = mimeType
        )
    }

    private fun resolveFileName(context: Context, uri: Uri): String {
        var name = "forwarded_item"
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val value = cursor.getString(idx)
                        if (!value.isNullOrBlank()) name = value
                    }
                }
            }
        } catch (_: Exception) {
        }
        return name.take(140)
    }

    private fun decodeScaledBitmap(bytes: ByteArray): Bitmap? {
        if (bytes.isEmpty()) return null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        val maxSide = max(opts.outWidth, opts.outHeight)
        var sample = 1
        while (maxSide / sample > MAX_IMAGE_DIM * 2) sample *= 2
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
        return scaleBitmap(bmp, MAX_IMAGE_DIM)
    }

    private fun scaleBitmap(bmp: Bitmap, maxDim: Int): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val maxSide = max(w, h)
        if (maxSide <= maxDim) return bmp
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        return Bitmap.createScaledBitmap(
            bmp,
            (w * ratio).roundToInt().coerceAtLeast(1),
            (h * ratio).roundToInt().coerceAtLeast(1),
            true
        )
    }

    private fun guessMime(mediaType: MediaScanType): String = when (mediaType) {
        MediaScanType.PHOTO, MediaScanType.MPESA_SCREENSHOT -> "image/jpeg"
        MediaScanType.VIDEO -> "video/mp4"
        MediaScanType.AUDIO -> "audio/mp4"
        MediaScanType.DOCUMENT -> "application/pdf"
        MediaScanType.TEXT, MediaScanType.LINK, MediaScanType.PHONE_NUMBER -> "text/plain"
    }

    private fun formatSize(bytes: Long): String = when {
        bytes <= 0 -> "unknown size"
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> "${bytes / 1024} KB"
        else -> String.format("%.1f MB", bytes / (1024.0 * 1024.0))
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }
}
