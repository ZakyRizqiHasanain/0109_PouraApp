package com.example.pouraapp.view.rawmaterial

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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.view.components.ErrorBanner
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.viewmodel.RawMaterialViewModel

@Composable
fun RawMaterialFormScreen(
    viewModel: RawMaterialViewModel,
    materialId: String?,
    onNavigateBack: () -> Unit
) {
    val form by viewModel.formState.collectAsStateWithLifecycle()

    LaunchedEffect(materialId) {
        if (materialId.isNullOrBlank()) {
            viewModel.initNewForm()
        } else {
            viewModel.loadMaterialForEdit(materialId)
        }
    }

    val isEditMode = !materialId.isNullOrBlank()
    val stockNum = form.currentStock.toDoubleOrNull() ?: 0.0
    val totalNum = form.totalPurchasePrice.toDoubleOrNull() ?: 0.0
    val estimatedUnitCost = if (form.useTotalPurchasePrice && stockNum > 0.0) {
        totalNum / stockNum
    } else {
        form.unitCost.toDoubleOrNull() ?: 0.0
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = if (isEditMode) "Ubah Bahan Baku" else "Tambah Bahan Baku",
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

            OutlinedTextField(
                value = form.code,
                onValueChange = { v -> viewModel.updateForm { it.copy(code = v) } },
                label = { Text("Kode Bahan (mis. BHN-001)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.updateForm { it.copy(name = v) } },
                label = { Text("Nama Bahan Baku") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.category,
                onValueChange = { v -> viewModel.updateForm { it.copy(category = v) } },
                label = { Text("Kategori (Biji Kopi, Dairy, Sirup, dll.)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Satuan Takaran",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("gram", "ml", "pcs").forEach { unitOption ->
                    FilterChip(
                        selected = form.unit == unitOption,
                        onClick = { viewModel.updateForm { it.copy(unit = unitOption) } },
                        label = { Text(unitOption) }
                    )
                }
            }

            OutlinedTextField(
                value = form.currentStock,
                onValueChange = { v -> viewModel.updateForm { it.copy(currentStock = v) } },
                label = { Text("Jumlah Stok (${form.unit})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.minStockAlert,
                onValueChange = { v -> viewModel.updateForm { it.copy(minStockAlert = v) } },
                label = { Text("Batas Minimum Stok Menipis (${form.unit})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Metode Input Harga Pokok",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = form.useTotalPurchasePrice,
                    onClick = { viewModel.updateForm { it.copy(useTotalPurchasePrice = true) } },
                    label = { Text("Dari Total Harga Beli") }
                )
                FilterChip(
                    selected = !form.useTotalPurchasePrice,
                    onClick = { viewModel.updateForm { it.copy(useTotalPurchasePrice = false) } },
                    label = { Text("Harga per Satuan") }
                )
            }

            if (form.useTotalPurchasePrice) {
                OutlinedTextField(
                    value = form.totalPurchasePrice,
                    onValueChange = { v -> viewModel.updateForm { it.copy(totalPurchasePrice = v) } },
                    label = { Text("Total Harga Beli Kemasan (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                OutlinedTextField(
                    value = form.unitCost,
                    onValueChange = { v -> viewModel.updateForm { it.copy(unitCost = v) } },
                    label = { Text("Harga Pokok per ${form.unit} (Rp)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Text(
                    text = "Pratinjau Harga Pokok Satuan: ${formatRupiah(estimatedUnitCost)} / ${form.unit}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.saveMaterial(onSaved = onNavigateBack) },
                enabled = !form.isSubmitting,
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
                    Text(if (isEditMode) "Simpan Perubahan" else "Simpan Bahan Baku")
                }
            }
        }
    }
}
