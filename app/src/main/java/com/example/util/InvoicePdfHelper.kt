package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.Order
import java.io.File
import java.io.FileOutputStream

object InvoicePdfHelper {

    fun generateInvoicePdf(context: Context, order: Order): File? {
        return try {
            val pdfDoc = PdfDocument()
            val pageWidth = 595 // A4 standard width in points
            val pageHeight = 842 // A4 standard height in points
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint().apply { isAntiAlias = true }

            // Top Navy Banner
            paint.color = Color.parseColor("#0F172A")
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 110f, paint)

            // Gold Accent Strip
            paint.color = Color.parseColor("#F59E0B")
            canvas.drawRect(0f, 110f, pageWidth.toFloat(), 116f, paint)

            // Brand Title
            paint.color = Color.WHITE
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("ZS COMPUTERS & ZS MART", 36f, 44f, paint)

            // Brand Subtitle
            paint.textSize = 10f
            paint.typeface = Typeface.DEFAULT
            paint.color = Color.parseColor("#FEF08A")
            canvas.drawText("CSC Digital Seva Kendra & Multi-Brand Electronics Mart", 36f, 62f, paint)

            paint.color = Color.parseColor("#CBD5E1")
            paint.textSize = 9f
            canvas.drawText("Prasad Kheda, Unnao, Uttar Pradesh - 209801 | Mob: +91 63889 44545", 36f, 78f, paint)
            canvas.drawText("UPI ID: 6388944545-3@axl | Email: support@zscomputers.in", 36f, 92f, paint)

            // Invoice Title Right Box
            paint.color = Color.parseColor("#F59E0B")
            paint.textSize = 15f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val invTitle = "TAX INVOICE"
            val invTitleWidth = paint.measureText(invTitle)
            canvas.drawText(invTitle, pageWidth - 36f - invTitleWidth, 48f, paint)

            paint.color = Color.WHITE
            paint.textSize = 10f
            paint.typeface = Typeface.DEFAULT
            val invNo = "INV-${order.id}"
            canvas.drawText(invNo, pageWidth - 36f - paint.measureText(invNo), 68f, paint)

            val dateStr = "Date: ${order.date.ifEmpty { "Today" }}"
            canvas.drawText(dateStr, pageWidth - 36f - paint.measureText(dateStr), 84f, paint)

            // Customer Details Card
            var y = 145f
            paint.color = Color.parseColor("#F8FAFC")
            canvas.drawRoundRect(36f, y, pageWidth - 36f, y + 80f, 8f, 8f, paint)

            paint.style = Paint.Style.STROKE
            paint.color = Color.parseColor("#E2E8F0")
            paint.strokeWidth = 1f
            canvas.drawRoundRect(36f, y, pageWidth - 36f, y + 80f, 8f, 8f, paint)
            paint.style = Paint.Style.FILL

            // Customer Content
            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("CUSTOMER BILLING & DELIVERY DETAILS:", 50f, y + 22f, paint)

            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("Name: ${order.customer.name.ifEmpty { "Customer" }}", 50f, y + 42f, paint)
            paint.typeface = Typeface.DEFAULT
            paint.color = Color.parseColor("#475569")
            canvas.drawText("Phone: +91 ${order.customer.phone}", 50f, y + 58f, paint)
            canvas.drawText("Address: ${order.customer.address}", 50f, y + 72f, paint)

            // Payment Badge on right of customer box
            paint.color = if (order.paymentStatus == "Paid") Color.parseColor("#15803D") else Color.parseColor("#B45309")
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val payStatusTxt = "Payment: ${order.paymentStatus.uppercase()}"
            canvas.drawText(payStatusTxt, pageWidth - 50f - paint.measureText(payStatusTxt), y + 36f, paint)

            paint.color = Color.parseColor("#475569")
            paint.typeface = Typeface.DEFAULT
            val payModeTxt = "Mode: ${order.paymentMethod}"
            canvas.drawText(payModeTxt, pageWidth - 50f - paint.measureText(payModeTxt), y + 52f, paint)

            if (order.utrRef.isNotBlank()) {
                val utrTxt = "UTR: ${order.utrRef}"
                canvas.drawText(utrTxt, pageWidth - 50f - paint.measureText(utrTxt), y + 68f, paint)
            }

            // Table Header
            y = 250f
            paint.color = Color.parseColor("#0F172A")
            canvas.drawRect(36f, y, pageWidth - 36f, y + 28f, paint)

            paint.color = Color.WHITE
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

            canvas.drawText("#", 48f, y + 18f, paint)
            canvas.drawText("ITEM DESCRIPTION", 80f, y + 18f, paint)
            canvas.drawText("RATE", 350f, y + 18f, paint)
            canvas.drawText("QTY", 420f, y + 18f, paint)
            canvas.drawText("AMOUNT", 490f, y + 18f, paint)

            // Table Rows
            y += 28f
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 9.5f

            order.items.forEachIndexed { index, item ->
                paint.color = if (index % 2 == 0) Color.WHITE else Color.parseColor("#F8FAFC")
                canvas.drawRect(36f, y, pageWidth - 36f, y + 26f, paint)

                paint.color = Color.parseColor("#E2E8F0")
                paint.style = Paint.Style.STROKE
                canvas.drawLine(36f, y + 26f, pageWidth - 36f, y + 26f, paint)
                paint.style = Paint.Style.FILL

                paint.color = Color.parseColor("#0F172A")
                canvas.drawText("${index + 1}", 48f, y + 17f, paint)

                val itemName = if (item.name.length > 38) item.name.take(35) + "..." else item.name
                canvas.drawText(itemName, 80f, y + 17f, paint)
                canvas.drawText("Rs. ${item.price.toInt()}", 350f, y + 17f, paint)
                canvas.drawText("${item.qty}", 426f, y + 17f, paint)
                canvas.drawText("Rs. ${(item.price * item.qty).toInt()}", 490f, y + 17f, paint)

                y += 26f
            }

            // Summary Section
            y += 20f
            val summaryLeft = 320f
            paint.color = Color.parseColor("#F1F5F9")
            canvas.drawRoundRect(summaryLeft, y, pageWidth - 36f, y + 95f, 6f, 6f, paint)

            paint.color = Color.parseColor("#334155")
            paint.textSize = 10f
            paint.typeface = Typeface.DEFAULT
            canvas.drawText("Subtotal:", summaryLeft + 16f, y + 24f, paint)
            val subtotalVal = "Rs. ${order.total.toInt()}"
            canvas.drawText(subtotalVal, pageWidth - 50f - paint.measureText(subtotalVal), y + 24f, paint)

            canvas.drawText("Delivery Charge:", summaryLeft + 16f, y + 42f, paint)
            val delVal = "FREE"
            paint.color = Color.parseColor("#15803D")
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(delVal, pageWidth - 50f - paint.measureText(delVal), y + 42f, paint)

            paint.color = Color.parseColor("#CBD5E1")
            canvas.drawLine(summaryLeft + 16f, y + 54f, pageWidth - 50f, y + 54f, paint)

            // Grand Total
            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("GRAND TOTAL:", summaryLeft + 16f, y + 78f, paint)

            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 14f
            val totalStr = "Rs. ${order.total.toInt()}"
            canvas.drawText(totalStr, pageWidth - 50f - paint.measureText(totalStr), y + 78f, paint)

            // Terms & Signature Footer
            val footerY = pageHeight - 110f
            paint.color = Color.parseColor("#64748B")
            paint.textSize = 8.5f
            paint.typeface = Typeface.DEFAULT
            canvas.drawText("TERMS & CONDITIONS:", 36f, footerY, paint)
            canvas.drawText("1. Goods once sold can be returned/exchanged within 3 days in original condition.", 36f, footerY + 14f, paint)
            canvas.drawText("2. For customer support, warranty assistance or inquiries, WhatsApp/Call +91 63889 44545.", 36f, footerY + 26f, paint)
            canvas.drawText("3. This is a computer generated invoice and does not require a physical signature.", 36f, footerY + 38f, paint)

            // Stamp / Authorised Signatory Right
            paint.color = Color.parseColor("#0F172A")
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val authText = "FOR ZS COMPUTERS & MART"
            canvas.drawText(authText, pageWidth - 36f - paint.measureText(authText), footerY + 20f, paint)
            paint.color = Color.parseColor("#F59E0B")
            val signText = "[Authorized Digital Signatory]"
            canvas.drawText(signText, pageWidth - 36f - paint.measureText(signText), footerY + 36f, paint)

            pdfDoc.finishPage(page)

            // Save File
            val invoicesDir = File(context.cacheDir, "invoices")
            if (!invoicesDir.exists()) invoicesDir.mkdirs()
            val outputFile = File(invoicesDir, "Invoice_${order.id}.pdf")
            val out = FileOutputStream(outputFile)
            pdfDoc.writeTo(out)
            out.flush()
            out.close()
            pdfDoc.close()

            outputFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareInvoice(context: Context, order: Order) {
        val pdfFile = generateInvoicePdf(context, order)
        val textSummary = getInvoiceFormattedText(order)

        val intent = Intent(Intent.ACTION_SEND).apply {
            if (pdfFile != null && pdfFile.exists()) {
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "ZS Computers Invoice - #${order.id}")
                putExtra(Intent.EXTRA_TEXT, textSummary)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "ZS Computers Invoice - #${order.id}")
                putExtra(Intent.EXTRA_TEXT, textSummary)
            }
        }
        context.startActivity(Intent.createChooser(intent, "Share ZS Invoice"))
    }

    fun generateAndShareInvoicePdf(context: Context, order: Order) {
        shareInvoice(context, order)
    }

    fun printThermalReceipt(context: Context, order: Order) {
        printInvoice(context, order)
    }

    fun printInvoice(context: Context, order: Order) {
        try {
            val htmlContent = generateInvoiceHtml(order)
            val webView = WebView(context)
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                    val printAdapter: PrintDocumentAdapter = webView.createPrintDocumentAdapter("Invoice_${order.id}")
                    val jobName = "ZS_Invoice_${order.id}"
                    printManager?.print(jobName, printAdapter, PrintAttributes.Builder().build())
                }
            }
            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Print service unavailable. Sharing PDF instead.", Toast.LENGTH_SHORT).show()
            shareInvoice(context, order)
        }
    }

    fun getInvoiceFormattedText(order: Order): String {
        val sb = StringBuilder()
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("⚡ ZS COMPUTERS & ZS MART\n")
        sb.append("Prasad Kheda, Unnao, UP\n")
        sb.append("Helpline: +91 63889 44545\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("TAX INVOICE: INV-${order.id}\n")
        sb.append("Date: ${order.date.ifEmpty { "Today" }}\n")
        sb.append("Customer: ${order.customer.name}\n")
        sb.append("Phone: +91 ${order.customer.phone}\n")
        sb.append("Delivery Address: ${order.customer.address}\n")
        sb.append("Payment: ${order.paymentStatus} (${order.paymentMethod})\n")
        if (order.utrRef.isNotBlank()) {
            sb.append("UTR Ref: ${order.utrRef}\n")
        }
        sb.append("────────────────────\n")
        sb.append("ITEMS:\n")
        order.items.forEachIndexed { i, item ->
            sb.append("${i + 1}. ${item.name}\n   Qty: ${item.qty} × ₹${item.price.toInt()} = ₹${(item.price * item.qty).toInt()}\n")
        }
        sb.append("────────────────────\n")
        sb.append("Delivery: FREE\n")
        sb.append("TOTAL AMOUNT: ₹${order.total.toInt()}\n")
        sb.append("━━━━━━━━━━━━━━━━━━━━\n")
        sb.append("Thank you for choosing ZS Computers!\n")
        sb.append("UPI ID: 6388944545-3@axl\n")
        return sb.toString()
    }

    private fun generateInvoiceHtml(order: Order): String {
        val rows = StringBuilder()
        order.items.forEachIndexed { i, item ->
            rows.append("""
                <tr>
                    <td style="padding:8px; border-bottom:1px solid #e2e8f0;">${i + 1}</td>
                    <td style="padding:8px; border-bottom:1px solid #e2e8f0;"><b>${item.name}</b></td>
                    <td style="padding:8px; border-bottom:1px solid #e2e8f0; text-align:right;">₹${item.price.toInt()}</td>
                    <td style="padding:8px; border-bottom:1px solid #e2e8f0; text-align:center;">${item.qty}</td>
                    <td style="padding:8px; border-bottom:1px solid #e2e8f0; text-align:right;">₹${(item.price * item.qty).toInt()}</td>
                </tr>
            """.trimIndent())
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <title>Invoice #${order.id}</title>
                <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif; margin: 20px; color: #0f172a; }
                    .header { background: #0f172a; color: white; padding: 20px; border-radius: 8px; }
                    .gold-bar { height: 4px; background: #f59e0b; margin-top: 10px; margin-bottom: 20px; }
                    .card { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 8px; padding: 15px; margin-bottom: 20px; }
                    table { width: 100%; border-collapse: collapse; margin-bottom: 20px; }
                    th { background: #0f172a; color: white; padding: 10px; font-size: 12px; }
                    .total-box { float: right; width: 280px; background: #f1f5f9; padding: 15px; border-radius: 8px; }
                    .footer { clear: both; padding-top: 40px; font-size: 11px; color: #64748b; border-top: 1px solid #e2e8f0; margin-top: 30px; }
                </style>
            </head>
            <body>
                <div class="header">
                    <h2 style="margin:0; color:#f59e0b;">ZS COMPUTERS & ZS MART</h2>
                    <p style="margin:4px 0 0 0; font-size:12px; color:#cbd5e1;">CSC Digital Seva Kendra & Multi-Brand Electronics Mart</p>
                    <p style="margin:2px 0 0 0; font-size:11px; color:#94a3b8;">Prasad Kheda, Unnao, UP - 209801 | Helpline: +91 63889 44545 | UPI: 6388944545-3@axl</p>
                </div>
                <div class="gold-bar"></div>

                <div style="display:flex; justify-content:space-between; margin-bottom:15px;">
                    <div>
                        <h3 style="margin:0; color:#0f172a;">TAX INVOICE: INV-${order.id}</h3>
                        <p style="margin:2px 0; font-size:12px; color:#64748b;">Order Date: ${order.date.ifEmpty { "Today" }}</p>
                    </div>
                    <div style="text-align:right;">
                        <span style="background:${if (order.paymentStatus == "Paid") "#dcfce7" else "#fef3c7"}; color:${if (order.paymentStatus == "Paid") "#15803d" else "#b45309"}; padding:4px 8px; border-radius:4px; font-weight:bold; font-size:12px;">
                            ${order.paymentStatus.uppercase()}
                        </span>
                    </div>
                </div>

                <div class="card">
                    <h4 style="margin:0 0 6px 0;">Billed & Delivered To:</h4>
                    <p style="margin:2px 0; font-size:13px;"><b>${order.customer.name}</b></p>
                    <p style="margin:2px 0; font-size:12px; color:#475569;">Phone: +91 ${order.customer.phone}</p>
                    <p style="margin:2px 0; font-size:12px; color:#475569;">Delivery Address: ${order.customer.address}</p>
                    <p style="margin:2px 0; font-size:12px; color:#475569;">Payment Method: <b>${order.paymentMethod}</b> ${if (order.utrRef.isNotBlank()) " | UTR: " + order.utrRef else ""}</p>
                </div>

                <table>
                    <thead>
                        <tr>
                            <th style="width:40px;">#</th>
                            <th style="text-align:left;">Item Description</th>
                            <th style="text-align:right;">Rate</th>
                            <th style="text-align:center;">Qty</th>
                            <th style="text-align:right;">Total</th>
                        </tr>
                    </thead>
                    <tbody>
                        $rows
                    </tbody>
                </table>

                <div class="total-box">
                    <div style="display:flex; justify-content:space-between; margin-bottom:6px; font-size:13px;">
                        <span>Subtotal:</span>
                        <span>₹${order.total.toInt()}</span>
                    </div>
                    <div style="display:flex; justify-content:space-between; margin-bottom:6px; font-size:13px; color:#15803d;">
                        <span>Delivery Charge:</span>
                        <span>FREE</span>
                    </div>
                    <hr style="border:none; border-top:1px solid #cbd5e1; margin:8px 0;">
                    <div style="display:flex; justify-content:space-between; font-weight:bold; font-size:16px; color:#0f172a;">
                        <span>Grand Total:</span>
                        <span>₹${order.total.toInt()}</span>
                    </div>
                </div>

                <div class="footer">
                    <p style="margin:2px 0;">• Goods once sold can be exchanged/returned within 3 days in original packaging.</p>
                    <p style="margin:2px 0;">• For inquiries or support, WhatsApp +91 63889 44545.</p>
                    <p style="margin:2px 0; text-align:right; font-weight:bold;">Authorized Digital Signatory — ZS Computers & Mart</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }
}
