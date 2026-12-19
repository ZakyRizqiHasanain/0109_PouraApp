package com.example.pouraapp.view.rawmaterial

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
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.view.components.ErrorRetryBox
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.StockStatusBadge
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.viewmodel.RawMaterialListUiState
import com.example.pouraapp.viewmodel.RawMaterialViewModel

@Composable
fun RawMaterialListScreen(
    viewModel: RawMaterialViewModel,
    isOwner: Boolean,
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
    var deleteTarget by remember { mutableStateOf<RawMaterialDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.fetchMaterials()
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
            title = { Text("Hapus Bahan Baku?") },
            text = { Text("Yakin ingin menghapus ${target.name} (${target.code})?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteMaterial(target.id)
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
            title = { Text("${detail.name} (${detail.code})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Kategori: ${detail.category}")
                    Text("Stok Saat Ini: ${formatQty(detail.currentStock)} ${detail.unit}")
                    Text("Batas Minimum: ${formatQty(detail.minStockAlert)} ${detail.unit}")
                    Text("Harga Satuan: ${formatRupiah(detail.unitCost)} / ${detail.unit}")
                    Text("Valuasi Aset: ${formatRupiah(detail.totalValuation)}")
                    Text("Status: ${detail.stockStatus}")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Digunakan di Menu (${detail.usedInMenusCount}):", fontWeight = FontWeight.SemiBold)
                    if (detail.usedInMenus.isEmpty()) {
                        Text("- Belum dipakai pada resep menu mana pun")
                    } else {
                        detail.usedInMenus.forEach { menu ->
                            Text("- ${menu.name} (${formatQty(menu.quantityNeeded)} ${detail.unit}/porsi)")
                        }
                    }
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
                title = "Stok Bahan Baku",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (isOwner) {
                FloatingActionButton(onClick = onAddClick) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Tambah Bahan Baku")
                }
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
                placeholder = { Text("Cari nama, kode, kategori, atau status (Aman/Menipis/Habis)") },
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
                is RawMaterialListUiState.Loading -> LoadingBox()
                is RawMaterialListUiState.Error -> {
                    ErrorRetryBox(
                        message = state.message,
                        onRetry = { viewModel.fetchMaterials() }
                    )
                }
                is RawMaterialListUiState.Success -> {
                    if (state.items.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada data bahan baku yang cocok.",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.items, key = { it.id }) { item ->
                                RawMaterialCard(
                                    item = item,
                                    isOwner = isOwner,
                                    onCardClick = { viewModel.loadMaterialDetail(item.id) },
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
private fun RawMaterialCard(
    item: RawMaterialDto,
    isOwner: Boolean,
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
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${item.code} • ${item.category}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                StockStatusBadge(status = item.stockStatus)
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
                        text = "Stok: ${formatQty(item.currentStock)} ${item.unit}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Harga: ${formatRupiah(item.unitCost)} / ${item.unit}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Valuasi: ${formatRupiah(item.totalValuation)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Dipakai di ${item.usedInMenusCount} menu",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isOwner) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEditClick) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Ubah Bahan")
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Hapus Bahan",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
