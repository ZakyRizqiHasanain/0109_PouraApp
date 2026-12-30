package com.example.pouraapp.view.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.modeldata.OrderDto
import com.example.pouraapp.view.components.ErrorRetryBox
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.view.components.formatTanggalIndonesia
import com.example.pouraapp.viewmodel.OrderHistoryUiState
import com.example.pouraapp.viewmodel.OrderViewModel
import kotlinx.coroutines.launch

@Composable
fun OrderHistoryScreen(
    viewModel: OrderViewModel,
    onNavigateBack: () -> Unit,
    onSaveReceipt: (OrderDto, (String) -> Unit) -> Unit = { _, _ -> }
) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.historySearch.collectAsStateWithLifecycle()
    val selectedOrder by viewModel.selectedOrder.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val lockedMessage by viewModel.lockedPeriodMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var voidTarget by remember { mutableStateOf<OrderDto?>(null) }
    var editTarget by remember { mutableStateOf<OrderDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchOrders()
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    voidTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { voidTarget = null },
            title = { Text("Void / Batalkan Nota?") },
            text = {
                Text(
                    "Batalkan ${target.receiptNumber} (${target.customerName})? Stok bahan baku dari pesanan ini akan otomatis dikembalikan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.voidOrder(target.id)
                        voidTarget = null
                    }
                ) {
                    Text("Ya, Batalkan")
                }
            },
            dismissButton = {
                TextButton(onClick = { voidTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    lockedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearLockedPeriodMessage() },
            title = { Text("Pembatalan Ditolak (403)") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearLockedPeriodMessage() }) {
                    Text("Mengerti")
                }
            }
        )
    }

    editTarget?.let { target ->
        var customer by remember(target.id) { mutableStateOf(target.customerName) }
        var method by remember(target.id) { mutableStateOf(target.paymentMethod) }
        var payStr by remember(target.id) { mutableStateOf(target.paymentAmount.toLong().toString()) }
        var editError by remember(target.id) { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editTarget = null },
            title = { Text("Ubah Info ${target.receiptNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    editError?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    OutlinedTextField(
                        value = customer,
                        onValueChange = {
                            customer = it
                            editError = null
                        },
                        label = { Text("Nama Pelanggan") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("TUNAI", "QRIS", "DEBIT").forEach { m ->
                            FilterChip(
                                selected = method == m,
                                onClick = { method = m },
                                label = { Text(m) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = payStr,
                        onValueChange = {
                            payStr = it
                            editError = null
                        },
                        label = { Text("Nominal Bayar (min. ${formatRupiah(target.totalSellingPrice)})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val payVal = payStr.trim().toDoubleOrNull()
                        if (customer.trim().length > 100) {
                            editError = "Nama pelanggan maksimal 100 karakter"
                        } else if (payVal == null || payVal < target.totalSellingPrice) {
                            editError = "Nominal bayar wajib angka >= ${formatRupiah(target.totalSellingPrice)}"
                        } else {
                            viewModel.updateOrderInfo(target.id, customer, method, payVal)
                            editTarget = null
                        }
                    }
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    selectedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissOrderDetail() },
            title = { Text(order.receiptNumber) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Waktu: ${formatTanggalIndonesia(order.orderDate)}")
                    Text("Pelanggan: ${order.customerName}")
                    Text("Kasir: ${order.cashierName}")
                    Text("Metode: ${order.paymentMethod}")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Rincian Item:", fontWeight = FontWeight.SemiBold)
                    order.items.forEach { item ->
                        Text(
                            "- ${item.menuName} x${item.quantity} @ ${formatRupiah(item.unitSellingPrice)} = ${formatRupiah(item.subtotalSellingPrice)}"
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Tagihan: ${formatRupiah(order.totalSellingPrice)}", fontWeight = FontWeight.Bold)
                    Text("Total HPP: ${formatRupiah(order.totalHppCost)}")
                    Text("Laba Kotor: ${formatRupiah(order.grossProfit)}", fontWeight = FontWeight.SemiBold)
                    Text("Bayar: ${formatRupiah(order.paymentAmount)} • Kembali: ${formatRupiah(order.changeAmount)}")
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissOrderDetail() }) {
                    Text("Tutup")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onSaveReceipt(order) { msg ->
                            if (msg.isNotBlank()) {
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                        viewModel.dismissOrderDetail()
                    }
                ) {
                    Text("Simpan Struk (.txt)")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = "Riwayat Transaksi Kasir",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onHistorySearchChange(it) },
                placeholder = { Text("Cari no. struk, pelanggan, metode, atau kasir") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onHistorySearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            when (val state = historyState) {
                is OrderHistoryUiState.Loading -> LoadingBox()
                is OrderHistoryUiState.Error -> {
                    ErrorRetryBox(
                        message = state.message,
                        onRetry = { viewModel.fetchOrders() }
                    )
                }
                is OrderHistoryUiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Ringkasan Transaksi (${state.summary.totalTransactions} nota)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Total Omzet: ${formatRupiah(state.summary.totalRevenue)}")
                                    Text(
                                        text = "Total Laba Kotor: ${formatRupiah(state.summary.totalGrossProfit)}",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (state.items.isEmpty()) {
                            item {
                                Text(
                                    text = "Transaksi tidak ditemukan.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(vertical = 24.dp)
                                )
                            }
                        } else {
                            items(state.items, key = { it.id }) { order ->
                                OrderHistoryCard(
                                    order = order,
                                    onCardClick = { viewModel.selectOrderDetail(order) },
                                    onEditClick = { editTarget = order },
                                    onVoidClick = { voidTarget = order }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    order: OrderDto,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onVoidClick: () -> Unit
) {
    Card(
        onClick = onCardClick,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = order.receiptNumber,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${order.customerName} • ${order.paymentMethod} • ${formatTanggalIndonesia(order.orderDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = formatRupiah(order.totalSellingPrice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${order.items.sumOf { it.quantity }} porsi • Laba: ${formatRupiah(order.grossProfit)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Kasir: ${order.cashierName}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Nota")
                    }
                    IconButton(onClick = onVoidClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Void Transaksi",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
