package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.modeldata.ApiException
import com.example.pouraapp.modeldata.RawMaterialDetailDto
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.modeldata.RawMaterialRequest
import com.example.pouraapp.repositori.RawMaterialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface RawMaterialListUiState {
    data object Loading : RawMaterialListUiState
    data class Success(val items: List<RawMaterialDto>) : RawMaterialListUiState
    data class Error(val message: String) : RawMaterialListUiState
}

data class RawMaterialFormState(
    val id: String? = null,
    val code: String = "",
    val name: String = "",
    val category: String = "",
    val unit: String = "gram",
    val currentStock: String = "",
    val minStockAlert: String = "",
    val useTotalPurchasePrice: Boolean = true,
    val totalPurchasePrice: String = "",
    val unitCost: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class RawMaterialViewModel(
    private val repository: RawMaterialRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<RawMaterialListUiState>(RawMaterialListUiState.Loading)
    val listState: StateFlow<RawMaterialListUiState> = _listState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _formState = MutableStateFlow(RawMaterialFormState())
    val formState: StateFlow<RawMaterialFormState> = _formState.asStateFlow()

    private val _selectedDetail = MutableStateFlow<RawMaterialDetailDto?>(null)
    val selectedDetail: StateFlow<RawMaterialDetailDto?> = _selectedDetail.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _conflictMessage = MutableStateFlow<String?>(null)
    val conflictMessage: StateFlow<String?> = _conflictMessage.asStateFlow()

    fun fetchMaterials(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _listState.value = RawMaterialListUiState.Loading
            repository.getAll(query)
                .onSuccess { items ->
                    _listState.value = RawMaterialListUiState.Success(items)
                }
                .onFailure { err ->
                    _listState.value = RawMaterialListUiState.Error(
                        err.message ?: "Gagal memuat data bahan baku"
                    )
                }
        }
    }

    fun onSearchChange(newQuery: String) {
        _searchQuery.value = newQuery
        fetchMaterials(newQuery)
    }

    fun loadMaterialDetail(id: String) {
        viewModelScope.launch {
            repository.getById(id)
                .onSuccess { detail -> _selectedDetail.value = detail }
                .onFailure { err -> _actionMessage.value = err.message ?: "Gagal memuat detail bahan" }
        }
    }

    fun dismissDetail() {
        _selectedDetail.value = null
    }

    fun initNewForm() {
        _formState.value = RawMaterialFormState()
    }

    fun loadMaterialForEdit(id: String) {
        viewModelScope.launch {
            _formState.value = RawMaterialFormState(id = id, isSubmitting = true)
            repository.getById(id)
                .onSuccess { d ->
                    _formState.value = RawMaterialFormState(
                        id = d.id,
                        code = d.code,
                        name = d.name,
                        category = d.category,
                        unit = d.unit,
                        currentStock = trimTrailingZero(d.currentStock),
                        minStockAlert = trimTrailingZero(d.minStockAlert),
                        useTotalPurchasePrice = false,
                        unitCost = trimTrailingZero(d.unitCost),
                        isSubmitting = false
                    )
                }
                .onFailure { err ->
                    _formState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal memuat bahan")
                    }
                }
        }
    }

    fun updateForm(transform: (RawMaterialFormState) -> RawMaterialFormState) {
        _formState.update { transform(it).copy(errorMessage = null) }
    }

    fun saveMaterial(onSaved: () -> Unit) {
        val f = _formState.value
        val code = f.code.trim().uppercase()
        val name = f.name.trim()
        val category = f.category.trim()
        val unit = f.unit.trim().lowercase()
        val stock = f.currentStock.toDoubleOrNull()
        val minAlert = f.minStockAlert.toDoubleOrNull()

        if (code.isEmpty() || name.isEmpty() || category.isEmpty() || unit.isEmpty()) {
            _formState.update { it.copy(errorMessage = "Kode, nama, kategori, dan satuan wajib diisi") }
            return
        }
        if (code.length > 30 || name.length > 120 || category.length > 60 || unit.length > 20) {
            _formState.update {
                it.copy(errorMessage = "Kode (maks 30), nama (maks 120), kategori (maks 60), atau satuan (maks 20) terlalu panjang")
            }
            return
        }
        if (stock == null || minAlert == null || stock < 0.0 || minAlert < 0.0) {
            _formState.update { it.copy(errorMessage = "Stok dan batas minimum harus berupa angka >= 0") }
            return
        }

        val request = if (f.useTotalPurchasePrice) {
            val totalPrice = f.totalPurchasePrice.toDoubleOrNull()
            if (totalPrice == null || totalPrice < 0.0 || stock <= 0.0) {
                _formState.update {
                    it.copy(errorMessage = "Total harga beli >= 0 dan stok awal > 0 wajib diisi untuk kalkulasi otomatis")
                }
                return
            }
            RawMaterialRequest(
                code = code,
                name = name,
                category = category,
                unit = unit,
                currentStock = stock,
                minStockAlert = minAlert,
                totalPurchasePrice = totalPrice
            )
        } else {
            val cost = f.unitCost.toDoubleOrNull()
            if (cost == null || cost < 0.0) {
                _formState.update { it.copy(errorMessage = "Harga pokok satuan harus berupa angka >= 0") }
                return
            }
            RawMaterialRequest(
                code = code,
                name = name,
                category = category,
                unit = unit,
                currentStock = stock,
                minStockAlert = minAlert,
                unitCost = cost
            )
        }

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (f.id == null) {
                repository.create(request)
            } else {
                repository.update(f.id, request)
            }

            result.onSuccess {
                _formState.update { it.copy(isSubmitting = false) }
                _actionMessage.value = if (f.id == null) {
                    "Bahan baku berhasil ditambahkan"
                } else {
                    "Data bahan baku berhasil diperbarui"
                }
                fetchMaterials()
                onSaved()
            }.onFailure { err ->
                _formState.update {
                    it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal menyimpan bahan")
                }
            }
        }
    }

    fun deleteMaterial(id: String) {
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess { msg ->
                    _actionMessage.value = msg.ifBlank { "Bahan baku berhasil dihapus" }
                    fetchMaterials()
                }
                .onFailure { err ->
                    if (err is ApiException && err.code == 409) {
                        _conflictMessage.value = err.message
                    } else {
                        _actionMessage.value = err.message ?: "Gagal menghapus bahan baku"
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

    private fun trimTrailingZero(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    }
}
