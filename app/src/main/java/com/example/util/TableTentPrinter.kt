package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import java.io.FileOutputStream
import kotlin.math.ceil

object TableTentPrinter {

    fun printTableTents(
        context: Context,
        tables: List<Int>,
        baseUrl: String,
        whatsappNumber: String,
        address: String,
        customLogoPath: String? = null
    ) {
        if (tables.isEmpty()) return
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val jobName = "KST_FOODS_Table_Tents_${tables.first()}_to_${tables.last()}"
        printManager.print(
            jobName,
            TableTentPrintAdapter(tables, baseUrl, whatsappNumber, address, customLogoPath),
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .build()
        )
    }

    private class TableTentPrintAdapter(
        private val tables: List<Int>,
        private val baseUrl: String,
        private val whatsappNumber: String,
        private val address: String,
        private val customLogoPath: String?
    ) : PrintDocumentAdapter() {

        private val cardsPerPage = 4 // 2x2 grid per A4 page
        private val pageWidth = 595 // A4 points (72 dpi)
        private val pageHeight = 842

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
            val pageCount = ceil(tables.size / cardsPerPage.toDouble()).toInt().coerceAtLeast(1)
            val info = PrintDocumentInfo.Builder("kst_table_tents.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(pageCount)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback
        ) {
            val pdfDocument = PdfDocument()
            try {
                val pageCount = ceil(tables.size / cardsPerPage.toDouble()).toInt().coerceAtLeast(1)
                for (pageIndex in 0 until pageCount) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback.onWriteCancelled()
                        return
                    }
                    val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageIndex + 1).create()
                    val page = pdfDocument.startPage(pageInfo)
                    val canvas = page.canvas
                    canvas.drawColor(Color.WHITE)

                    val start = pageIndex * cardsPerPage
                    val end = minOf(start + cardsPerPage, tables.size)
                    val margin = 24f
                    val gap = 18f
                    val cardW = (pageWidth - margin * 2 - gap) / 2f
                    val cardH = (pageHeight - margin * 2 - gap) / 2f

                    for (i in start until end) {
                        val local = i - start
                        val col = local % 2
                        val row = local / 2
                        val left = margin + col * (cardW + gap)
                        val top = margin + row * (cardH + gap)
                        drawTentCard(
                            canvas = canvas,
                            rect = RectF(left, top, left + cardW, top + cardH),
                            tableNumber = tables[i],
                            url = "$baseUrl?table=${tables[i]}",
                            whatsapp = whatsappNumber,
                            address = address
                        )
                    }
                    pdfDocument.finishPage(page)
                }

                FileOutputStream(destination.fileDescriptor).use { out ->
                    pdfDocument.writeTo(out)
                }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message ?: "Failed to generate printable table tents PDF")
            } finally {
                pdfDocument.close()
            }
        }

        private fun drawTentCard(
            canvas: Canvas,
            rect: RectF,
            tableNumber: Int,
            url: String,
            whatsapp: String,
            address: String
        ) {
            val obsidian = Color.parseColor("#0B0C0F")
            val gold = Color.parseColor("#F59E0B")
            val goldBright = Color.parseColor("#FBBF24")
            val red = Color.parseColor("#DC2626")

            // Outer obsidian background
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = obsidian }
            canvas.drawRoundRect(rect, 18f, 18f, bgPaint)

            // Double champagne-gold luxury border
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = gold
            }
            val innerRect = RectF(rect.left + 8f, rect.top + 8f, rect.right - 8f, rect.bottom - 8f)
            canvas.drawRoundRect(innerRect, 14f, 14f, borderPaint)

            val cx = rect.centerX()

            // KST Red accent pill
            val pillW = 90f
            val pillH = 16f
            val pillRect = RectF(cx - pillW / 2, rect.top + 24f, cx + pillW / 2, rect.top + 24f + pillH)
            val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = red }
            canvas.drawRoundRect(pillRect, 8f, 8f, redPaint)

            val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.14f
            }
            canvas.drawText("DINE-IN MENU", cx, pillRect.centerY() + 2.5f, pillText)

            // Exact KST FOODS logo (uploaded logo.png or bold red KST + gold FOODS wordmark)
            val uploadedLogo: Bitmap? = customLogoPath?.let { path ->
                try {
                    BitmapFactory.decodeFile(path)
                } catch (_: Exception) {
                    null
                }
            }
            if (uploadedLogo != null) {
                val maxH = 38f
                val maxW = 140f
                val ratio = minOf(maxW / uploadedLogo.width.toFloat(), maxH / uploadedLogo.height.toFloat())
                val dw = uploadedLogo.width * ratio
                val dh = uploadedLogo.height * ratio
                val topY = rect.top + 46f + (maxH - dh) / 2f
                val dst = RectF(cx - dw / 2f, topY, cx + dw / 2f, topY + dh)
                canvas.drawBitmap(uploadedLogo, null, dst, null)
                uploadedLogo.recycle()
            } else {
                val kstPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = red
                    textSize = 26f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.08f
                }
                canvas.drawText("KST", cx, rect.top + 66f, kstPaint)

                val foodsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = goldBright
                    textSize = 10f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                    letterSpacing = 0.34f
                }
                canvas.drawText("FOODS", cx, rect.top + 79f, foodsPaint)
            }

            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D1D5DB")
                textSize = 7.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.12f
            }
            canvas.drawText("SCAN TO EXPLORE MENU & ORDER", cx, rect.top + 92f, subPaint)

            // White QR frame
            val qrFrameSize = 156f
            val qrTop = rect.top + 102f
            val qrFrame = RectF(
                cx - qrFrameSize / 2,
                qrTop,
                cx + qrFrameSize / 2,
                qrTop + qrFrameSize
            )
            val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(qrFrame, 12f, 12f, whitePaint)

            val qrBitmap = QrCodeGenerator.generateBitmap(
                content = url,
                targetSizePx = 360,
                darkColor = obsidian,
                lightColor = Color.WHITE,
                quietZoneModules = 3
            )
            val qrDrawRect = RectF(
                qrFrame.left + 8f,
                qrFrame.top + 8f,
                qrFrame.right - 8f,
                qrFrame.bottom - 8f
            )
            canvas.drawBitmap(qrBitmap, null, qrDrawRect, null)
            qrBitmap.recycle()

            // Table number badge
            val tableBadgeW = 128f
            val tableBadgeH = 30f
            val badgeTop = qrFrame.bottom + 18f
            val badgeRect = RectF(cx - tableBadgeW / 2, badgeTop, cx + tableBadgeW / 2, badgeTop + tableBadgeH)
            val goldFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
            canvas.drawRoundRect(badgeRect, 15f, 15f, goldFill)

            val tablePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = obsidian
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
            }
            canvas.drawText("TABLE #$tableNumber", cx, badgeRect.centerY() + 5f, tablePaint)

            // Address & WhatsApp footer
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#9CA3AF")
                textSize = 7.5f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(address, cx, badgeRect.bottom + 24f, footerPaint)

            val waPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = goldBright
                textSize = 9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("WhatsApp: +$whatsapp", cx, badgeRect.bottom + 39f, waPaint)

            val urlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6B7280")
                textSize = 6.5f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(url, cx, rect.bottom - 18f, urlPaint)
        }
    }
}
