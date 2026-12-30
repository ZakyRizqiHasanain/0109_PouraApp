package com.example.pouraapp.view.opname

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.example.pouraapp.viewmodel.OpnameReportViewModel

@Composable
fun OpnameFormScreen(
    viewModel: OpnameReportViewModel,
    opnameId: String?,
    onNavigateBack: () -> Unit
) {
    val form by viewModel.formState.collectAsStateWithLifecycle()
    var dropdownExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(opnameId) {
        if (opnameId.isNullOrBlank()) {
            viewModel.initNewForm()
        } else {
            viewModel.loadForEdit(opnameId)
        }
    }

    val isEditMode = !opnameId.isNullOrBlank()
    val selectedMaterial = form.availableMaterials.firstOrNull { it.id == form.rawMaterialId }
    val systemStockPreview = if (isEditMode) {
        form.lockedSystemStock
    } else {
        selectedMaterial?.currentStock ?: 0.0
    }
    val unitCostPreview = if (isEditMode) {
        form.lockedUnitCost
    } else {
        selectedMaterial?.unitCost ?: 0.0
    }
    val unitLabel = if (isEditMode) "" else (selectedMaterial?.unit ?: "")
    val physicalVal = form.physicalStock.toDoubleOrNull()
    val discrepancyPreview = if (physicalVal != null) physicalVal - systemStockPreview else 0.0
    val impactPreview = discrepancyPreview * unitCostPreview
    val statusPreview = when {
        physicalVal == null -> "-"
        discrepancyPreview < 0.0 -> "Defisit"
        discrepancyPreview > 0.0 -> "Surplus"
        else -> "Sesuai"
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = if (isEditMode) "Koreksi Audit Stock Opname" else "Catat Audit Stock Opname",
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
            form.errorMessage?.let { msg ->
                ErrorBanner(message = msg)
            }

            if (isEditMode) {
                OutlinedTextField(
                    value = form.opnameCode,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Kode Audit") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.lockedMaterialLabel,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("Bahan Baku") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text("Pilih Bahan Baku", style = MaterialTheme.typography.labelLarge)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { dropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val label = selectedMaterial?.let {
                            "${it.name} (Stok Sistem: ${formatQty(it.currentStock)} ${it.unit})"
                        } ?: "Pilih bahan baku..."
                        Text(label, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        form.availableMaterials.forEach { mat ->
                            DropdownMenuItem(
                                text = { Text("${mat.name} (${formatQty(mat.currentStock)} ${mat.unit})") },
                                onClick = {
                                    viewModel.updateFormFields(rawMaterialId = mat.id)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = form.opnameCode,
                    onValueChange = { viewModel.updateFormFields(opnameCode = it) },
                    label = { Text("Kode Opname (Opsional, kosong = otomatis)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = form.physicalStock,
                onValueChange = { viewModel.updateFormFields(physicalStock = it) },
                label = {
                    Text(
                        if (unitLabel.isNotBlank()) "Hasil Hitung Stok Fisik ($unitLabel)"
                        else "Hasil Hitung Stok Fisik"
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.reason,
                onValueChange = { viewModel.updateFormFields(reason = it) },
                label = { Text("Alasan / Catatan Audit") },
                placeholder = { Text("Contoh: Tumpah saat shift malam / susut penguapan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Simulasi Dampak Selisih",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Stok Sistem Acuan: ${formatQty(systemStockPreview)} $unitLabel",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Selisih: ${formatQty(discrepancyPreview)} $unitLabel ($statusPreview)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Estimasi Dampak Laba-Rugi: ${formatRupiah(impactPreview)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.saveOpname(onSaved = onNavigateBack) },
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
                    Text(if (isEditMode) "Simpan Koreksi Opname" else "Simpan Audit & Sinkronkan Stok")
                }
            }
        }
    }
}
