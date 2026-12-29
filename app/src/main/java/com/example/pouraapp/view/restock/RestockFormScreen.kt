package com.example.pouraapp.view.restock

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.view.components.ErrorBanner
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.viewmodel.RestockViewModel

@Composable
fun RestockFormScreen(
    viewModel: RestockViewModel,
    restockId: String?,
    onNavigateBack: () -> Unit
) {
    val form by viewModel.formState.collectAsStateWithLifecycle()
    var dropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(restockId) {
        if (restockId.isNullOrBlank()) {
            viewModel.initNewForm()
        } else {
            viewModel.loadRestockForEdit(restockId)
        }
    }

    val isEditMode = !restockId.isNullOrBlank()
    val selectedMaterial = form.availableMaterials.firstOrNull { it.id == form.rawMaterialId }
    val unitLabel = selectedMaterial?.unit ?: "satuan"

    val qtyNum = form.quantityAdded.toDoubleOrNull() ?: 0.0
    val purchaseUnitCostNum = if (form.useTotalCost) {
        val total = form.totalCost.toDoubleOrNull() ?: 0.0
        if (qtyNum > 0.0) total / qtyNum else 0.0
    } else {
        form.purchaseUnitCost.toDoubleOrNull() ?: 0.0
    }
    val totalCostNum = if (form.useTotalCost) {
        form.totalCost.toDoubleOrNull() ?: 0.0
    } else {
        qtyNum * purchaseUnitCostNum
    }

    val oldStock = selectedMaterial?.currentStock ?: 0.0
    val oldCost = selectedMaterial?.unitCost ?: 0.0
    val wmaPreview = if (!isEditMode && (oldStock + qtyNum) > 0.0) {
        ((oldStock * oldCost) + (qtyNum * purchaseUnitCostNum)) / (oldStock + qtyNum)
    } else {
        purchaseUnitCostNum
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = if (isEditMode) "Ubah Catatan Restock" else "Catat Pengadaan Restock",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            form.errorMessage?.let { error ->
                ErrorBanner(message = error)
            }

            Text(
                text = "Pilih Bahan Baku",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { dropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = selectedMaterial?.let {
                            "${it.name} (Stok: ${formatQty(it.currentStock)} ${it.unit})"
                        } ?: "Pilih Bahan Baku",
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    form.availableMaterials.forEach { mat ->
                        DropdownMenuItem(
                            text = {
                                Text("${mat.name} • Stok ${formatQty(mat.currentStock)} ${mat.unit} (${formatRupiah(mat.unitCost)})")
                            },
                            onClick = {
                                viewModel.updateForm { it.copy(rawMaterialId = mat.id) }
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = form.invoiceNumber,
                onValueChange = { v -> viewModel.updateForm { it.copy(invoiceNumber = v) } },
                label = { Text("Nomor Faktur (mis. INV-20261229-01)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.supplierName,
                onValueChange = { v -> viewModel.updateForm { it.copy(supplierName = v) } },
                label = { Text("Nama Pemasok (Supplier)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.quantityAdded,
                onValueChange = { v -> viewModel.updateForm { it.copy(quantityAdded = v) } },
                label = { Text("Kuantitas Masuk ($unitLabel)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Metode Input Biaya Belanja",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = form.useTotalCost,
                    onClick = { viewModel.updateForm { it.copy(useTotalCost = true) } },
                    label = { Text("Total Harga Nota") }
                )
                FilterChip(
                    selected = !form.useTotalCost,
                    onClick = { viewModel.updateForm { it.copy(useTotalCost = false) } },
                    label = { Text("Harga per $unitLabel") }
                )
            }

            if (form.useTotalCost) {
                OutlinedTextField(
                    value = form.totalCost,
                    onValueChange = { v -> viewModel.updateForm { it.copy(totalCost = v) } },
                    label = { Text("Total Biaya Faktur (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = form.purchaseUnitCost,
                    onValueChange = { v -> viewModel.updateForm { it.copy(purchaseUnitCost = v) } },
                    label = { Text("Harga Beli per $unitLabel (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = form.notes,
                onValueChange = { v -> viewModel.updateForm { it.copy(notes = v) } },
                label = { Text("Catatan (opsional)") },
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
                        text = "Pratinjau Kalkulasi Restock",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Harga Beli Satuan: ${formatRupiah(purchaseUnitCostNum)} / $unitLabel")
                    Text("Total Biaya Faktur: ${formatRupiah(totalCostNum)}")
                    if (!isEditMode) {
                        Text("Estimasi Harga Rata-Rata Baru (WMA): ${formatRupiah(wmaPreview)} / $unitLabel")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.saveRestock(onSaved = onNavigateBack) },
                enabled = !form.isSubmitting && form.availableMaterials.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (form.isSubmitting) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (isEditMode) "Simpan Perubahan Restock" else "Simpan Restock")
                }
            }
        }
    }
}
