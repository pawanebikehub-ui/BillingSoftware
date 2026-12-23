package com.example.billingapp.pdf

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object InvoicePdfGenerator {
    fun generate(
        context: Context,
        invoiceNumber: String,
        customerName: String,
        items: List<Pair<String, Double>>,
        subtotal: Double,
        taxAmount: Double,
        total: Double
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 20f
            isFakeBoldText = true
        }
        val bodyPaint = Paint().apply {
            textSize = 13f
        }

        val dateStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date())

        canvas.drawText("INVOICE #$invoiceNumber", 40f, 55f, titlePaint)
        canvas.drawText("Date: $dateStr", 40f, 80f, bodyPaint)
        canvas.drawText("Customer: $customerName", 40f, 102f, bodyPaint)

        var y = 145f
        canvas.drawText("Item", 40f, y, titlePaint)
        canvas.drawText("Amount", 455f, y, titlePaint)
        y += 28f

        items.forEach { (name, price) ->
            canvas.drawText(name, 40f, y, bodyPaint)
            canvas.drawText(String.format(Locale.getDefault(), "%.2f", price), 455f, y, bodyPaint)
            y += 22f
        }

        y += 16f
        canvas.drawLine(40f, y, 555f, y, bodyPaint)
        y += 26f
        canvas.drawText(String.format(Locale.getDefault(), "Subtotal: %.2f", subtotal), 360f, y, bodyPaint)
        y += 22f
        canvas.drawText(String.format(Locale.getDefault(), "Tax: %.2f", taxAmount), 360f, y, bodyPaint)
        y += 28f
        canvas.drawText(String.format(Locale.getDefault(), "Total: %.2f", total), 360f, y, titlePaint)

        doc.finishPage(page)

        val outFile = File(context.getExternalFilesDir(null), "Invoice_$invoiceNumber.pdf")
        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return outFile
    }
}
