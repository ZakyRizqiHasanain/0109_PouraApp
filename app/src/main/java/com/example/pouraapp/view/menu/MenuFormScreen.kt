package com.example.pouraapp.view.menu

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.view.components.ErrorBanner
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.view.components.formatQty
import com.example.pouraapp.view.components.formatRupiah
import com.example.pouraapp.viewmodel.MenuViewModel
import kotlin.math.floor

@Composable
fun MenuFormScreen(
    viewModel: MenuViewModel,
    menuId: String?,
    onNavigateBack: () -> Unit
) {
    val form by viewModel.formState.collectAsStateWithLifecycle()

    LaunchedEffect(menuId) {
        if (menuId.isNullOrBlank()) {
            viewModel.initNewForm()
        } else {
            viewModel.loadMenuForEdit(menuId)
        }
    }

    val isEditMode = !menuId.isNullOrBlank()
    val materialMap = remember(form.availableMaterials) {
        form.availableMaterials.associateBy { it.id }
    }

    val sellingPriceNum = form.sellingPrice.toDoubleOrNull() ?: 0.0
    var estimatedHpp = 0.0
    var minPortions = if (form.recipeRows.isNotEmpty()) Int.MAX_VALUE else 0
    for (row in form.recipeRows) {
        val mat = materialMap[row.rawMaterialId]
        val qty = row.quantityNeeded.toDoubleOrNull() ?: 0.0
        if (mat != null && qty > 0.0) {
            estimatedHpp += qty * mat.unitCost
            val portions = floor(mat.currentStock / qty).toInt()
            if (portions < minPortions) minPortions = portions
        }
    }
    val estimatedPortions = if (minPortions == Int.MAX_VALUE) 0 else minPortions
    val estimatedMargin = sellingPriceNum - estimatedHpp

    Scaffold(
        topBar = {
            PouraTopBar(
                title = if (isEditMode) "Ubah Menu & Resep" else "Tambah Menu & Resep",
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
                label = { Text("Kode Menu (mis. MN-001)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.name,
                onValueChange = { v -> viewModel.updateForm { it.copy(name = v) } },
                label = { Text("Nama Menu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.category,
                onValueChange = { v -> viewModel.updateForm { it.copy(category = v) } },
                label = { Text("Kategori (Kopi, Non-Kopi, Makanan)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.sellingPrice,
                onValueChange = { v -> viewModel.updateForm { it.copy(sellingPrice = v) } },
                label = { Text("Harga Jual (Rp)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = form.description,
                onValueChange = { v -> viewModel.updateForm { it.copy(description = v) } },
                label = { Text("Deskripsi / Catatan Penyajian (opsional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Komposisi Resep per 1 Porsi",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = { viewModel.addRecipeRow() },
                    enabled = form.availableMaterials.isNotEmpty()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Tambah Bahan")
                }
            }

            if (form.availableMaterials.isEmpty()) {
                ErrorBanner("Belum ada bahan baku tersedia. Tambahkan bahan baku terlebih dahulu.")
            }

            form.recipeRows.forEachIndexed { index, row ->
                val selectedMaterial = materialMap[row.rawMaterialId]
                var dropdownExpanded by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Bahan #${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (form.recipeRows.size > 1) {
                                IconButton(onClick = { viewModel.removeRecipeRow(index) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Baris Bahan",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { dropdownExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = selectedMaterial?.let {
                                        "${it.name} (${formatRupiah(it.unitCost)}/${it.unit})"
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
                                            Text(
                                                "${mat.name} • Stok ${formatQty(mat.currentStock)} ${mat.unit} (${formatRupiah(mat.unitCost)})"
                                            )
                                        },
                                        onClick = {
                                            viewModel.updateRecipeRow(index, materialId = mat.id)
                                            dropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = row.quantityNeeded,
                            onValueChange = { qty ->
                                viewModel.updateRecipeRow(index, quantityNeeded = qty)
                            },
                            label = {
                                val unitLabel = selectedMaterial?.unit ?: "satuan"
                                Text("Takaran per porsi ($unitLabel)")
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Pratinjau Kalkulasi Otomatis",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Estimasi HPP per Porsi: ${formatRupiah(estimatedHpp)}")
                    Text("Estimasi Margin Laba: ${formatRupiah(estimatedMargin)}")
                    Text("Estimasi Kuota Tersedia: $estimatedPortions porsi")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = { viewModel.saveMenu(onSaved = onNavigateBack) },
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
                    Text(if (isEditMode) "Simpan Perubahan Menu" else "Simpan Menu & Resep")
                }
            }
        }
    }
}
