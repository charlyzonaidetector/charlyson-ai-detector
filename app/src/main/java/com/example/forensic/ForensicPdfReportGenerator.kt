package com.example.forensic

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.AfricanForensicCatalog
import com.example.model.ForensicAnalysisResult
import com.example.model.MediaScanType
import com.example.model.ScanRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ForensicReportInput(
    val caseNumber: String,
    val title: String,
    val mediaTypeLabel: String,
    val verdictLabel: String,
    val aiPercent: Int,
    val humanPercent: Int,
    val confidencePercent: Int,
    val isPhoneFormatOnly: Boolean,
    val reasons: List<String>,
    val signsMatched: List<String>,
    val watermarkStatus: String,
    val metadataSummary: String,
    val contentHash: String,
    val safetyAdvice: String,
    val timestampLabel: String
)

object ForensicPdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in points
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN = 36f

    fun generateAndShareFromResult(
        context: Context,
        result: ForensicAnalysisResult,
        caseNumber: String = "CASE-${(System.currentTimeMillis() % 100000L).toString().padStart(5, '0')}"
    ) {
        val aiPct = result.aiProbability.coerceIn(0, 100)
        val humanPct = (100 - aiPct).coerceIn(0, 100)
        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date())
        val report = ForensicReportInput(
            caseNumber = caseNumber,
            title = result.inputLabel.ifBlank { result.headline },
            mediaTypeLabel = result.mediaType.label,
            verdictLabel = if (result.mediaType == MediaScanType.PHONE_NUMBER) {
                "VERDICT: FORMAT ONLY (OWNER UNVERIFIED)"
            } else if (result.verdict.wireValue == "REAL") {
                "VERDICT: REAL"
            } else {
                "VERDICT: FAKE (${result.verdict.wireValue.replace("_", " ")})"
            },
            aiPercent = aiPct,
            humanPercent = humanPct,
            confidencePercent = result.confidenceScore.coerceIn(0, 100),
            isPhoneFormatOnly = result.mediaType == MediaScanType.PHONE_NUMBER,
            reasons = result.reasons.take(3).ifEmpty { listOf(result.headline) },
            signsMatched = result.africanSignsMatched,
            watermarkStatus = result.watermarkStatus,
            metadataSummary = result.metadataSummary,
            contentHash = result.contentHash,
            safetyAdvice = result.safetyAdvice,
            timestampLabel = dateStr
        )
        generateAndShare(context, report)
    }

    fun generateAndShareFromRecord(
        context: Context,
        record: ScanRecord,
        caseIndex: Int
    ) {
        val aiPct = record.aiProbability.toInt().coerceIn(0, 100)
        val humanPct = (100 - aiPct).coerceIn(0, 100)
        val dateObj = record.createdAt?.toDate() ?: Date()
        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(dateObj)
        val isPhone = record.mediaType.equals("PHONE_NUMBER", ignoreCase = true)
        val report = ForensicReportInput(
            caseNumber = "CASE-${caseIndex.toString().padStart(3, '0')}",
            title = record.inputLabel.ifBlank { "Checked Evidence" },
            mediaTypeLabel = record.mediaType.replace("_", " "),
            verdictLabel = if (isPhone) {
                "VERDICT: FORMAT ONLY (OWNER UNVERIFIED)"
            } else if (record.verdict.equals("REAL", ignoreCase = true)) {
                "VERDICT: REAL"
            } else {
                "VERDICT: FAKE (${record.verdict.replace("_", " ")})"
            },
            aiPercent = aiPct,
            humanPercent = humanPct,
            confidencePercent = record.confidenceScore.toInt().coerceIn(0, 100),
            isPhoneFormatOnly = isPhone,
            reasons = record.reasons.take(3).ifEmpty { listOf("Forensic summary saved in Case File.") },
            signsMatched = record.africanSignsMatched,
            watermarkStatus = record.watermarkStatus.ifBlank { "Checked by Charlyzon Forensic Lab" },
            metadataSummary = record.metadataSummary.ifBlank { "SHA-256 summary stored securely." },
            contentHash = record.contentHash,
            safetyAdvice = if (isPhone) {
                GlobalPhoneDetector.OWNER_CANNOT_VERIFY_MESSAGE
            } else if (aiPct >= 60) {
                "Do not trust or send money until confirmed through an official source. Share this report with a teacher, parent, or police if needed."
            } else {
                "Appears mostly authentic, but always verify important financial or legal requests directly."
            },
            timestampLabel = dateStr
        )
        generateAndShare(context, report)
    }

    private fun generateAndShare(context: Context, report: ForensicReportInput) {
        try {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = report.caseNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
            val outFile = File(reportsDir, "Charlyzon_${safeName}.pdf")

            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = document.startPage(pageInfo)
            drawReportPage(page.canvas, report)
            document.finishPage(page)

            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Charlyzon Forensic Report — ${report.caseNumber}"
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Forensic Case Report ${report.caseNumber} (${report.aiPercent}% AI, ${report.humanPercent}% Human) generated by CHARLYZON AI SUPER DETECTOR."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share PDF Report (Teacher / Police)"))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No app available to share PDF report.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Could not generate PDF report: ${e.localizedMessage ?: "error"}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun drawReportPage(canvas: Canvas, report: ForensicReportInput) {
        val navy = Color.rgb(4, 10, 24)
        val cardNavy = Color.rgb(14, 31, 66)
        val gold = Color.rgb(212, 160, 23)
        val brightGold = Color.rgb(255, 201, 74)
        val green = Color.rgb(20, 168, 105)
        val coral = Color.rgb(220, 48, 78)
        val amber = Color.rgb(217, 138, 0)
        val darkText = Color.rgb(20, 32, 52)
        val mutedText = Color.rgb(92, 108, 130)
        val lightBg = Color.rgb(248, 246, 240)

        val verdictColor = when {
            report.isPhoneFormatOnly -> amber
            report.verdictLabel.contains("VERDICT: REAL") -> green
            report.verdictLabel.contains("SUSPICIOUS") -> amber
            else -> coral
        }
        val confidenceLevel = when {
            report.confidencePercent >= 85 -> "HIGH"
            report.confidencePercent >= 60 -> "MEDIUM"
            else -> "LOW"
        }

        // Clean white printable background
        canvas.drawColor(Color.WHITE)

        // Header Banner (Dark Blue + Royal Gold)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, headerPaint)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = brightGold }
        canvas.drawRect(0f, 108f, PAGE_WIDTH.toFloat(), 115f, accentBar)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = brightGold
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CHARLYZON AI SUPER DETECTOR • FORENSIC LAB", MARGIN, 38f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("OFFICIAL FORENSIC CASE REPORT", MARGIN, 66f, titlePaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(218, 228, 245)
            textSize = 11f
        }
        canvas.drawText("${report.caseNumber}   •   Generated: ${report.timestampLabel}", MARGIN, 90f, metaPaint)

        var y = 140f
        val contentWidth = PAGE_WIDTH - (MARGIN * 2)

        // Verdict & AI/Human Split Box
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lightBg }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = verdictColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val boxRect = RectF(MARGIN, y, MARGIN + contentWidth, y + 118f)
        canvas.drawRoundRect(boxRect, 10f, 10f, boxPaint)
        canvas.drawRoundRect(boxRect, 10f, 10f, strokePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("FORENSIC VERDICT   •   CONFIDENCE: $confidenceLevel (${report.confidencePercent}%)", MARGIN + 16f, y + 24f, labelPaint)

        val verdictPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = verdictColor
            textSize = 17.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(report.verdictLabel, MARGIN + 16f, y + 49f, verdictPaint)

        val splitText = if (report.isPhoneFormatOnly) {
            "Phone format check only — owner identity cannot be verified."
        } else {
            "Score: ${report.aiPercent}% AI / Fake, ${report.humanPercent}% Real / Human"
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(splitText, MARGIN + 16f, y + 73f, bodyBoldPaint)

        // Dual progress bar
        if (!report.isPhoneFormatOnly) {
            val barLeft = MARGIN + 16f
            val barTop = y + 84f
            val barWidth = contentWidth - 32f
            val barHeight = 14f
            val aiWidth = barWidth * (report.aiPercent / 100f)

            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = green }
            canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barWidth, barTop + barHeight), 6f, 6f, trackPaint)
            if (aiWidth > 2f) {
                val aiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = coral }
                canvas.drawRoundRect(
                    RectF(barLeft, barTop, barLeft + aiWidth.coerceAtMost(barWidth), barTop + barHeight),
                    6f,
                    6f,
                    aiPaint
                )
            }
        }

        y += 138f

        // Evidence Details
        val sectionTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardNavy
            textSize = 12.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkText
            textSize = 10.5f
        }

        y = drawSectionHeading(canvas, "EVIDENCE DETAILS", y, sectionTitlePaint, gold, contentWidth)
        y = drawWrappedText(canvas, "Type: ${report.mediaTypeLabel}", MARGIN, y, contentWidth, bodyBoldPaint, 15f)
        y = drawWrappedText(canvas, "Checked Item: ${report.title}", MARGIN, y, contentWidth, bodyPaint, 14f)
        y = drawWrappedText(canvas, "Digital Fingerprint (SHA-256): ${report.contentHash.ifBlank { "N/A" }}", MARGIN, y, contentWidth, bodyPaint, 14f)
        y += 12f

        // Key Findings / Reasons (Top 3 Reasons Why)
        y = drawSectionHeading(canvas, "TOP 3 REASONS WHY", y, sectionTitlePaint, gold, contentWidth)
        report.reasons.take(3).forEachIndexed { idx, reason ->
            y = drawWrappedText(canvas, "${idx + 1}. $reason", MARGIN, y, contentWidth, bodyPaint, 14f)
            y += 2f
        }
        y += 10f

        // Matched Forensic Signs
        if (report.signsMatched.isNotEmpty()) {
            y = drawSectionHeading(canvas, "AFRICAN & GLOBAL FORENSIC SIGNS MATCHED", y, sectionTitlePaint, amber, contentWidth)
            y = drawWrappedText(canvas, report.signsMatched.joinToString("  •  "), MARGIN, y, contentWidth, bodyPaint, 14f)
            y += 10f
        }

        // Metadata & Watermark Check
        y = drawSectionHeading(canvas, "METADATA & WATERMARK CHECK", y, sectionTitlePaint, gold, contentWidth)
        y = drawWrappedText(canvas, "Watermark: ${report.watermarkStatus}", MARGIN, y, contentWidth, bodyPaint, 14f)
        y = drawWrappedText(canvas, report.metadataSummary, MARGIN, y, contentWidth, bodyPaint, 14f)
        y += 10f

        // Recommended Safe Action
        y = drawSectionHeading(canvas, "SAFE NEXT STEP (FOR TEACHER / POLICE / USER)", y, sectionTitlePaint, green, contentWidth)
        y = drawWrappedText(canvas, report.safetyAdvice, MARGIN, y, contentWidth, bodyBoldPaint, 14.5f)

        // Footer Disclaimer
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 222, 236)
            strokeWidth = 1f
        }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 74f, MARGIN + contentWidth, PAGE_HEIGHT - 74f, dividerPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedText
            textSize = 9f
        }
        canvas.drawText(
            "Note: This automated forensic screening report assists teachers, police, parents, and investigators.",
            MARGIN,
            PAGE_HEIGHT - 56f,
            footerPaint
        )
        canvas.drawText(
            "Always combine with official verification. Privacy: Picked media files are not stored or shared.",
            MARGIN,
            PAGE_HEIGHT - 42f,
            footerPaint
        )
        canvas.drawText(
            "Support: ${AfricanForensicCatalog.ADMIN_SUPPORT_EMAIL}  •  Owner: Charlyzon",
            MARGIN,
            PAGE_HEIGHT - 28f,
            footerPaint
        )
    }

    private fun drawSectionHeading(
        canvas: Canvas,
        title: String,
        startY: Float,
        paint: Paint,
        lineColor: Int,
        width: Float
    ): Float {
        canvas.drawText(title, MARGIN, startY, paint)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lineColor
            strokeWidth = 1.5f
        }
        canvas.drawLine(MARGIN, startY + 5f, MARGIN + width, startY + 5f, linePaint)
        return startY + 22f
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = StringBuilder()
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line = StringBuilder(candidate)
            } else {
                canvas.drawText(line.toString(), x, y, paint)
                y += lineHeight
                line = StringBuilder(word)
            }
            if (y > PAGE_HEIGHT - 95f) break
        }
        if (line.isNotEmpty() && y <= PAGE_HEIGHT - 95f) {
            canvas.drawText(line.toString(), x, y, paint)
            y += lineHeight
        }
        return y
    }
}
