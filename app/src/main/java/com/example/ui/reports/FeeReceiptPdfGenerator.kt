package com.example.ui.reports

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.FeePayment
import com.example.data.model.PaymentStatus
import com.example.data.model.SchoolConfig
import com.example.localization.AppStrings
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object FeeReceiptPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generatePdfFile(
        context: Context,
        payment: FeePayment,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ): File? {
        return try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            drawReceipt(context, page.canvas, payment, schoolConfig, strings)
            doc.finishPage(page)

            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = "Receipt_${payment.receiptNo.ifBlank { payment.studentId }}.pdf"
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(reportsDir, safeName)
            FileOutputStream(file).use { doc.writeTo(it) }
            doc.close()
            file
        } catch (_: Exception) {
            null
        }
    }

    fun saveAndOpenPdf(
        context: Context,
        payment: FeePayment,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ): Uri? {
        val file = generatePdfFile(context, payment, schoolConfig, strings) ?: return null
        val savedUri = ReportCardPdfGenerator.saveToDownloads(
            context,
            file,
            "Receipt_${payment.studentId}_${payment.receiptNo.ifBlank { "draft" }}.pdf"
        )
        val openUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(openUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
        return savedUri ?: openUri
    }

    fun sharePdf(
        context: Context,
        payment: FeePayment,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ) {
        val file = generatePdfFile(context, payment, schoolConfig, strings) ?: return
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${strings.feeReceiptHeader} - ${payment.studentName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, strings.share))
    }

    fun printReceipt(
        context: Context,
        payment: FeePayment,
        schoolConfig: SchoolConfig,
        strings: AppStrings
    ) {
        val file = generatePdfFile(context, payment, schoolConfig, strings) ?: return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        printManager.print(
            "Receipt - ${payment.studentName}",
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
                    val info = PrintDocumentInfo.Builder(file.name)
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
                        FileInputStream(file).use { input ->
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
            PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4).build()
        )
    }

    private fun drawReceipt(
        context: Context,
        canvas: Canvas,
        payment: FeePayment,
        config: SchoolConfig,
        strings: AppStrings
    ) {
        val bg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bg)

        val navy = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1E3A8A.toInt() }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 110f, navy)
        val goldLine = Paint().apply { color = 0xFFFBBF24.toInt() }
        canvas.drawRect(0f, 110f, PAGE_WIDTH.toFloat(), 116f, goldLine)

        try {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.school_logo)
            if (rawLogo != null) {
                val scaled = Bitmap.createScaledBitmap(rawLogo, 58, 58, true)
                val clip = Path().apply { addCircle(60f, 55f, 29f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(clip)
                canvas.drawBitmap(scaled, 31f, 26f, null)
                canvas.restore()
            }
        } catch (_: Exception) {}

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(config.name.uppercase(), 106f, 50f, titlePaint)
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFBBF24.toInt()
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(strings.feeReceiptHeader, 106f, 72f, subPaint)

        // Stamp
        val stampColor = when (payment.status) {
            PaymentStatus.PAID.name -> 0xFF059669.toInt()
            PaymentStatus.PARTIALLY_PAID.name -> 0xFFB45309.toInt()
            else -> 0xFFDC2626.toInt()
        }
        val stampLabel = when (payment.status) {
            PaymentStatus.PAID.name -> strings.paidStamp
            PaymentStatus.PARTIALLY_PAID.name -> strings.partialStamp
            else -> strings.unpaidStamp
        }
        val stampFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = stampColor }
        canvas.drawRoundRect(RectF(430f, 36f, 560f, 72f), 18f, 18f, stampFill)
        val stampTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(stampLabel, 495f, 59f, stampTxt)

        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0F172A.toInt()
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val muted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF334155.toInt()
            textSize = 12f
        }

        canvas.drawText("${strings.receiptNoLabel}: ${payment.receiptNo.ifBlank { "PENDING" }}", 36f, 152f, dark)
        canvas.drawText("${strings.date}: ${payment.paymentDate.ifBlank { "-" }}", 410f, 152f, muted)

        val box = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE0F2FE.toInt() }
        canvas.drawRoundRect(RectF(36f, 174f, 559f, 256f), 12f, 12f, box)
        canvas.drawText(payment.studentName, 52f, 202f, dark)
        canvas.drawText("ID: ${payment.studentId}  •  ${payment.className}", 52f, 224f, muted)
        canvas.drawText(payment.feeName, 52f, 244f, muted)

        val tblBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFFDBEAFE.toInt()
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(RectF(36f, 280f, 559f, 412f), 12f, 12f, tblBorder)
        canvas.drawText(strings.totalBilled, 54f, 314f, muted)
        canvas.drawText("$${String.format("%.2f", payment.amount)}", 460f, 314f, dark)
        canvas.drawText(strings.totalPaid, 54f, 354f, muted)
        canvas.drawText("$${String.format("%.2f", payment.amountPaid)}", 460f, 354f, dark)
        canvas.drawText(strings.balanceRemaining, 54f, 394f, muted)
        canvas.drawText("$${String.format("%.2f", payment.balance)}", 460f, 394f, dark)

        // Paid Seal
        val sealRing = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = stampColor
            strokeWidth = 3f
        }
        canvas.drawCircle(495f, 500f, 44f, sealRing)
        val sealTxt = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stampColor
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(stampLabel, 495f, 498f, sealTxt)
        canvas.drawText("AMAL SCHOOL", 495f, 514f, sealTxt)
    }
}
