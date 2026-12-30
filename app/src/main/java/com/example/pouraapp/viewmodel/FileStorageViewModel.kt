package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import com.example.pouraapp.local.FileStorageHelper
import com.example.pouraapp.local.LocalFileInfo
import com.example.pouraapp.modeldata.OrderDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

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

    fun refreshFiles() {
        _filesState.value = FileListUiState.Loading
        val files = fileStorageHelper.listFiles()
        _filesState.value = FileListUiState.Success(files)
    }

    fun openFile(fileName: String) {
        fileStorageHelper.readFileContent(fileName)
            .onSuccess { content ->
                _openedFileName.value = fileName
                _openedFileContent.value = content
            }
            .onFailure { err ->
                _actionMessage.value = err.message ?: "Gagal membaca file $fileName"
            }
    }

    fun dismissOpenedFile() {
        _openedFileName.value = null
        _openedFileContent.value = null
    }

    fun deleteFile(fileName: String) {
        fileStorageHelper.deleteFile(fileName)
            .onSuccess { deleted ->
                if (deleted) {
                    _actionMessage.value = "File $fileName dihapus dari penyimpanan lokal"
                    refreshFiles()
                } else {
                    _actionMessage.value = "Gagal menghapus file $fileName"
                }
            }
            .onFailure { err ->
                _actionMessage.value = err.message ?: "Gagal menghapus file $fileName"
            }
    }

    fun saveOrderReceipt(order: OrderDto): String {
        return fileStorageHelper.saveOrderReceipt(order)
            .fold(
                onSuccess = { info ->
                    refreshFiles()
                    "Struk tersimpan: ${info.name}"
                },
                onFailure = { err ->
                    err.message ?: "Gagal menyimpan struk .txt"
                }
            )
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }
}
