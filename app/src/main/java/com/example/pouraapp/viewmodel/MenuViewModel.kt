package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.modeldata.ApiException
import com.example.pouraapp.modeldata.MenuDto
import com.example.pouraapp.modeldata.MenuRequest
import com.example.pouraapp.modeldata.RawMaterialDto
import com.example.pouraapp.modeldata.RecipeInputDto
import com.example.pouraapp.repositori.MenuRepository
import com.example.pouraapp.repositori.RawMaterialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface MenuListUiState {
    data object Loading : MenuListUiState
    data class Success(val items: List<MenuDto>) : MenuListUiState
    data class Error(val message: String) : MenuListUiState
}

data class RecipeRowInput(
    val rawMaterialId: String = "",
    val quantityNeeded: String = ""
)

data class MenuFormState(
    val id: String? = null,
    val code: String = "",
    val name: String = "",
    val category: String = "",
    val sellingPrice: String = "",
    val description: String = "",
    val recipeRows: List<RecipeRowInput> = listOf(RecipeRowInput()),
    val availableMaterials: List<RawMaterialDto> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class MenuViewModel(
    private val menuRepository: MenuRepository,
    private val rawMaterialRepository: RawMaterialRepository
) : ViewModel() {

    private val _listState = MutableStateFlow<MenuListUiState>(MenuListUiState.Loading)
    val listState: StateFlow<MenuListUiState> = _listState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _formState = MutableStateFlow(MenuFormState())
    val formState: StateFlow<MenuFormState> = _formState.asStateFlow()

    private val _selectedDetail = MutableStateFlow<MenuDto?>(null)
    val selectedDetail: StateFlow<MenuDto?> = _selectedDetail.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _conflictMessage = MutableStateFlow<String?>(null)
    val conflictMessage: StateFlow<String?> = _conflictMessage.asStateFlow()

    fun fetchMenus(query: String = _searchQuery.value) {
        viewModelScope.launch {
            _listState.value = MenuListUiState.Loading
            menuRepository.getAll(query)
                .onSuccess { items -> _listState.value = MenuListUiState.Success(items) }
                .onFailure { err ->
                    _listState.value = MenuListUiState.Error(err.message ?: "Gagal memuat katalog menu")
                }
        }
    }

    fun onSearchChange(newQuery: String) {
        _searchQuery.value = newQuery
        fetchMenus(newQuery)
    }

    fun loadMenuDetail(id: String) {
        viewModelScope.launch {
            menuRepository.getById(id)
                .onSuccess { detail -> _selectedDetail.value = detail }
                .onFailure { err -> _actionMessage.value = err.message ?: "Gagal memuat detail menu" }
        }
    }

    fun dismissDetail() {
        _selectedDetail.value = null
    }

    fun initNewForm() {
        viewModelScope.launch {
            _formState.value = MenuFormState(isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            val defaultRow = if (materials.isNotEmpty()) {
                RecipeRowInput(rawMaterialId = materials.first().id, quantityNeeded = "")
            } else {
                RecipeRowInput()
            }
            _formState.value = MenuFormState(
                recipeRows = listOf(defaultRow),
                availableMaterials = materials,
                isSubmitting = false
            )
        }
    }

    fun loadMenuForEdit(id: String) {
        viewModelScope.launch {
            _formState.value = MenuFormState(id = id, isSubmitting = true)
            val materials = rawMaterialRepository.getAll().getOrElse { emptyList() }
            menuRepository.getById(id)
                .onSuccess { m ->
                    val rows = m.recipes.map {
                        RecipeRowInput(
                            rawMaterialId = it.rawMaterialId,
                            quantityNeeded = trimZero(it.quantityNeeded)
                        )
                    }.ifEmpty { listOf(RecipeRowInput()) }

                    _formState.value = MenuFormState(
                        id = m.id,
                        code = m.code,
                        name = m.name,
                        category = m.category,
                        sellingPrice = trimZero(m.sellingPrice),
                        description = m.description ?: "",
                        recipeRows = rows,
                        availableMaterials = materials,
                        isSubmitting = false
                    )
                }
                .onFailure { err ->
                    _formState.update {
                        it.copy(
                            availableMaterials = materials,
                            isSubmitting = false,
                            errorMessage = err.message ?: "Gagal memuat data menu"
                        )
                    }
                }
        }
    }

    fun updateForm(transform: (MenuFormState) -> MenuFormState) {
        _formState.update { transform(it).copy(errorMessage = null) }
    }

    fun addRecipeRow() {
        _formState.update { state ->
            val usedIds = state.recipeRows.map { it.rawMaterialId }.toSet()
            val nextMaterial = state.availableMaterials.firstOrNull { it.id !in usedIds }
            state.copy(
                recipeRows = state.recipeRows + RecipeRowInput(rawMaterialId = nextMaterial?.id ?: ""),
                errorMessage = null
            )
        }
    }

    fun removeRecipeRow(index: Int) {
        _formState.update { state ->
            if (state.recipeRows.size <= 1) return@update state
            state.copy(
                recipeRows = state.recipeRows.filterIndexed { i, _ -> i != index },
                errorMessage = null
            )
        }
    }

    fun updateRecipeRow(index: Int, materialId: String? = null, quantityNeeded: String? = null) {
        _formState.update { state ->
            val updated = state.recipeRows.mapIndexed { i, row ->
                if (i == index) {
                    row.copy(
                        rawMaterialId = materialId ?: row.rawMaterialId,
                        quantityNeeded = quantityNeeded ?: row.quantityNeeded
                    )
                } else {
                    row
                }
            }
            state.copy(recipeRows = updated, errorMessage = null)
        }
    }

    fun saveMenu(onSaved: () -> Unit) {
        val f = _formState.value
        val code = f.code.trim().uppercase()
        val name = f.name.trim()
        val category = f.category.trim()
        val sellingPrice = f.sellingPrice.toDoubleOrNull()
        val description = f.description.trim().ifEmpty { null }

        if (code.isEmpty() || name.isEmpty() || category.isEmpty()) {
            _formState.update { it.copy(errorMessage = "Kode, nama, dan kategori menu wajib diisi") }
            return
        }
        if (code.length > 30 || name.length > 120 || category.length > 60 || (description?.length ?: 0) > 1000) {
            _formState.update {
                it.copy(errorMessage = "Panjang kode (maks 30), nama (maks 120), kategori (maks 60), atau deskripsi melebihi batas")
            }
            return
        }
        if (sellingPrice == null || sellingPrice < 0.0) {
            _formState.update { it.copy(errorMessage = "Harga jual menu harus berupa angka >= 0") }
            return
        }

        val recipeInputs = mutableListOf<RecipeInputDto>()
        val seenIds = mutableSetOf<String>()
        for (row in f.recipeRows) {
            val matId = row.rawMaterialId.trim()
            val qty = row.quantityNeeded.toDoubleOrNull()
            if (matId.isEmpty() || qty == null || qty <= 0.0) {
                _formState.update {
                    it.copy(errorMessage = "Semua baris resep wajib memilih bahan baku dan takaran > 0")
                }
                return
            }
            if (!seenIds.add(matId)) {
                _formState.update {
                    it.copy(errorMessage = "Bahan baku tidak boleh dipilih ganda dalam satu resep")
                }
                return
            }
            recipeInputs.add(RecipeInputDto(rawMaterialId = matId, quantityNeeded = qty))
        }

        val request = MenuRequest(
            code = code,
            name = name,
            category = category,
            sellingPrice = sellingPrice,
            description = description,
            recipes = recipeInputs
        )

        viewModelScope.launch {
            _formState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = if (f.id == null) {
                menuRepository.create(request)
            } else {
                menuRepository.update(f.id, request)
            }

            result.onSuccess {
                _formState.update { it.copy(isSubmitting = false) }
                _actionMessage.value = if (f.id == null) {
                    "Menu dan resep berhasil ditambahkan"
                } else {
                    "Menu dan resep berhasil diperbarui"
                }
                fetchMenus()
                onSaved()
            }.onFailure { err ->
                _formState.update {
                    it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal menyimpan menu")
                }
            }
        }
    }

    fun deleteMenu(id: String) {
        viewModelScope.launch {
            menuRepository.delete(id)
                .onSuccess { msg ->
                    _actionMessage.value = msg.ifBlank { "Menu berhasil dihapus" }
                    fetchMenus()
                }
                .onFailure { err ->
                    if (err is ApiException && err.code == 409) {
                        _conflictMessage.value = err.message
                    } else {
                        _actionMessage.value = err.message ?: "Gagal menghapus menu"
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
