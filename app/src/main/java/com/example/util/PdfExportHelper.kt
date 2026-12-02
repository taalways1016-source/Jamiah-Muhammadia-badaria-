package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.FeeRecord
import com.example.data.model.SubjectMark
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class MarksheetPdfData(
    val instituteName: String,
    val examName: String,
    val academicYear: String,
    val studentName: String,
    val fatherName: String,
    val rollNumber: String,
    val className: String,
    val subjectMarks: List<SubjectMark>,
    val totalMarks: Double,
    val obtainedMarks: Double,
    val percentage: Double,
    val grade: String,
    val passFailStatus: String,
    val urduDivision: String = "",
    val district: String = "",
    val sessionName: String = "",
)

object PdfExportHelper {

    fun generateAndShareMarksheet(context: Context, data: MarksheetPdfData): Result<Uri> = runCatching {
        val doc = buildSingleMarksheetPdf(context, data)
        val safeRoll = data.rollNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val fileName = "ResultCard_${safeRoll}_${System.currentTimeMillis()}.pdf"
        val uri = saveAndGetShareUri(context, doc, fileName, mimeType = "application/pdf")
        doc.close()
        openOrShareFile(context, uri, "application/pdf", "Result Card - ${data.studentName}")
        uri
    }

    /**
     * Generates print-ready individual Official Urdu Result Card PDFs for every student in [cards],
     * bundles them into a single ZIP file, saves it cleanly, and returns/shares the ZIP Uri.
     */
    fun generateAndShareClassResultCardsZip(
        context: Context,
        examName: String,
        className: String,
        cards: List<MarksheetPdfData>,
    ): Result<Uri> = runCatching {
        val zipFile = createClassResultCardsZipFile(context, examName, className, cards).getOrThrow()
        copyToPublicDownloads(context, zipFile, zipFile.name, "application/zip")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", zipFile)
        openOrShareFile(context, uri, "application/zip", "Result Cards ZIP - $className ($examName)")
        uri
    }

