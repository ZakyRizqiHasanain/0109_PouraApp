package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.local.FileStorageHelper
import com.example.pouraapp.modeldata.ApiException
import com.example.pouraapp.modeldata.ProfitLossDto
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.modeldata.StockOpnameDto
import com.example.pouraapp.modeldata.StockOpnameRequest
import com.example.pouraapp.modeldata.StockOpnameUpdateRequest
import com.example.pouraapp.repositori.OpnameReportRepository
import com.example.pouraapp.repositori.RawMaterialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface PnlUiState {
    data object Loading : PnlUiState
    data class Success(val report: ProfitLossDto) : PnlUiState
    data class Error(val message: String) : PnlUiState
}

sealed interface OpnameListUiState {
    data object Loading : OpnameListUiState
    data class Success(val items: List<StockOpnameDto>) : OpnameListUiState
    data class Error(val message: String) : OpnameListUiState
}

data class OpnameFormState(
    val id: String? = null,
    val rawMaterialId: String = "",
    val opnameCode: String = "",
    val physicalStock: String = "",
    val reason: String = "",
    val availableMaterials: List<RawMaterialDto> = emptyList(),
    val lockedMaterialLabel: String = "",
    val lockedSystemStock: Double = 0.0,
    val lockedUnitCost: Double = 0.0,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class OpnameReportViewModel(
    private val opnameReportRepository: OpnameReportRepository,
    private val rawMaterialRepository: RawMaterialRepository,
    private val fileStorageHelper: FileStorageHelper
) : ViewModel() {

    private val _pnlState = MutableStateFlow<PnlUiState>(PnlUiState.Loading)
    val pnlState: StateFlow<PnlUiState> = _pnlState.asStateFlow()

    private val _opnameListState = MutableStateFlow<OpnameListUiState>(OpnameListUiState.Loading)
    val opnameListState: StateFlow<OpnameListUiState> = _opnameListState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _formState = MutableStateFlow(OpnameFormState())
    val formState: StateFlow<OpnameFormState> = _formState.asStateFlow()

    private val _selectedDetail = MutableStateFlow<StockOpnameDto?>(null)
    val selectedDetail: StateFlow<StockOpnameDto?> = _selectedDetail.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _dialogErrorMessage = MutableStateFlow<String?>(null)
    val dialogErrorMessage: StateFlow<String?> = _dialogErrorMessage.asStateFlow()

    fun refreshAll() {
        fetchProfitLoss()
        fetchOpnames(_searchQuery.value)
    }

    fun fetchProfitLoss() {
        viewModelScope.launch {
            _pnlState.value = PnlUiState.Loading
            opnameReportRepository.getProfitLoss()
                .onSuccess { report -> _pnlState.value = PnlUiState.Success(report) }
                .onFailure { err ->
                    _pnlState.value = PnlUiState.Error(err.message ?: "Gagal memuat laporan laba-rugi")
                }
        }
    }

    fun fetchOpnames(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _opnameListState.value = OpnameListUiState.Loading
            opnameReportRepository.getAllOpnames(query)
                .onSuccess { items -> _opnameListState.value = OpnameListUiState.Success(items) }
                .onFailure { err ->
                    _opnameListState.value = OpnameListUiState.Error(err.message ?: "Gagal memuat audit stock opname")
                }
        }
    }

    fun onSearchChange(newQuery: String) {
        _searchQuery.value = newQuery
        fetchOpnames(newQuery)
    }

    fun selectDetail(item: StockOpnameDto) {
        _selectedDetail.value = item
    }

    fun dismissDetail() {
        _selectedDetail.value = null
    }

    fun initNewForm() {
        viewModelScope.launch {
            _formState.value = OpnameFormState(isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            _formState.value = OpnameFormState(
                rawMaterialId = materials.firstOrNull()?.id ?: "",
                availableMaterials = materials,
                isSubmitting = false
            )
        }
    }

    fun loadForEdit(id: String) {
        viewModelScope.launch {
            _formState.value = OpnameFormState(id = id, isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            opnameReportRepository.getOpnameById(id)
                .onSuccess { existing ->
                    _formState.value = OpnameFormState(
                        id = existing.id,
                        rawMaterialId = existing.rawMaterialId,
                        opnameCode = existing.opnameCode,
                        physicalStock = trimZero(existing.physicalStock),
                        reason = existing.reason,
                        availableMaterials = materials,
                        lockedMaterialLabel = "${existing.rawMaterialName} (${existing.unit})",
                        lockedSystemStock = existing.systemStock,
                        lockedUnitCost = existing.unitCostSnapshot,
                        isSubmitting = false
                    )
                }
                .onFailure { err ->
                    _formState.value = OpnameFormState(
                        id = id,
                        availableMaterials = materials,
                        isSubmitting = false,
                        errorMessage = err.message ?: "Gagal memuat data opname"
                    )
                }
        }
    }

    fun updateFormFields(
        rawMaterialId: String? = null,
        opnameCode: String? = null,
        physicalStock: String? = null,
        reason: String? = null
    ) {
        _formState.update { current ->
            current.copy(
                rawMaterialId = rawMaterialId ?: current.rawMaterialId,
                opnameCode = opnameCode ?: current.opnameCode,
                physicalStock = physicalStock ?: current.physicalStock,
                reason = reason ?: current.reason,
                errorMessage = null
            )
        }
    }

    fun saveOpname(onSaved: () -> Unit) {
        val f = _formState.value
        val physicalVal = f.physicalStock.trim().toDoubleOrNull()
        val reasonClean = f.reason.trim()

        if (f.id == null && f.rawMaterialId.isBlank()) {
            _formState.update { it.copy(errorMessage = "Pilih bahan baku yang diaudit") }
            return
        }
        if (physicalVal == null || physicalVal < 0.0) {
            _formState.update { it.copy(errorMessage = "Stok fisik harus berupa angka >= 0") }
            return
        }
        if (reasonClean.isBlank()) {
            _formState.update { it.copy(errorMessage = "Alasan audit wajib diisi") }
            return
        }
        val codeClean = f.opnameCode.trim()
        if (codeClean.length > 50 || reasonClean.length > 200) {
            _formState.update {
                it.copy(errorMessage = "Kode opname (maks 50) atau alasan audit (maks 200) terlalu panjang")
            }
            return
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (f.id == null) {
                val codeClean = f.opnameCode.trim().takeIf { it.isNotEmpty() }
                opnameReportRepository.createOpname(
                    StockOpnameRequest(
                        rawMaterialId = f.rawMaterialId,
                        opnameCode = codeClean,
                        physicalStock = physicalVal,
                        reason = reasonClean
                    )
                )
            } else {
                opnameReportRepository.updateOpname(
                    f.id,
                    StockOpnameUpdateRequest(
                        physicalStock = physicalVal,
                        reason = reasonClean
                    )
                )
            }

            result.onSuccess {
                _formState.update { it.copy(isSubmitting = false) }
                _actionMessage.value = if (f.id == null) {
                    "Audit stock opname disimpan & stok bahan disinkronkan"
                } else {
                    "Audit stock opname berhasil diperbarui"
                }
                refreshAll()
                onSaved()
            }.onFailure { err ->
                _formState.update {
                    it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal menyimpan stock opname")
                }
            }
        }
    }

    fun deleteOpname(id: String) {
        viewModelScope.launch {
            opnameReportRepository.deleteOpname(id)
                .onSuccess { msg ->
                    _actionMessage.value = msg.ifBlank { "Audit stock opname dihapus & stok dikembalikan" }
                    refreshAll()
                }
                .onFailure { err ->
                    if (err is ApiException && (err.code == 403 || err.code == 409)) {
                        _dialogErrorMessage.value = err.message
                    } else {
                        _actionMessage.value = err.message ?: "Gagal menghapus audit opname"
                    }
                }
        }
    }

    fun exportCurrentPnlToTxt() {
        val pnl = (_pnlState.value as? PnlUiState.Success)?.report
        if (pnl == null) {
            _actionMessage.value = "Laporan laba-rugi belum siap untuk diekspor"
            return
        }
        val opnames = (_opnameListState.value as? OpnameListUiState.Success)?.items ?: emptyList()
        viewModelScope.launch {
            fileStorageHelper.saveProfitLossReport(pnl, opnames)
                .onSuccess { fileInfo ->
                    _actionMessage.value = "Laporan tersimpan ke ${fileInfo.name} (${fileInfo.sizeBytes} byte)"
                }
                .onFailure { err ->
                    _actionMessage.value = err.message ?: "Gagal mengekspor laporan ke .txt"
                }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearDialogErrorMessage() {
        _dialogErrorMessage.value = null
    }

    private fun trimZero(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
