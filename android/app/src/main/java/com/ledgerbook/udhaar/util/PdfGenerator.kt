package com.ledgerbook.udhaar.util

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.ledgerbook.udhaar.data.entity.Contact
import com.ledgerbook.udhaar.data.entity.Transaction
import com.ledgerbook.udhaar.data.entity.TransactionType
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class PdfGenerator(private val context: Context) {
    
    fun generateLedgerReport(
        contact: Contact?,
        transactions: List<Transaction>,
        outputPath: String
    ): Result<String> {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            
            val canvas = page.canvas
            val paint = android.graphics.Paint().apply {
                textSize = 12f
                color = android.graphics.Color.BLACK
            }
            
            var yPosition = 50f
            
            // Title
            paint.textSize = 20f
            paint.isFakeBoldText = true
            canvas.drawText("Udhaar Ledger Report", 50f, yPosition, paint)
            yPosition += 40f
            
            // Contact Info
            paint.textSize = 14f
            paint.isFakeBoldText = false
            if (contact != null) {
                canvas.drawText("Customer: ${contact.name}", 50f, yPosition, paint)
                yPosition += 25f
                canvas.drawText("Phone: ${contact.phone}", 50f, yPosition, paint)
                yPosition += 25f
            } else {
                canvas.drawText("All Customers", 50f, yPosition, paint)
                yPosition += 25f
            }
            
            // Date
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            canvas.drawText("Generated: ${dateFormat.format(Date())}", 50f, yPosition, paint)
            yPosition += 40f
            
            // Transactions Header
            paint.textSize = 12f
            paint.isFakeBoldText = true
            canvas.drawText("Date", 50f, yPosition, paint)
            canvas.drawText("Type", 200f, yPosition, paint)
            canvas.drawText("Amount", 400f, yPosition, paint)
            yPosition += 25f
            
            // Transactions
            paint.isFakeBoldText = false
            val transactionDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            
            var totalBorrow = 0.0
            var totalDeposit = 0.0
            
            transactions.forEach { transaction ->
                if (yPosition > 800f) {
                    pdfDocument.finishPage(page)
                    val newPage = pdfDocument.startPage(pageInfo)
                    yPosition = 50f
                }
                
                canvas.drawText(
                    transactionDateFormat.format(Date(transaction.timestamp)),
                    50f,
                    yPosition,
                    paint
                )
                
                val typeText = if (transaction.type == TransactionType.BORROW) "Borrow" else "Deposit"
                canvas.drawText(typeText, 200f, yPosition, paint)
                
                canvas.drawText("₹${String.format("%.2f", transaction.amount)}", 400f, yPosition, paint)
                
                if (transaction.type == TransactionType.BORROW) {
                    totalBorrow += transaction.amount
                } else {
                    totalDeposit += transaction.amount
                }
                
                yPosition += 20f
            }
            
            // Summary
            yPosition += 20f
            paint.isFakeBoldText = true
            canvas.drawText("Summary:", 50f, yPosition, paint)
            yPosition += 25f
            
            paint.isFakeBoldText = false
            canvas.drawText("Total Borrow: ₹${String.format("%.2f", totalBorrow)}", 50f, yPosition, paint)
            yPosition += 20f
            canvas.drawText("Total Deposit: ₹${String.format("%.2f", totalDeposit)}", 50f, yPosition, paint)
            yPosition += 20f
            
            val balance = totalBorrow - totalDeposit
            canvas.drawText("Balance: ₹${String.format("%.2f", balance)}", 50f, yPosition, paint)
            
            pdfDocument.finishPage(page)
            
            // Save to file
            val file = File(outputPath)
            file.parentFile?.mkdirs()
            
            FileOutputStream(file).use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            
            pdfDocument.close()
            
            Result.success(file.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
