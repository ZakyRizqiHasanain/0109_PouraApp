package com.example.pouraapp.local

import android.content.Context
import com.example.pouraapp.modeldata.OrderDto
import com.example.pouraapp.modeldata.ProfitLossDto
import com.example.pouraapp.modeldata.StockOpnameDto
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalFileInfo(
    val name: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val category: String
)

/**
 * Pengelola penyimpanan lokal (.txt) di direktori /data/.../files/poura/
 * sesuai spesifikasi Bab 3.7 SRS Poura (REQ-7.1 s.d. REQ-7.4).
 */
class FileStorageHelper(context: Context) {
    private val pouraDir: File = File(context.filesDir, "poura").apply {
        if (!exists()) mkdirs()
    }

    private fun resolveSafeFile(fileName: String): File {
        val cleanName = File(fileName).name
        return File(pouraDir, cleanName)
    }

    fun saveOrderReceipt(order: OrderDto): Result<LocalFileInfo> = runCatching {
        if (!pouraDir.exists()) pouraDir.mkdirs()
        val safeReceipt = order.receiptNumber.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val fileName = "STRUK_$safeReceipt.txt"
        val targetFile = resolveSafeFile(fileName)

        val content = buildString {
            appendLine("========================================")
            appendLine("            POURA CAFE POS              ")
            appendLine("========================================")
            appendLine("No. Struk   : ${order.receiptNumber}")
            appendLine("Tanggal     : ${order.orderDate}")
            appendLine("Kasir       : ${order.cashierName.ifBlank { "-" }}")
            appendLine("Pelanggan   : ${order.customerName}")
            appendLine("Metode      : ${order.paymentMethod}")
            appendLine("----------------------------------------")
            order.items.forEach { item ->
                appendLine("${item.menuName} x${item.quantity}")
                appendLine("  @ ${formatRupiah(item.unitSellingPrice)} = ${formatRupiah(item.subtotalSellingPrice)}")
            }
            appendLine("----------------------------------------")
            appendLine("Total Tagihan : ${formatRupiah(order.totalSellingPrice)}")
            appendLine("Nominal Bayar : ${formatRupiah(order.paymentAmount)}")
            appendLine("Kembalian     : ${formatRupiah(order.changeAmount)}")
            appendLine("========================================")
            appendLine("Terima kasih telah berkunjung ke Poura!")
        }

        FileWriter(targetFile, false).use { writer ->
            writer.write(content)
        }

        LocalFileInfo(
            name = targetFile.name,
            sizeBytes = targetFile.length(),
            lastModified = targetFile.lastModified(),
            category = "Struk Kasir"
        )
    }

    fun saveProfitLossReport(
        pnl: ProfitLossDto,
        opnames: List<StockOpnameDto>
    ): Result<LocalFileInfo> = runCatching {
        if (!pouraDir.exists()) pouraDir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "LAPORAN_LABA_RUGI_$stamp.txt"
        val targetFile = resolveSafeFile(fileName)
        val printedAt = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.forLanguageTag("id-ID")).format(Date())

        val content = buildString {
            appendLine("========================================")
            appendLine("   LAPORAN LABA-RUGI OPERASIONAL POURA  ")
            appendLine("========================================")
            appendLine("Dicetak pada          : $printedAt")
            appendLine("Total Transaksi       : ${pnl.totalTransactions} nota")
            appendLine("Total Omzet Penjualan : ${formatRupiah(pnl.totalRevenue)}")
            appendLine("Total HPP Terjual     : ${formatRupiah(pnl.totalHpp)}")
            appendLine("Laba Kotor Penjualan  : ${formatRupiah(pnl.grossProfit)}")
            appendLine("----------------------------------------")
            appendLine("Total Audit Opname    : ${pnl.totalOpnames} catatan")
            appendLine("Kerugian Selisih      : ${formatRupiah(pnl.opnameLoss)}")
            appendLine("Surplus Selisih       : ${formatRupiah(pnl.opnameSurplus)}")
            appendLine("Dampak Bersih Opname  : ${formatRupiah(pnl.totalOpnameImpact)}")
            appendLine("----------------------------------------")
            appendLine("LABA BERSIH OPERASIONAL : ${formatRupiah(pnl.netProfit)}")
            appendLine("Nilai Aset Inventaris   : ${formatRupiah(pnl.totalInventoryValuation)}")
            if (opnames.isNotEmpty()) {
                appendLine("========================================")
                appendLine("Rincian Audit Stock Opname Terbaru:")
                opnames.take(15).forEach { o ->
                    appendLine("- ${o.opnameCode} | ${o.rawMaterialName}: Selisih ${formatQty(o.discrepancyQty)} ${o.unit} (${o.discrepancyStatus}) | Dampak ${formatRupiah(o.financialImpact)} | ${o.reason}")
                }
            }
            appendLine("========================================")
        }

        FileWriter(targetFile, false).use { writer ->
            writer.write(content)
        }

        LocalFileInfo(
            name = targetFile.name,
            sizeBytes = targetFile.length(),
            lastModified = targetFile.lastModified(),
            category = "Laporan Laba-Rugi"
        )
    }

    fun listFiles(): List<LocalFileInfo> {
        if (!pouraDir.exists()) return emptyList()
        return pouraDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".txt", ignoreCase = true) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                val cat = if (file.name.startsWith("LAPORAN", ignoreCase = true)) {
                    "Laporan Laba-Rugi"
                } else {
                    "Struk Kasir"
                }
                LocalFileInfo(
                    name = file.name,
                    sizeBytes = file.length(),
                    lastModified = file.lastModified(),
                    category = cat
                )
            } ?: emptyList()
    }

    fun readFileContent(fileName: String): Result<String> = runCatching {
        val targetFile = resolveSafeFile(fileName)
        if (!targetFile.exists() || !targetFile.isFile) {
            throw IllegalStateException("File $fileName tidak ditemukan")
        }
        BufferedReader(FileReader(targetFile)).use { reader ->
            reader.readText()
        }
    }

    fun deleteFile(fileName: String): Result<Boolean> = runCatching {
        val targetFile = resolveSafeFile(fileName)
        if (!targetFile.exists()) return@runCatching false
        targetFile.delete()
    }
}