    fun createClassResultCardsZipFile(
        context: Context,
        examName: String,
        className: String,
        cards: List<MarksheetPdfData>,
    ): Result<File> = runCatching {
        require(cards.isNotEmpty()) { "No finalized result cards available to export." }
        val safeExam = examName.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Exam" }
        val safeClass = className.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "Class" }
        val zipFileName = "Jamiah_${safeClass}_${safeExam}_${System.currentTimeMillis()}.zip"

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val zipFile = File(dir, zipFileName)
        val usedNames = mutableSetOf<String>()

        ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
            cards.forEachIndexed { idx, card ->
                val doc = buildSingleMarksheetPdf(context, card)
                val baseRoll = card.rollNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
                val baseName = card.studentName.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24)
                var entryName = "ResultCard_${baseRoll}_${baseName}.pdf"
                if (!usedNames.add(entryName)) {
                    entryName = "ResultCard_${baseRoll}_${idx + 1}.pdf"
                    usedNames.add(entryName)
                }
                zos.putNextEntry(ZipEntry(entryName))
                doc.writeTo(zos)
                zos.closeEntry()
                doc.close()
            }
        }
        zipFile
    }

    fun createSingleMarksheetPdfFile(context: Context, data: MarksheetPdfData): Result<File> = runCatching {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeRoll = data.rollNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val file = File(dir, "ResultCard_${safeRoll}.pdf")
        val doc = buildSingleMarksheetPdf(context, data)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        file
    }

    fun generateAndShareFeeReceipt(context: Context, instituteName: String, fee: FeeRecord): Result<Uri> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawFeeReceipt(context, page.canvas, instituteName, fee)
        doc.finishPage(page)

        val safeRoll = fee.rollNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val fileName = "FeeReceipt_${safeRoll}_${System.currentTimeMillis()}.pdf"
        val uri = saveAndGetShareUri(context, doc, fileName, mimeType = "application/pdf")
        doc.close()
        openOrShareFile(context, uri, "application/pdf", "Fee Receipt - ${fee.studentName}")
        uri
    }

    private fun buildSingleMarksheetPdf(context: Context, data: MarksheetPdfData): PdfDocument {
        val doc = PdfDocument()
        // A4 at crisp 144 DPI (~2x PDF points) scaled onto 595x842 points -> high-resolution vector+bitmap render
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawOfficialUrduResultCard(context, page.canvas, data)
        doc.finishPage(page)
        return doc
    }

    private fun saveAndGetShareUri(
        context: Context,
        doc: PdfDocument,
        fileName: String,
        mimeType: String,
    ): Uri {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val cacheFile = File(dir, fileName)
        FileOutputStream(cacheFile).use { out ->
            doc.writeTo(out)
        }
        copyToPublicDownloads(context, cacheFile, fileName, mimeType)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            cacheFile
        )
    }

    private fun copyToPublicDownloads(
        context: Context,
        sourceFile: File,
        fileName: String,
        mimeType: String,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/JamiahBadaria")
                }
                val resolver = context.contentResolver
                val downloadUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (downloadUri != null) {
                    resolver.openOutputStream(downloadUri)?.use { out ->
                        sourceFile.inputStream().use { it.copyTo(out) }
                    }
                }
            }
        }
    }

    private fun openOrShareFile(context: Context, uri: Uri, mimeType: String, title: String) {
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mimeType)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            },
            title
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            if (mimeType == "application/pdf" && viewIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(viewIntent)
            } else {
                context.startActivity(chooser)
            }
        } catch (_: Exception) {
            context.startActivity(chooser)
        }
    }

    private fun loadUrduTypeface(context: Context): Typeface {
        return runCatching {
            ResourcesCompat.getFont(context, R.font.noto_nastaliq_urdu)
        }.getOrNull() ?: Typeface.create(Typeface.SERIF, Typeface.NORMAL)
    }

    private fun loadUrduBoldTypeface(context: Context): Typeface {
        return Typeface.create(loadUrduTypeface(context), Typeface.BOLD)
    }

    private fun drawUrduCenteredText(
        canvas: Canvas,
        text: String,
        rect: RectF,
        paint: TextPaint,
    ) {
        val widthInt = rect.width().toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, widthInt)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()
        canvas.save()
        val dy = rect.top + ((rect.height() - layout.height) / 2f).coerceAtLeast(0f)
        canvas.translate(rect.left, dy)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawRtlText(
        canvas: Canvas,
        text: String,
        rect: RectF,
        paint: TextPaint,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_OPPOSITE,
    ) {
        val widthInt = rect.width().toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, widthInt)
            .setAlignment(alignment)
            .setIncludePad(false)
            .setMaxLines(2)
            .build()
        canvas.save()
        val dy = rect.top + ((rect.height() - layout.height) / 2f).coerceAtLeast(0f)
        canvas.translate(rect.left, dy)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawOfficialUrduResultCard(context: Context, canvas: Canvas, data: MarksheetPdfData) {
        val emerald = Color.rgb(7, 74, 34)
        val darkEmerald = Color.rgb(3, 48, 21)
        val gold = Color.rgb(212, 175, 55)
        val borderGold = Color.rgb(196, 151, 43)
        val creamLight = Color.rgb(253, 248, 225)
        val creamAlt = Color.rgb(246, 236, 197)
        val darkInk = Color.rgb(20, 24, 18)
        val goldText = Color.rgb(247, 220, 114)
        val failRed = Color.rgb(179, 38, 30)

        val urduType = loadUrduTypeface(context)
        val urduBoldType = loadUrduBoldTypeface(context)
        val latinBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val latinReg = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)

        // Cream parchment background
        canvas.drawColor(creamLight)

        val pageW = 595f
        val pageH = 842f
        val margin = 12f
        val contentLeft = margin + 10f
        val contentRight = pageW - margin - 10f
        val contentW = contentRight - contentLeft

        // Outer ornamental border
        canvas.drawRoundRect(
            RectF(margin, margin, pageW - margin, pageH - margin),
            12f, 12f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold
                style = Paint.Style.STROKE
                strokeWidth = 3f
            }
        )
        canvas.drawRoundRect(
            RectF(margin + 3.5f, margin + 3.5f, pageW - margin - 3.5f, pageH - margin - 3.5f),
            10f, 10f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = emerald
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            }
        )

        // Exact Official Top Header Artwork (1199 x 308 aspect ratio)
        val headerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.result_card_header_bg)
        val headerH = if (headerBitmap != null) {
            val aspect = headerBitmap.height.toFloat() / headerBitmap.width.toFloat()
            val h = (pageW - margin * 2f) * aspect
            val dst = RectF(margin + 2f, margin + 2f, pageW - margin - 2f, margin + 2f + h)
            canvas.drawBitmap(headerBitmap, Rect(0, 0, headerBitmap.width, headerBitmap.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
            h
        } else {
            145f
        }

        // Exact Official Footer Artwork + Principal Signature at bottom
        val footerBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.result_card_footer_bg)
        val footerH = if (footerBitmap != null) {
            val aspect = footerBitmap.height.toFloat() / footerBitmap.width.toFloat()
            val w = pageW - margin * 2f - 4f
            val h = w * aspect
            val dst = RectF(margin + 2f, pageH - margin - 2f - h, pageW - margin - 2f, pageH - margin - 2f)
            canvas.drawBitmap(footerBitmap, Rect(0, 0, footerBitmap.width, footerBitmap.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
            h
        } else {
            76f
        }

        // Draw exact untouched Principal Signature image above Principal badge on the bottom-right
        val sigBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.img_principal_signature)
        if (sigBitmap != null) {
            val sigW = 104f
            val sigH = sigW * (sigBitmap.height.toFloat() / sigBitmap.width.toFloat())
            val sigRight = pageW - margin - 24f
            val sigBottom = pageH - margin - footerH * 0.56f
            val sigDst = RectF(sigRight - sigW, sigBottom - sigH, sigRight, sigBottom)
            canvas.drawBitmap(sigBitmap, Rect(0, 0, sigBitmap.width, sigBitmap.height), sigDst, Paint(Paint.FILTER_BITMAP_FLAG))
        }

        // Student Info Box
        var cursorY = margin + headerH + 8f
        val infoBoxH = 74f
        val infoRect = RectF(contentLeft, cursorY, contentRight, cursorY + infoBoxH)
        canvas.drawRoundRect(infoRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(252, 246, 217) })
        canvas.drawRoundRect(infoRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderGold
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        })

        // Center divider inside info box
        val midX = (contentLeft + contentRight) / 2f
        canvas.drawLine(
            midX, cursorY + 10f, midX, cursorY + infoBoxH - 10f,
            Paint().apply { color = darkInk; strokeWidth = 1.4f }
        )

        val infoLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = 11.5f
            typeface = urduBoldType
        }
        val infoValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = 11.5f
            typeface = urduType
        }
        val infoLatinPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = 11.5f
            typeface = latinBold
        }

        val rowStep = 22f
        val rightColLabelLeft = contentRight - 58f
        val rightColValRight = rightColLabelLeft - 4f
        val rightColValLeft = midX + 8f

        val leftColLabelLeft = midX - 68f
        val leftColValRight = leftColLabelLeft - 4f
        val leftColValLeft = contentLeft + 8f

        // Info Row 1: نام (Right) | والد کا نام (Left)
        drawRtlText(canvas, "نام:", RectF(rightColLabelLeft, cursorY + 5f, contentRight - 8f, cursorY + 25f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.studentName, RectF(rightColValLeft, cursorY + 5f, rightColValRight, cursorY + 25f), infoValPaint, Layout.Alignment.ALIGN_OPPOSITE)

        drawRtlText(canvas, "والد کا نام:", RectF(leftColLabelLeft, cursorY + 5f, midX - 8f, cursorY + 25f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.fatherName, RectF(leftColValLeft, cursorY + 5f, leftColValRight, cursorY + 25f), infoValPaint, Layout.Alignment.ALIGN_OPPOSITE)

        // Info Row 2: امتحان (Right) | رول نمبر (Left)
        val r2Y = cursorY + 5f + rowStep
        drawRtlText(canvas, "امتحان:", RectF(rightColLabelLeft, r2Y, contentRight - 8f, r2Y + 20f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.sessionName.ifBlank { data.examName }, RectF(rightColValLeft, r2Y, rightColValRight, r2Y + 20f), infoValPaint, Layout.Alignment.ALIGN_OPPOSITE)

        drawRtlText(canvas, "رول نمبر:", RectF(leftColLabelLeft, r2Y, midX - 8f, r2Y + 20f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.rollNumber, RectF(leftColValLeft, r2Y, leftColValRight, r2Y + 20f), infoLatinPaint, Layout.Alignment.ALIGN_OPPOSITE)

        // Info Row 3: ضلع (Right) | جماعت (Left)
        val r3Y = cursorY + 5f + rowStep * 2f
        drawRtlText(canvas, "ضلع:", RectF(rightColLabelLeft, r3Y, contentRight - 8f, r3Y + 20f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.district.ifBlank { data.academicYear }, RectF(rightColValLeft, r3Y, rightColValRight, r3Y + 20f), infoValPaint, Layout.Alignment.ALIGN_OPPOSITE)

        drawRtlText(canvas, "جماعت:", RectF(leftColLabelLeft, r3Y, midX - 8f, r3Y + 20f), infoLabelPaint, Layout.Alignment.ALIGN_NORMAL)
        drawRtlText(canvas, data.className, RectF(leftColValLeft, r3Y, leftColValRight, r3Y + 20f), infoValPaint, Layout.Alignment.ALIGN_OPPOSITE)

        // Dynamic Marks Table + Totals + Badges sized cleanly above footer
        cursorY += infoBoxH + 10f
        val availableFooterTop = pageH - margin - footerH - 36f
        val summaryAndBadgesHeight = 148f
        val maxTableH = (availableFooterTop - cursorY - summaryAndBadgesHeight).coerceAtLeast(160f)

        val subjects = data.subjectMarks
        val tableHeaderH = 26f
        val rowCount = subjects.size.coerceAtLeast(1)
        val idealRowH = ((maxTableH - tableHeaderH) / rowCount).coerceIn(18f, 28f)
        val tableH = tableHeaderH + idealRowH * rowCount

        // Column X boundaries (L -> R: فیصد | حاصل کردہ نمبر | کل نمبر | مضمون)
        val colPctLeft = contentLeft
        val colPctRight = contentLeft + contentW * 0.21f
        val colObtRight = colPctRight + contentW * 0.25f
        val colMaxRight = colObtRight + contentW * 0.19f
        val colSubRight = contentRight

        // Emerald Header Gradient
        val emeraldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(contentLeft, cursorY, contentLeft, cursorY + tableHeaderH, emerald, darkEmerald, Shader.TileMode.CLAMP)
        }
        canvas.drawRoundRect(RectF(contentLeft, cursorY, contentRight, cursorY + tableHeaderH), 6f, 6f, emeraldPaint)

        val thPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11.5f
            typeface = urduBoldType
        }
        drawUrduCenteredText(canvas, "فیصد", RectF(colPctLeft, cursorY, colPctRight, cursorY + tableHeaderH), thPaint)
        drawUrduCenteredText(canvas, "حاصل کردہ نمبر", RectF(colPctRight, cursorY, colObtRight, cursorY + tableHeaderH), thPaint)
        drawUrduCenteredText(canvas, "کل نمبر", RectF(colObtRight, cursorY, colMaxRight, cursorY + tableHeaderH), thPaint)
        drawUrduCenteredText(canvas, "مضمون", RectF(colMaxRight, cursorY, colSubRight, cursorY + tableHeaderH), thPaint)

        var rowY = cursorY + tableHeaderH
        val rowTextFontSize = if (rowCount > 9) 9.5f else 11f
        val cellUrduPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = rowTextFontSize
            typeface = urduBoldType
        }
        val cellNumPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = if (rowCount > 9) 10f else 11.5f
            typeface = latinReg
        }
        val cellFailNumPaint = TextPaint(cellNumPaint).apply {
            color = failRed
            typeface = latinBold
        }
        val gridLinePaint = Paint().apply {
            color = borderGold
            strokeWidth = 0.9f
        }

        subjects.forEachIndexed { idx, sub ->
            val rowBg = if (idx % 2 == 0) creamLight else creamAlt
            canvas.drawRect(contentLeft, rowY, contentRight, rowY + idealRowH, Paint().apply { color = rowBg })

            val pct = if (sub.totalMarks > 0.0) (sub.obtainedMarks / sub.totalMarks) * 100.0 else 0.0
            val passedSub = sub.isEntered && sub.obtainedMarks >= sub.passingMarks

            drawUrduCenteredText(
                canvas,
                if (sub.isEntered) String.format(Locale.US, "%.2f%%", pct) else "—",
                RectF(colPctLeft, rowY, colPctRight, rowY + idealRowH),
                cellNumPaint
            )
            drawUrduCenteredText(
                canvas,
                if (sub.isEntered) formatNumber(sub.obtainedMarks) else "—",
                RectF(colPctRight, rowY, colObtRight, rowY + idealRowH),
                if (!sub.isEntered || passedSub) cellNumPaint else cellFailNumPaint
            )
            drawUrduCenteredText(
                canvas,
                formatNumber(sub.totalMarks),
                RectF(colObtRight, rowY, colMaxRight, rowY + idealRowH),
                cellNumPaint
            )
            drawUrduCenteredText(
                canvas,
                sub.urduName.ifBlank { sub.subjectName },
                RectF(colMaxRight + 2f, rowY, colSubRight - 2f, rowY + idealRowH),
                cellUrduPaint
            )
            rowY += idealRowH
            canvas.drawLine(contentLeft, rowY, contentRight, rowY, gridLinePaint)
        }

        // Vertical column lines + outer table border
        listOf(colPctRight, colObtRight, colMaxRight).forEach { vx ->
            canvas.drawLine(vx, cursorY, vx, cursorY + tableH, gridLinePaint)
        }
        canvas.drawRoundRect(
            RectF(contentLeft, cursorY, contentRight, cursorY + tableH),
            6f, 6f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = borderGold
                style = Paint.Style.STROKE
                strokeWidth = 1.4f
            }
        )

        // Totals Summary Bar (Emerald)
        val totY = cursorY + tableH + 8f
        val totH = 52f
        val totRect = RectF(contentLeft, totY, contentRight, totY + totH)
        canvas.drawRoundRect(
            totRect, 8f, 8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(contentLeft, totY, contentLeft, totY + totH, emerald, darkEmerald, Shader.TileMode.CLAMP)
            }
        )
        canvas.drawRoundRect(
            totRect, 8f, 8f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold
                style = Paint.Style.STROKE
                strokeWidth = 1.6f
            }
        )
        val tCol1 = contentLeft + contentW / 3f
        val tCol2 = contentLeft + (contentW * 2f) / 3f
        canvas.drawLine(contentLeft, totY + 24f, contentRight, totY + 24f, Paint().apply { color = gold; strokeWidth = 1f })
        canvas.drawLine(tCol1, totY, tCol1, totY + totH, Paint().apply { color = gold; strokeWidth = 1f })
        canvas.drawLine(tCol2, totY, tCol2, totY + totH, Paint().apply { color = gold; strokeWidth = 1f })

        val totLabelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 11.5f
            typeface = urduBoldType
        }
        val totValPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 14f
            typeface = latinBold
        }

        drawUrduCenteredText(canvas, "فیصد", RectF(contentLeft, totY, tCol1, totY + 24f), totLabelPaint)
        drawUrduCenteredText(canvas, "حاصل کردہ نمبر", RectF(tCol1, totY, tCol2, totY + 24f), totLabelPaint)
        drawUrduCenteredText(canvas, "کل نمبر", RectF(tCol2, totY, contentRight, totY + 24f), totLabelPaint)

        drawUrduCenteredText(canvas, String.format(Locale.US, "%.2f%%", data.percentage), RectF(contentLeft, totY + 24f, tCol1, totY + totH), totValPaint)
        drawUrduCenteredText(canvas, formatNumber(data.obtainedMarks), RectF(tCol1, totY + 24f, tCol2, totY + totH), totValPaint)
        drawUrduCenteredText(canvas, formatNumber(data.totalMarks), RectF(tCol2, totY + 24f, contentRight, totY + totH), totValPaint)

        // Result Status & Division Pills
        val pillY = totY + totH + 12f
        val pillH = 38f
        val isPass = data.passFailStatus.equals("Pass", ignoreCase = true)
        val statusUrdu = when {
            data.passFailStatus.equals("Incomplete", ignoreCase = true) -> "نامکمل"
            isPass -> "پاس"
            else -> "فیل"
        }
        val divUrdu = data.urduDivision.ifBlank {
            when {
                !isPass -> "فیل"
                data.percentage >= 85.0 -> "ممتاز"
                data.percentage >= 70.0 -> "اول"
                data.percentage >= 55.0 -> "دوم"
                else -> "سوم"
            }
        }

        // Left pill: درجہ : اول
        val gradeRect = RectF(contentLeft + 24f, pillY, midX - 8f, pillY + pillH)
        canvas.drawRoundRect(
            gradeRect, 19f, 19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isPass) emerald else failRed }
        )
        canvas.drawRoundRect(
            gradeRect, 19f, 19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = 2f }
        )
        drawUrduCenteredText(
            canvas,
            "درجہ : $divUrdu",
            gradeRect,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = goldText; textSize = 15f; typeface = urduBoldType }
        )

        // Right pill: نتیجہ : پاس
        val statusRect = RectF(midX + 8f, pillY, contentRight - 24f, pillY + pillH)
        canvas.drawRoundRect(
            statusRect, 19f, 19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isPass) creamAlt else Color.rgb(253, 236, 235) }
        )
        canvas.drawRoundRect(
            statusRect, 19f, 19f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold; style = Paint.Style.STROKE; strokeWidth = 2f }
        )
        drawUrduCenteredText(
            canvas,
            "نتیجہ : $statusUrdu",
            statusRect,
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isPass) darkInk else failRed; textSize = 15f; typeface = urduBoldType }
        )

        // Congratulatory Urdu Dua
        val duaY = pillY + pillH + 10f
        val duaText = if (isPass) {
            "اللہ تعالیٰ آپ کی مزید کامیابیوں میں اضافہ فرمائے ۔ آمین"
        } else {
            "اللہ تعالیٰ آئندہ امتحانات میں محنت اور کامیابی عطا فرمائے ۔ آمین"
        }
        drawUrduCenteredText(
            canvas,
            duaText,
            RectF(contentLeft, duaY, contentRight, duaY + 28f),
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = darkInk; textSize = 13f; typeface = urduBoldType }
        )
    }

    private fun drawLogoInHeader(context: Context, canvas: Canvas, left: Float, top: Float, size: Float) {
        val whiteBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(RectF(left, top, left + size, top + size), 10f, 10f, whiteBg)
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.logo_jamiah_official) ?: return
        val pad = 4f
        val dst = RectF(left + pad, top + pad, left + size - pad, top + size - pad)
        canvas.drawBitmap(bitmap, Rect(0, 0, bitmap.width, bitmap.height), dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawFeeReceipt(context: Context, canvas: Canvas, instituteName: String, fee: FeeRecord) {
        val emerald = Color.rgb(14, 77, 58)
        val gold = Color.rgb(179, 130, 40)
        val darkInk = Color.rgb(23, 35, 31)
        val mutedInk = Color.rgb(80, 95, 90)
        val softBg = Color.rgb(245, 243, 236)

        val borderPaint = Paint().apply {
            color = emerald
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRect(24f, 24f, 571f, 560f, borderPaint)

        val headerBg = Paint().apply { color = emerald }
        canvas.drawRect(24f, 24f, 571f, 118f, headerBg)
        drawLogoInHeader(context, canvas, 38f, 36f, 68f)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 19.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(instituteName.uppercase(Locale.getDefault()), 330f, 65f, titlePaint)

        val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(249, 234, 197)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("OFFICIAL FEE RECEIPT", 330f, 92f, subTitlePaint)
        canvas.drawLine(24f, 118f, 571f, 118f, Paint().apply { color = gold; strokeWidth = 3f })

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedInk
            textSize = 11f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = darkInk
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawRect(44f, 140f, 551f, 460f, Paint().apply { color = softBg })

        val rows = listOf(
            "Receipt Number" to fee.receiptNumber.ifBlank { "PENDING" },
            "Payment Date" to fee.paymentDate.ifBlank { "Not Paid Yet" },
            "Student Name" to fee.studentName,
            "Roll Number" to fee.rollNumber,
            "Class" to fee.className,
            "Fee Description" to "${fee.title} (${fee.feeType})",
            "Billing Period" to "${fee.month} / ${fee.year}",
            "Total Amount" to formatNumber(fee.totalAmount),
            "Paid Amount" to formatNumber(fee.paidAmount),
            "Pending Balance" to formatNumber(fee.pendingAmount),
            "Payment Status" to fee.status.uppercase(Locale.getDefault()),
            "Payment Method" to fee.paymentMethod.ifBlank { "—" },
        )

        var y = 166f
        rows.forEach { (k, v) ->
            canvas.drawText(k.uppercase(Locale.getDefault()), 62f, y, labelPaint)
            canvas.drawText(v, 260f, y, valPaint)
            y += 24f
        }

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText(
            "Verified Fee Record • Generated on $dateStr",
            44f,
            530f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = mutedInk; textSize = 10f }
        )
    }

    private fun formatNumber(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString()
        else String.format(Locale.US, "%.2f", value)
}
