package com.example.pouraapp.view.filestorage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.pouraapp.local.LocalFileInfo
import com.example.pouraapp.view.components.LoadingBox
import com.example.pouraapp.view.components.PouraTopBar
import com.example.pouraapp.viewmodel.FileListUiState
import com.example.pouraapp.viewmodel.FileStorageViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FileStorageScreen(
    viewModel: FileStorageViewModel,
    isOwner: Boolean,
    onNavigateBack: () -> Unit
) {
    val filesState by viewModel.filesState.collectAsStateWithLifecycle()
    val openedFileName by viewModel.openedFileName.collectAsStateWithLifecycle()
    val openedFileContent by viewModel.openedFileContent.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var deleteTarget by remember { mutableStateOf<LocalFileInfo?>(null) }

    LaunchedEffect(isOwner) {
        viewModel.refreshFiles(isOwner)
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
            title = { Text("Hapus File Lokal?") },
            text = { Text("Hapus permanen file ${target.name} dari folder penyimpanan lokal Poura?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteFile(target.name)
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

    if (openedFileName != null && openedFileContent != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissOpenedFile() },
            title = { Text(openedFileName ?: "") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = openedFileContent ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.dismissOpenedFile() }) {
                    Text("Tutup")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            PouraTopBar(
                title = "Arsip File Lokal (.txt)",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        when (val state = filesState) {
            is FileListUiState.Loading -> LoadingBox(modifier = Modifier.padding(innerPadding))
            is FileListUiState.Success -> {
                if (state.files.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada file lokal di folder files/poura/. Simpan struk transaksi atau ekspor laporan laba-rugi terlebih dahulu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.files, key = { it.name }) { file ->
                            LocalFileCard(
                                file = file,
                                onRead = { viewModel.openFile(file.name) },
                                onDelete = { deleteTarget = file }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocalFileCard(
    file: LocalFileInfo,
    onRead: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("id-ID")) }
    Card(
        onClick = onRead,
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${file.category} • ${file.sizeBytes} byte",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Diubah: ${dateFormat.format(Date(file.lastModified))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onRead) {
                    Icon(Icons.Default.Visibility, contentDescription = "Baca File")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Hapus File",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
