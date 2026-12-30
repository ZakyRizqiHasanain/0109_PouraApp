package com.example.pouraapp.view.opname

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.modeldata.ProfitLossDto
import com.example.pouraapp.modeldata.StockOpnameDto
import com.example.pouraapp.view.components.ErrorRetryBox
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.view.components.formatTanggalIndonesia
import com.example.pouraapp.viewmodel.OpnameListUiState
import com.example.pouraapp.viewmodel.OpnameReportViewModel
import com.example.pouraapp.viewmodel.PnlUiState

@Composable
fun OpnameProfitLossScreen(
    viewModel: OpnameReportViewModel,
    onNavigateBack: () -> Unit,
    onAddOpnameClick: () -> Unit,
    onEditOpnameClick: (String) -> Unit,
    onOpenFileStorage: () -> Unit
) {
    val pnlState by viewModel.pnlState.collectAsStateWithLifecycle()
    val opnameListState by viewModel.opnameListState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedDetail by viewModel.selectedDetail.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val dialogErrorMessage by viewModel.dialogErrorMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var deleteTarget by remember { mutableStateOf<StockOpnameDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.refreshAll()
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Catatan Audit?") },
            text = {
                Text(
                    "Hapus audit ${target.opnameCode} (${target.rawMaterialName})? Perubahan stok bahan dari audit ini akan dikembalikan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteOpname(target.id)
                        deleteTarget = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    dialogErrorMessage?.let { errMsg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearDialogErrorMessage() },
            title = { Text("Aksi Ditolak") },
            text = { Text(errMsg) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearDialogErrorMessage() }) {
                    Text("Mengerti")
                }
            }
        )
    }

    selectedDetail?.let { item ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDetail() },
            title = { Text(item.opnameCode) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Bahan Baku: ${item.rawMaterialName} (${item.rawMaterialCode})")
                    Text("Petugas Audit: ${item.userName}")
                    Text("Tanggal: ${formatTanggalIndonesia(item.opnameDate)}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Stok Sistem: ${formatQty(item.systemStock)} ${item.unit}")
                    Text("Stok Fisik: ${formatQty(item.physicalStock)} ${item.unit}")
                    Text("Selisih: ${formatQty(item.discrepancyQty)} ${item.unit} (${item.discrepancyStatus})")
                    Text("Harga Pokok Snapshot: ${formatRupiah(item.unitCostSnapshot)}/${item.unit}")
                    Text(
                        text = "Dampak Finansial: ${formatRupiah(item.financialImpact)}",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Alasan: ${item.reason}")
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissDetail() }) {
                    Text("Tutup")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = "Audit Opname & Laba-Rugi",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddOpnameClick) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Stock Opname")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                when (val pnl = pnlState) {
                    is PnlUiState.Loading -> LoadingBox()
                    is PnlUiState.Error -> {
                        ErrorRetryBox(
                            message = pnl.message,
                            onRetry = { viewModel.fetchProfitLoss() }
                        )
                    }
                    is PnlUiState.Success -> {
                        ProfitLossSummaryCard(
                            report = pnl.report,
                            onExportTxt = { viewModel.exportCurrentPnlToTxt() },
                            onOpenArchive = onOpenFileStorage
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Riwayat Audit Stock Opname",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchChange(it) },
                    placeholder = { Text("Cari kode, bahan, status, atau tanggal (dd/MM/yyyy)") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when (val listState = opnameListState) {
                is OpnameListUiState.Loading -> {
                    item { LoadingBox() }
                }
                is OpnameListUiState.Error -> {
                    item {
                        ErrorRetryBox(
                            message = listState.message,
                            onRetry = { viewModel.fetchOpnames() }
                        )
                    }
                }
                is OpnameListUiState.Success -> {
                    if (listState.items.isEmpty()) {
                        item {
                            Text(
                                text = "Belum ada catatan audit stock opname.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(listState.items, key = { it.id }) { item ->
                            OpnameCard(
                                item = item,
                                onClick = { viewModel.selectDetail(item) },
                                onEdit = { onEditOpnameClick(item.id) },
                                onDelete = { deleteTarget = item }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfitLossSummaryCard(
    report: ProfitLossDto,
    onExportTxt: () -> Unit,
    onOpenArchive: () -> Unit
) {
    val netPositive = report.netProfit >= 0.0
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Laporan Laba-Rugi Otomatis (PnL)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Total Transaksi: ${report.totalTransactions} • Audit Opname: ${report.totalOpnames}",
                style = MaterialTheme.typography.bodySmall
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            PnlRow("Omzet Penjualan", formatRupiah(report.totalRevenue))
            PnlRow("Total HPP Terpakai", "- ${formatRupiah(report.totalHpp)}")
            PnlRow("Laba Kotor", formatRupiah(report.grossProfit), bold = true)
            PnlRow("Kerugian Opname", "- ${formatRupiah(report.opnameLoss)}")
            PnlRow("Surplus Opname", "+ ${formatRupiah(report.opnameSurplus)}")
            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laba Bersih (Net Profit)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = formatRupiah(report.netProfit),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (netPositive) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error
                )
            }
            PnlRow("Valuasi Aset Gudang", formatRupiah(report.totalInventoryValuation))

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onExportTxt,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Simpan .txt")
                }
                OutlinedButton(
                    onClick = onOpenArchive,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Lihat Arsip")
                }
            }
        }
    }
}

@Composable
private fun PnlRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun OpnameCard(
    item: StockOpnameDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = item.rawMaterialName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OpnameStatusBadge(status = item.discrepancyStatus)
                    }
                    Text(
                        text = "${item.opnameCode} • ${formatTanggalIndonesia(item.opnameDate)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Text(
                text = "Sistem: ${formatQty(item.systemStock)} ${item.unit} → Fisik: ${formatQty(item.physicalStock)} ${item.unit} (Selisih: ${formatQty(item.discrepancyQty)} ${item.unit})",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Dampak Laba-Rugi: ${formatRupiah(item.financialImpact)} • ${item.reason}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun OpnameStatusBadge(status: String) {
    val (bg, fg) = when (status.lowercase()) {
        "sesuai" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "surplus" -> Color(0xFFE3F2FD) to Color(0xFF1565C0)
        "defisit" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = status,
            color = fg,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}
