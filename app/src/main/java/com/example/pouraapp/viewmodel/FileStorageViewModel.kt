package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.local.FileStorageHelper
import com.example.pouraapp.local.LocalFileInfo
import com.example.pouraapp.modeldata.OrderDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface FileListUiState {
    data object Loading : FileListUiState
    data class Success(val files: List<LocalFileInfo>) : FileListUiState
}

class FileStorageViewModel(
    private val fileStorageHelper: FileStorageHelper
) : ViewModel() {

    private val _filesState = MutableStateFlow<FileListUiState>(FileListUiState.Loading)
    val filesState: StateFlow<FileListUiState> = _filesState.asStateFlow()

    private val _openedFileName = MutableStateFlow<String?>(null)
    val openedFileName: StateFlow<String?> = _openedFileName.asStateFlow()

    private val _openedFileContent = MutableStateFlow<String?>(null)
    val openedFileContent: StateFlow<String?> = _openedFileContent.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var lastIsOwner: Boolean = true

    fun refreshFiles(isOwner: Boolean = lastIsOwner) {
        lastIsOwner = isOwner
        viewModelScope.launch {
            _filesState.value = FileListUiState.Loading
            val allFiles = fileStorageHelper.listFiles()
            val visibleFiles = if (isOwner) {
                allFiles
            } else {
                // Kasir hanya memiliki akses arsip struk transaksi sesuai Bab 2.3 SRS
                allFiles.filter { it.category == "Struk Kasir" }
            }
            _filesState.value = FileListUiState.Success(visibleFiles)
        }
    }

    fun openFile(fileName: String) {
        if (!lastIsOwner && fileName.startsWith("LAPORAN", ignoreCase = true)) {
            _actionMessage.value = "Akses ditolak: Laporan laba-rugi khusus untuk Owner"
            return
        }
        viewModelScope.launch {
            fileStorageHelper.readFileContent(fileName)
                .onSuccess { content ->
                    _openedFileName.value = fileName
                    _openedFileContent.value = content
                }
                .onFailure { err ->
                    _actionMessage.value = err.message ?: "Gagal membaca file $fileName"
                }
        }
    }

    fun dismissOpenedFile() {
        _openedFileName.value = null
        _openedFileContent.value = null
    }

    fun deleteFile(fileName: String) {
        if (!lastIsOwner && fileName.startsWith("LAPORAN", ignoreCase = true)) {
            _actionMessage.value = "Akses ditolak: Laporan laba-rugi khusus untuk Owner"
            return
        }
        viewModelScope.launch {
            fileStorageHelper.deleteFile(fileName)
                .onSuccess { deleted ->
                    if (deleted) {
                        _actionMessage.value = "File $fileName dihapus dari penyimpanan lokal"
                        refreshFiles(lastIsOwner)
                    } else {
                        _actionMessage.value = "Gagal menghapus file $fileName"
                    }
                }
                .onFailure { err ->
                    _actionMessage.value = err.message ?: "Gagal menghapus file $fileName"
                }
        }
    }

    fun saveOrderReceipt(order: OrderDto, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            val msg = fileStorageHelper.saveOrderReceipt(order)
                .fold(
                    onSuccess = { info ->
                        refreshFiles(lastIsOwner)
                        "Struk tersimpan: ${info.name}"
                    },
                    onFailure = { err ->
                        err.message ?: "Gagal menyimpan struk .txt"
                    }
                )
            _actionMessage.value = msg
            onSaved(msg)
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
