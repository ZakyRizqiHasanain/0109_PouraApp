package com.example.pouraapp.view.order

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.modeldata.MenuDto
import com.example.pouraapp.modeldata.OrderDto
import com.example.pouraapp.view.components.ErrorBanner
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.StockStatusBadge
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.viewmodel.OrderViewModel
import kotlinx.coroutines.launch

@Composable
fun PosOrderScreen(
    viewModel: OrderViewModel,
    onNavigateBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onSaveReceipt: (OrderDto, (String) -> Unit) -> Unit = { _, _ -> }
) {
    val state by viewModel.posState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadPosCatalog()
    }

    state.completedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissCompletedOrder() },
            title = { Text("Transaksi Berhasil!") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("No. Struk: ${order.receiptNumber}", fontWeight = FontWeight.Bold)
                    Text("Pelanggan: ${order.customerName}")
                    Text("Metode: ${order.paymentMethod}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    order.items.forEach { item ->
                        Text("- ${item.menuName} x${item.quantity} = ${formatRupiah(item.subtotalSellingPrice)}")
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("Total Tagihan: ${formatRupiah(order.totalSellingPrice)}", fontWeight = FontWeight.Bold)
                    Text("Bayar: ${formatRupiah(order.paymentAmount)}")
                    Text("Kembalian: ${formatRupiah(order.changeAmount)}", fontWeight = FontWeight.SemiBold)
                    state.savedReceiptFileName?.let { savedName ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Struk otomatis disimpan ke: $savedName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.dismissCompletedOrder()
                        onOpenHistory()
                    }
                ) {
                    Text("Lihat Riwayat")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(
                        onClick = {
                            onSaveReceipt(order) { msg ->
                                if (msg.isNotBlank()) {
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            }
                        }
                    ) {
                        Text("Simpan Struk (.txt)")
                    }
                    TextButton(onClick = { viewModel.dismissCompletedOrder() }) {
                        Text("Baru")
                    }
                }
            }
        )
    }

    val filteredMenus = if (state.menuSearch.isBlank()) {
        state.menuCatalog
    } else {
        val q = state.menuSearch.trim().lowercase()
        state.menuCatalog.filter {
            it.name.lowercase().includes(q) || it.category.lowercase().includes(q) || it.code.lowercase().includes(q)
        }
    }

    val menuMap = state.menuCatalog.associateBy { it.id }
    val totalBill = state.cart.entries.sumOf { (id, qty) -> (menuMap[id]?.sellingPrice ?: 0.0) * qty }
    val payNum = state.paymentAmount.toDoubleOrNull() ?: 0.0
    val changePreview = (payNum - totalBill).coerceAtLeast(0.0)

    Scaffold(
        topBar = {
            PouraTopBar(
                title = "Pemesanan Kasir (POS)",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (state.isLoadingMenus && state.menuCatalog.isEmpty()) {
            LoadingBox(modifier = Modifier.padding(innerPadding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.errorMessage?.let { err ->
                    ErrorBanner(message = err)
                }

                OutlinedTextField(
                    value = state.menuSearch,
                    onValueChange = { viewModel.onPosSearchChange(it) },
                    placeholder = { Text("Cari menu di kasir...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                    trailingIcon = {
                        if (state.menuSearch.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onPosSearchChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Bersihkan")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Pilih Menu (Kuota Porsi Real-Time)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                filteredMenus.forEach { menu ->
                    val qtyInCart = state.cart[menu.id] ?: 0
                    PosMenuItemCard(
                        menu = menu,
                        qtyInCart = qtyInCart,
                        onAdd = { viewModel.incrementCart(menu) },
                        onRemove = { viewModel.decrementCart(menu.id) }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                Text(
                    text = "Ringkasan Pembayaran",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.customerName,
                    onValueChange = { viewModel.updatePosFields(customerName = it) },
                    label = { Text("Nama Pelanggan (kosong = Pelanggan Umum)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("TUNAI", "QRIS", "DEBIT").forEach { method ->
                        FilterChip(
                            selected = state.paymentMethod == method,
                            onClick = { viewModel.updatePosFields(paymentMethod = method) },
                            label = { Text(method) }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.paymentAmount,
                    onValueChange = { viewModel.updatePosFields(paymentAmount = it) },
                    label = { Text("Nominal Pembayaran (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Total Item: ${state.cart.values.sum()} porsi",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "Total Tagihan: ${formatRupiah(totalBill)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Estimasi Kembalian: ${formatRupiah(changePreview)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { viewModel.submitOrder() },
                    enabled = !state.isSubmitting && state.cart.values.sum() > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Proses Pesanan & Potong Stok")
                    }
                }
            }
        }
    }
}

private fun String.includes(other: String): Boolean = this.contains(other)

@Composable
private fun PosMenuItemCard(
    menu: MenuDto,
    qtyInCart: Int,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = menu.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    StockStatusBadge(status = menu.availabilityStatus)
                }
                Text(
                    text = "${formatRupiah(menu.sellingPrice)} • Kuota: ${menu.availablePortions} porsi",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onRemove, enabled = qtyInCart > 0) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurangi")
                }
                Text(
                    text = qtyInCart.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(onClick = onAdd, enabled = menu.availablePortions > 0) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah")
                }
            }
        }
    }
}
