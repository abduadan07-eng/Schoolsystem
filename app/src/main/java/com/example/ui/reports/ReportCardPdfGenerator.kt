package com.example.ui.reports

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.ExamResult
import com.example.data.model.SchoolConfig
import com.example.data.model.Student
import com.example.data.repository.SchoolRepository
import com.example.localization.AppStrings
import com.example.ui.components.decodeBase64Bitmap
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ReportCardPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generatePdfBytes(
        context: Context,
        result: ExamResult,
        student: Student?,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ): File? {
        return try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            drawReportCard(context, page.canvas, result, student, schoolConfig, strings)
            doc.finishPage(page)

            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = "Report_${result.studentId}_${result.examId.take(8)}.pdf"
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(reportsDir, safeName)
            FileOutputStream(file).use { out ->
                doc.writeTo(out)
            }
            doc.close()
            file
        } catch (_: Exception) {
            null
        }
    }

    fun saveAndOpenPdf(
        context: Context,
        result: ExamResult,
        student: Student?,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ): Uri? {
        val cacheFile = generatePdfBytes(context, result, student, schoolConfig, strings) ?: return null
        val fileName = "Amal_${result.studentName.replace(" ", "_")}_${result.studentId}.pdf"
        val savedUri = saveToDownloads(context, cacheFile, fileName)
        val openUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(openUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            // Viewer may not exist on minimal emulator; file is still saved in Downloads/AmalSchool
        }
        return savedUri ?: openUri
    }

    fun sharePdf(
        context: Context,
        result: ExamResult,
        student: Student?,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ) {
        val cacheFile = generatePdfBytes(context, result, student, schoolConfig, strings) ?: return
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${result.studentName} - ${result.examName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, strings.share))
    }

    fun printReportCard(
        context: Context,
        result: ExamResult,
        student: Student?,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ) {
        val cacheFile = generatePdfBytes(context, result, student, schoolConfig, strings) ?: return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "${schoolConfig.name} - ${result.studentName}"
        printManager.print(
            jobName,
            object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(cacheFile.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback
                ) {
                    try {
                        FileInputStream(cacheFile).use { input ->
                            FileOutputStream(destination?.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback.onWriteFailed(e.message)
                    }
                }
            },
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .build()
        )
    }

    internal fun saveToDownloads(context: Context, sourceFile: File, displayName: String): Uri? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(
                        MediaStore.MediaColumns.RELATIVE_PATH,
                        "${Environment.DIRECTORY_DOWNLOADS}/AmalSchool"
                    )
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return null
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(sourceFile).use { input -> input.copyTo(out) }
                }
                uri
            } else {
                val dir = File(
                    context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                    "AmalSchool"
                ).apply { mkdirs() }
                val dest = File(dir, displayName)
                sourceFile.copyTo(dest, overwrite = true)
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", dest)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawReportCard(
        context: Context,
        canvas: Canvas,
        result: ExamResult,
        student: Student?,
        config: SchoolConfig,
        strings: AppStrings
    ) {
        val bgPaint = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)

        // Header Wave
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, PAGE_WIDTH.toFloat(), 0f,
                intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF1D4ED8.toInt()),
                null, Shader.TileMode.CLAMP
            )
        }
        val navyWave = Path().apply {
            moveTo(0f, 0f)
            lineTo(PAGE_WIDTH.toFloat(), 0f)
            lineTo(PAGE_WIDTH.toFloat(), 108f)
            quadTo(PAGE_WIDTH * 0.7f, 140f, PAGE_WIDTH * 0.45f, 114f)
            quadTo(PAGE_WIDTH * 0.18f, 88f, 0f, 122f)
            close()
        }
        canvas.drawPath(navyWave, headerPaint)

        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFBBF24.toInt() }
        val goldWave = Path().apply {
            moveTo(0f, 122f)
            quadTo(PAGE_WIDTH * 0.18f, 88f, PAGE_WIDTH * 0.45f, 114f)
            quadTo(PAGE_WIDTH * 0.7f, 140f, PAGE_WIDTH.toFloat(), 108f)
            lineTo(PAGE_WIDTH.toFloat(), 118f)
            quadTo(PAGE_WIDTH * 0.7f, 150f, PAGE_WIDTH * 0.45f, 124f)
            quadTo(PAGE_WIDTH * 0.18f, 98f, 0f, 132f)
            close()
        }
        canvas.drawPath(goldWave, goldPaint)

        // School Logo
        try {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.school_logo)
            if (rawLogo != null) {
                val logoScaled = Bitmap.createScaledBitmap(rawLogo, 62, 62, true)
                val path = Path().apply { addCircle(61f, 55f, 31f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(path)
                canvas.drawBitmap(logoScaled, 30f, 24f, null)
                canvas.restore()
                val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    color = 0xFFFBBF24.toInt()
                    strokeWidth = 2.5f
                }
                canvas.drawCircle(61f, 55f, 31f, ring)
            }
        } catch (_: Exception) {}

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(config.name.uppercase(), 108f, 48f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFEF3C7.toInt()
            textSize = 11f
        }
        canvas.drawText(config.motto, 108f, 66f, subPaint)
        canvas.drawText("${config.academicYear}  •  ${config.phone}", 108f, 83f, subPaint)

        // Floating Header Pill
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFD97706.toInt() }
        val pillRect = RectF(180f, 118f, 415f, 144f)
        canvas.drawRoundRect(pillRect, 13f, 13f, pillPaint)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(strings.examResultReportHeader, 297.5f, 135f, pillText)

        // Student Info Box & Photo
        val stuBmp = decodeBase64Bitmap(student?.photoUrl.orEmpty())
        if (stuBmp != null) {
            val scaled = Bitmap.createScaledBitmap(stuBmp, 66, 66, true)
            val clip = Path().apply { addCircle(65f, 198f, 33f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clip)
            canvas.drawBitmap(scaled, 32f, 165f, null)
            canvas.restore()
        } else {
            val avBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE0F2FE.toInt() }
            canvas.drawCircle(65f, 198f, 33f, avBg)
        }
        val goldBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFFFBBF24.toInt()
            strokeWidth = 3f
        }
        canvas.drawCircle(65f, 198f, 33f, goldBorder)

        val infoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE0F2FE.toInt() }
        canvas.drawRoundRect(RectF(112f, 162f, 470f, 232f), 12f, 12f, infoBg)
        val textDark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0F172A.toInt()
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textMuted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF334155.toInt()
            textSize = 11f
        }
        canvas.drawText(result.studentName, 126f, 185f, textDark)
        canvas.drawText("ID: ${result.studentId}   •   ${result.className}", 126f, 204f, textMuted)
        canvas.drawText(result.examName, 126f, 221f, textMuted)

        // Position Badge
        val medalColor = when (result.position) {
            1L -> 0xFFD97706.toInt()
            2L -> 0xFF64748B.toInt()
            3L -> 0xFFB45309.toInt()
            else -> 0xFF1E3A8A.toInt()
        }
        val medalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = medalColor }
        canvas.drawCircle(526f, 196f, 30f, medalPaint)
        val rankText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("#${result.position}", 526f, 201f, rankText)

        // Marks Table
        var y = 258f
        val tableHeaderBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1E3A8A.toInt() }
        canvas.drawRoundRect(RectF(32f, y, 563f, y + 30f), 8f, 8f, tableHeaderBg)
        val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("#", 46f, y + 19f, thPaint)
        canvas.drawText(strings.subjectCol, 80f, y + 19f, thPaint)
        canvas.drawText(strings.marksCol, 420f, y + 19f, thPaint)
        canvas.drawText(strings.gradeCol, 505f, y + 19f, thPaint)
        y += 32f

        val rowAlt = Paint().apply { color = 0xFFF8FAFC.toInt() }
        val linePaint = Paint().apply { color = 0xFFDBEAFE.toInt(); strokeWidth = 1f }
        val rowText = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0F172A.toInt(); textSize = 11.5f }

        result.subjectMarks.entries.forEachIndexed { idx, (subject, mark) ->
            if (idx % 2 == 1) {
                canvas.drawRect(32f, y, 563f, y + 28f, rowAlt)
            }
            val grade = SchoolConfig.computeGrade(mark, config.gradingScale)
            canvas.drawText("${idx + 1}", 46f, y + 18f, rowText)
            canvas.drawText(subject, 80f, y + 18f, rowText)
            canvas.drawText(String.format("%.1f", mark), 425f, y + 18f, rowText)
            canvas.drawText(grade, 512f, y + 18f, rowText)
            canvas.drawLine(32f, y + 28f, 563f, y + 28f, linePaint)
            y += 28f
        }

        y += 18f
        // 3 Metric Cards
        val cardW = (531f - 20f) / 3f
        val metrics = listOf(
            Triple(strings.totalMarksLabel, "${result.totalObtained.toInt()}/${result.totalMax.toInt()}", 0xFFE0F2FE.toInt()),
            Triple(strings.averageLabel, "${String.format("%.1f", result.percentage)}% (${result.grade})", 0xFFECFDF5.toInt()),
            Triple(strings.positionLabel, strings.positionLabelText(result.position), 0xFFF5F3FF.toInt())
        )
        metrics.forEachIndexed { idx, (lbl, valStr, bgCol) ->
            val left = 32f + idx * (cardW + 10f)
            val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgCol }
            canvas.drawRoundRect(RectF(left, y, left + cardW, y + 54f), 10f, 10f, cardPaint)
            val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0F172A.toInt()
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF334155.toInt()
                textSize = 10f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(valStr, left + cardW / 2f, y + 25f, valPaint)
            canvas.drawText(lbl, left + cardW / 2f, y + 42f, lblPaint)
        }

        // Teacher's Reply Box
        y += 72f
        val replyBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFBEB.toInt() }
        canvas.drawRoundRect(RectF(32f, y, 563f, y + 72f), 10f, 10f, replyBg)
        val remark = result.teacherRemarks.ifBlank { strings.autoRemarkForPercentage(result.percentage) }
        val rTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFB45309.toInt()
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(strings.teachersReplyLabel, 46f, y + 20f, rTitle)
        canvas.drawText(remark.take(88), 46f, y + 40f, textMuted)

        // Bottom Footer Wave + Date + Stamp
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1E3A8A.toInt() }
        val footerPath = Path().apply {
            moveTo(0f, 775f)
            quadTo(PAGE_WIDTH * 0.5f, 750f, PAGE_WIDTH.toFloat(), 778f)
            lineTo(PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat())
            lineTo(0f, PAGE_HEIGHT.toFloat())
            close()
        }
        canvas.drawPath(footerPath, footerPaint)

        val dateBadge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(32f, 788f, 220f, 816f), 14f, 14f, dateBadge)
        canvas.drawText("${strings.reportDateLabel}: ${SchoolRepository.todayIsoDate()}", 44f, 806f, textMuted)

        val stampBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawCircle(526f, 792f, 28f, stampBg)
        val stampRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFF1E3A8A.toInt()
            strokeWidth = 2f
        }
        canvas.drawCircle(526f, 792f, 28f, stampRing)
        val stampText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF1E3A8A.toInt()
            textSize = 7.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("AMAL", 526f, 790f, stampText)
        canvas.drawText("SCHOOL", 526f, 800f, stampText)
    }
}
