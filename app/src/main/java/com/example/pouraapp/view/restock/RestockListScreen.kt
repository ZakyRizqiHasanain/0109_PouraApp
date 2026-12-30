package com.example.pouraapp.view.restock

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.modeldata.RestockDto
import com.example.pouraapp.view.components.ErrorRetryBox
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.view.components.formatTanggalIndonesia
import com.example.pouraapp.viewmodel.RestockListUiState
import com.example.pouraapp.viewmodel.RestockViewModel

@Composable
fun RestockListScreen(
    viewModel: RestockViewModel,
    onNavigateBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (String) -> Unit
) {
    val listState by viewModel.listState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    val conflictMessage by viewModel.conflictMessage.collectAsStateWithLifecycle()
    val selectedDetail by viewModel.selectedDetail.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var deleteTarget by remember { mutableStateOf<RestockDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchRestocks()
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
            title = { Text("Hapus Catatan Restock?") },
            text = {
                Text(
                    "Hapus faktur ${target.invoiceNumber} dan tarik kembali ${formatQty(target.quantityAdded)} ${target.unit} ${target.rawMaterialName}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteRestock(target.id)
                        deleteTarget = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    conflictMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.clearConflictMessage() },
            title = { Text("Penghapusan Ditolak (409)") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearConflictMessage() }) {
                    Text("Mengerti")
                }
            }
        )
    }

    selectedDetail?.let { detail ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissDetail() },
            title = { Text(detail.invoiceNumber) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Bahan: ${detail.rawMaterialName} (${detail.rawMaterialCode})")
                    Text("Supplier: ${detail.supplierName}")
                    Text("Jumlah Masuk: ${formatQty(detail.quantityAdded)} ${detail.unit}")
                    Text("Harga Beli Satuan: ${formatRupiah(detail.purchaseUnitCost)} / ${detail.unit}")
                    Text("Total Biaya Faktur: ${formatRupiah(detail.totalCost)}")
                    Text("Stok Bahan Saat Ini: ${formatQty(detail.currentMaterialStock)} ${detail.unit}")
                    Text("Rata-Rata Modal Kini: ${formatRupiah(detail.currentMaterialUnitCost)} / ${detail.unit}")
                    if (!detail.notes.isNullOrBlank()) {
                        Text("Catatan: ${detail.notes}")
                    }
                    Text("Dicatat oleh: ${detail.createdByName}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "Tanggal: ${formatTanggalIndonesia(detail.restockDate)}",
                        style = MaterialTheme.typography.bodySmall
                    )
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
                title = "Pengadaan / Restock Bahan",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Restock")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.onSearchChange(it) },
                placeholder = { Text("Cari no. faktur, supplier, atau nama bahan baku") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Bersihkan pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            )

            when (val state = listState) {
                is RestockListUiState.Loading -> LoadingBox()
                is RestockListUiState.Error -> {
                    ErrorRetryBox(
                        message = state.message,
                        onRetry = { viewModel.fetchRestocks() }
                    )
                }
                is RestockListUiState.Success -> {
                    if (state.items.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Riwayat restock tidak ditemukan.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                RestockCard(
                                    item = item,
                                    onCardClick = { viewModel.selectDetail(item) },
                                    onEditClick = { onEditClick(item.id) },
                                    onDeleteClick = { deleteTarget = item }
                                )
                            }
                            item { Spacer(modifier = Modifier.height(72.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestockCard(
    item: RestockDto,
    onCardClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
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
                        text = item.rawMaterialName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${item.invoiceNumber} • ${item.supplierName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Text(
                    text = "+${formatQty(item.quantityAdded)} ${item.unit}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Beli: ${formatRupiah(item.purchaseUnitCost)} / ${item.unit}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Total Faktur: ${formatRupiah(item.totalCost)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Saldo Kini: ${formatQty(item.currentMaterialStock)} ${item.unit}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row {
                        IconButton(onClick = onEditClick) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Restock")
                        }
                        IconButton(onClick = onDeleteClick) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Hapus Restock",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
