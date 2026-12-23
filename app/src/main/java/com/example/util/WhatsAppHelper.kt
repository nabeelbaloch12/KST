package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.KstMenuDefaults
import java.text.NumberFormat
import java.util.Locale

data class CartEntryReceipt(
    val name: String,
    val variant: String?,
    val qty: Int,
    val unitPrice: Int,
    val note: String
)

object WhatsAppHelper {

    fun formatRs(amount: Int): String {
        val formatter = NumberFormat.getIntegerInstance(Locale.US)
        return "Rs ${formatter.format(amount)}"
    }

    fun buildOrderReceipt(
        tableNumber: Int?,
        customerName: String,
        items: List<CartEntryReceipt>,
        total: Int
    ): String {
        val sb = StringBuilder()
        sb.appendLine("*${KstMenuDefaults.RESTAURANT_NAME}*")
        sb.appendLine(KstMenuDefaults.RESTAURANT_ADDRESS)
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("🪑 *Table:* ${tableNumber?.let { "Table #$it" } ?: "Takeaway / Walk-in"}")
        if (customerName.isNotBlank()) {
            sb.appendLine("👤 *Name:* ${customerName.trim()}")
        }
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("*ORDER ITEMS:*")
        items.forEachIndexed { index, entry ->
            val variantLabel = entry.variant?.let { " ($it)" } ?: ""
            val lineTotal = entry.unitPrice * entry.qty
            sb.appendLine("${index + 1}. ${entry.qty}x *${entry.name}$variantLabel* — ${formatRs(lineTotal)}")
            if (entry.note.isNotBlank()) {
                sb.appendLine("   _Note: ${entry.note.trim()}_")
            }
        }
        sb.appendLine("━━━━━━━━━━━━━━━━━━━━")
        sb.appendLine("*GRAND TOTAL: ${formatRs(total)}*")
        sb.appendLine("_Thank you for dining with KST FOODS!_")
        return sb.toString().trim()
    }

    fun openWhatsAppOrder(
        context: Context,
        phoneDigits: String,
        message: String
    ): Boolean {
        val sanitized = phoneDigits.filter { it.isDigit() }
            .ifBlank { KstMenuDefaults.DEFAULT_WHATSAPP_NUMBER }
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$sanitized?text=$encoded")
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            copyToClipboard(context, message)
            Toast.makeText(
                context,
                "WhatsApp not found — receipt copied to clipboard",
                Toast.LENGTH_LONG
            ).show()
            false
        }
    }

    fun copyToClipboard(context: Context, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("KST FOODS Order", text))
    }
}
