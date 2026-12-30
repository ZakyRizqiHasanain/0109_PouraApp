package com.example.pouraapp.view.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.viewmodel.AuthUiState

@Composable
fun DashboardScreen(
    authState: AuthUiState,
    onOpenRawMaterials: () -> Unit,
    onOpenMenus: () -> Unit,
    onOpenPosOrder: () -> Unit,
    onOpenOrderHistory: () -> Unit,
    onOpenRestocks: () -> Unit,
    onOpenOpnamePnl: () -> Unit,
    onOpenFileStorage: () -> Unit,
    onLogoutConfirmed: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Konfirmasi Logout") },
            text = { Text("Keluar dari akun ${authState.userName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutConfirmed()
                    }
                ) {
                    Text("Ya, Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = "Dashboard Poura",
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout"
                        )
                    }
                }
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Halo, ${authState.userName.ifBlank { "Pengguna" }}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Badge(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Text(
                                text = if (authState.isOwner) "OWNER" else "KASIR",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = authState.userEmail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (authState.isOwner) {
                            "Akses Penuh: Kelola bahan baku, resep menu, restock, kasir, dan audit laba-rugi."
                        } else {
                            "Akses Kasir: Pemesanan POS, riwayat transaksi, cek kuota menu/stok bahan, dan arsip struk."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "Modul Operasional",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )

            DashboardFeatureCard(
                title = "Stok Bahan Baku (CRUDS)",
                subtitle = if (authState.isOwner) {
                    "Pantau status stok (Aman/Menipis/Habis), valuasi, dan kelola bahan baku."
                } else {
                    "Lihat daftar dan ketersediaan stok bahan baku di gudang."
                },
                icon = Icons.Default.Inventory2,
                isReady = true,
                onClick = onOpenRawMaterials
            )

            DashboardFeatureCard(
                title = "Katalog Menu & Resep HPP",
                subtitle = if (authState.isOwner) {
                    "Kelola menu, komposisi resep bahan, HPP otomatis, dan kuota porsi real-time."
                } else {
                    "Lihat katalog menu, resep, dan sisa kuota porsi tersedia saat ini."
                },
                icon = Icons.Default.RestaurantMenu,
                isReady = true,
                onClick = onOpenMenus
            )

            DashboardFeatureCard(
                title = "Pemesanan Kasir (POS)",
                subtitle = "Input pesanan pelanggan dengan pemotongan bahan otomatis.",
                icon = Icons.Default.PointOfSale,
                isReady = true,
                onClick = onOpenPosOrder
            )

            DashboardFeatureCard(
                title = "Riwayat Transaksi Kasir",
                subtitle = "Lihat daftar nota, detail margin transaksi, dan pembatalan pesanan.",
                icon = Icons.Default.History,
                isReady = true,
                onClick = onOpenOrderHistory
            )

            if (authState.isOwner) {
                DashboardFeatureCard(
                    title = "Pengadaan / Restock Bahan",
                    subtitle = "Khusus Owner: Catat belanja bahan masuk & pembaruan harga pokok rata-rata.",
                    icon = Icons.Default.LocalShipping,
                    isReady = true,
                    onClick = onOpenRestocks
                )

                DashboardFeatureCard(
                    title = "Audit Stock Opname & Laba-Rugi",
                    subtitle = "Khusus Owner: Hitung selisih stok fisik dan laporan laba bersih operasional.",
                    icon = Icons.Default.Analytics,
                    isReady = true,
                    onClick = onOpenOpnamePnl
                )
            }

            DashboardFeatureCard(
                title = "Arsip File Lokal (.txt)",
                subtitle = "Simpan, baca, dan hapus file struk maupun laporan laba-rugi offline.",
                icon = Icons.Default.Description,
                isReady = true,
                onClick = onOpenFileStorage
            )
        }
    }
}

@Composable
private fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isReady: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        enabled = isReady,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isReady) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isReady) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isReady) {
                        Badge {
                            Text("Tahap Berikutnya", modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
