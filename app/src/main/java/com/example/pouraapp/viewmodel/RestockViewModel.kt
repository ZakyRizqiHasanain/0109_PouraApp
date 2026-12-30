package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.modeldata.ApiException
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.modeldata.RestockDto
import com.example.pouraapp.modeldata.RestockRequest
import com.example.pouraapp.repositori.RawMaterialRepository
import com.example.pouraapp.repositori.RestockRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface RestockListUiState {
    data object Loading : RestockListUiState
    data class Success(val items: List<RestockDto>) : RestockListUiState
    data class Error(val message: String) : RestockListUiState
}

data class RestockFormState(
    val id: String? = null,
    val rawMaterialId: String = "",
    val invoiceNumber: String = "",
    val supplierName: String = "",
    val quantityAdded: String = "",
    val useTotalCost: Boolean = true,
    val totalCost: String = "",
    val purchaseUnitCost: String = "",
    val notes: String = "",
    val availableMaterials: List<RawMaterialDto> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class RestockViewModel(
    private val restockRepository: RestockRepository,
    private val rawMaterialRepository: RawMaterialRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<RestockListUiState>(RestockListUiState.Loading)
    val listState: StateFlow<RestockListUiState> = _listState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _formState = MutableStateFlow(RestockFormState())
    val formState: StateFlow<RestockFormState> = _formState.asStateFlow()

    private val _selectedDetail = MutableStateFlow<RestockDto?>(null)
    val selectedDetail: StateFlow<RestockDto?> = _selectedDetail.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _conflictMessage = MutableStateFlow<String?>(null)
    val conflictMessage: StateFlow<String?> = _conflictMessage.asStateFlow()

    fun fetchRestocks(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _listState.value = RestockListUiState.Loading
            restockRepository.getAll(query)
                .onSuccess { items -> _listState.value = RestockListUiState.Success(items) }
                .onFailure { err ->
                    _listState.value = RestockListUiState.Error(err.message ?: "Gagal memuat riwayat restock")
                }
        }
    }

    fun onSearchChange(newQuery: String) {
        _searchQuery.value = newQuery
        fetchRestocks(newQuery)
    }

    fun selectDetail(item: RestockDto) {
        _selectedDetail.value = item
    }

    fun dismissDetail() {
        _selectedDetail.value = null
    }

    fun initNewForm() {
        viewModelScope.launch {
            _formState.value = RestockFormState(isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            _formState.value = RestockFormState(
                rawMaterialId = materials.firstOrNull()?.id ?: "",
                availableMaterials = materials,
                isSubmitting = false
            )
        }
    }

    fun loadRestockForEdit(id: String) {
        viewModelScope.launch {
            _formState.value = RestockFormState(id = id, isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            restockRepository.getById(id)
                .onSuccess { r ->
                    _formState.value = RestockFormState(
                        id = r.id,
                        rawMaterialId = r.rawMaterialId,
                        invoiceNumber = r.invoiceNumber,
                        supplierName = r.supplierName,
                        quantityAdded = trimZero(r.quantityAdded),
                        useTotalCost = true,
                        totalCost = trimZero(r.totalCost),
                        purchaseUnitCost = trimZero(r.purchaseUnitCost),
                        notes = r.notes ?: "",
                        availableMaterials = materials,
                        isSubmitting = false
                    )
                }
                .onFailure { err ->
                    _formState.update {
                        it.copy(
                            availableMaterials = materials,
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal memuat catatan restock"
                        )
                    }
                }
        }
    }

    fun updateForm(transform: (RestockFormState) -> RestockFormState) {
        _formState.update { transform(it).copy(errorMessage = null) }
    }

    fun saveRestock(onSaved: () -> Unit) {
        val f = _formState.value
        val matId = f.rawMaterialId.trim()
        val invoice = f.invoiceNumber.trim().uppercase()
        val supplier = f.supplierName.trim()
        val qty = f.quantityAdded.toDoubleOrNull()
        val notes = f.notes.trim().ifEmpty { null }

        if (matId.isEmpty() || invoice.isEmpty() || supplier.isEmpty()) {
            _formState.update { it.copy(errorMessage = "Bahan baku, nomor faktur, dan supplier wajib diisi") }
            return
        }
        if (invoice.length > 50 || supplier.length > 120 || (notes?.length ?: 0) > 1000) {
            _formState.update {
                it.copy(errorMessage = "No. faktur (maks 50), supplier (maks 120), atau catatan melebihi batas karakter")
            }
            return
        }
        if (qty == null || qty <= 0.0) {
            _formState.update { it.copy(errorMessage = "Kuantitas masuk harus lebih dari 0") }
            return
        }

        val request = if (f.useTotalCost) {
            val total = f.totalCost.toDoubleOrNull()
            if (total == null || total < 0.0) {
                _formState.update { it.copy(errorMessage = "Total biaya faktur harus >= 0") }
                return
            }
            RestockRequest(
                rawMaterialId = matId,
                invoiceNumber = invoice,
                supplierName = supplier,
                quantityAdded = qty,
                totalCost = total,
                notes = notes
            )
        } else {
            val unitCost = f.purchaseUnitCost.toDoubleOrNull()
            if (unitCost == null || unitCost < 0.0) {
                _formState.update { it.copy(errorMessage = "Harga beli satuan harus >= 0") }
                return
            }
            RestockRequest(
                rawMaterialId = matId,
                invoiceNumber = invoice,
                supplierName = supplier,
                quantityAdded = qty,
                purchaseUnitCost = unitCost,
                notes = notes
            )
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (f.id == null) {
                restockRepository.create(request)
            } else {
                restockRepository.update(f.id, request)
            }

            result.onSuccess {
                _formState.update { it.copy(isSubmitting = false) }
                _actionMessage.value = if (f.id == null) {
                    "Restock dicatat & harga rata-rata bahan diperbarui"
                } else {
                    "Catatan restock berhasil diperbarui"
                }
                fetchRestocks()
                onSaved()
            }.onFailure { err ->
                _formState.update {
                    it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal menyimpan restock")
                }
            }
        }
    }

    fun deleteRestock(id: String) {
        viewModelScope.launch {
            restockRepository.delete(id)
                .onSuccess { msg ->
                    _actionMessage.value = msg.ifBlank { "Catatan restock berhasil dihapus" }
                    fetchRestocks()
                }
                .onFailure { err ->
                    if (err is ApiException && err.code == 409) {
                        _conflictMessage.value = err.message
                    } else {
                        _actionMessage.value = err.message ?: "Gagal menghapus restock"
                    }
                }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearConflictMessage() {
        _conflictMessage.value = null
    }

    private fun trimZero(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
