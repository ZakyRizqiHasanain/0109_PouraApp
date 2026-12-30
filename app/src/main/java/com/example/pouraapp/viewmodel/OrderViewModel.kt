package com.example.pouraapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pouraapp.local.FileStorageHelper
import com.example.pouraapp.modeldata.ApiException
import com.example.pouraapp.modeldata.CreateOrderRequest
import com.example.pouraapp.modeldata.MenuDto
import com.example.pouraapp.modeldata.OrderCartItemInput
import com.example.pouraapp.modeldata.OrderDto
import com.example.pouraapp.modeldata.OrderSummaryDto
import com.example.pouraapp.modeldata.UpdateOrderRequest
import com.example.pouraapp.repositori.MenuRepository
import com.example.pouraapp.repositori.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PosOrderUiState(
    val isLoadingMenus: Boolean = false,
    val menuCatalog: List<MenuDto> = emptyList(),
    val menuSearch: String = "",
    val cart: Map<String, Int> = emptyMap(),
    val customerName: String = "",
    val paymentMethod: String = "TUNAI",
    val paymentAmount: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val completedOrder: OrderDto? = null,
    val savedReceiptFileName: String? = null
)

sealed interface OrderHistoryUiState {
    data object Loading : OrderHistoryUiState
    data class Success(val summary: OrderSummaryDto, val items: List<OrderDto>) : OrderHistoryUiState
    data class Error(val message: String) : OrderHistoryUiState
}

class OrderViewModel(
    private val orderRepository: OrderRepository,
    private val menuRepository: MenuRepository,
    private val fileStorageHelper: FileStorageHelper
) : ViewModel() {

    private val _posState = MutableStateFlow(PosOrderUiState())
    val posState: StateFlow<PosOrderUiState> = _posState.asStateFlow()

    private val _historyState = MutableStateFlow<OrderHistoryUiState>(OrderHistoryUiState.Loading)
    val historyState: StateFlow<OrderHistoryUiState> = _historyState.asStateFlow()

    private val _historySearch = MutableStateFlow("")
    val historySearch: StateFlow<String> = _historySearch.asStateFlow()

    private val _selectedOrder = MutableStateFlow<OrderDto?>(null)
    val selectedOrder: StateFlow<OrderDto?> = _selectedOrder.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _lockedPeriodMessage = MutableStateFlow<String?>(null)
    val lockedPeriodMessage: StateFlow<String?> = _lockedPeriodMessage.asStateFlow()

    fun loadPosCatalog() {
        viewModelScope.launch {
            _posState.update { it.copy(isLoadingMenus = true, errorMessage = null) }
            menuRepository.getAll()
                .onSuccess { menus ->
                    _posState.update { it.copy(isLoadingMenus = false, menuCatalog = menus) }
                }
                .onFailure { err ->
                    _posState.update {
                        it.copy(isLoadingMenus = false, errorMessage = err.message ?: "Gagal memuat menu")
                    }
                }
        }
    }

    fun onPosSearchChange(query: String) {
        _posState.update { it.copy(menuSearch = query) }
    }

    fun incrementCart(menu: MenuDto) {
        val currentQty = _posState.value.cart[menu.id] ?: 0
        if (currentQty >= menu.availablePortions) {
            _posState.update {
                it.copy(errorMessage = "Kuota ${menu.name} tersisa ${menu.availablePortions} porsi")
            }
            return
        }
        _posState.update { state ->
            state.copy(
                cart = state.cart + (menu.id to (currentQty + 1)),
                errorMessage = null
            )
        }
    }

    fun decrementCart(menuId: String) {
        _posState.update { state ->
            val currentQty = state.cart[menuId] ?: 0
            val nextCart = if (currentQty <= 1) {
                state.cart - menuId
            } else {
                state.cart + (menuId to (currentQty - 1))
            }
            state.copy(cart = nextCart, errorMessage = null)
        }
    }

    fun updatePosFields(
        customerName: String? = null,
        paymentMethod: String? = null,
        paymentAmount: String? = null
    ) {
        _posState.update { state ->
            state.copy(
                customerName = customerName ?: state.customerName,
                paymentMethod = paymentMethod ?: state.paymentMethod,
                paymentAmount = paymentAmount ?: state.paymentAmount,
                errorMessage = null
            )
        }
    }

    fun submitOrder() {
        val s = _posState.value
        val cartItems = s.cart.entries.filter { it.value > 0 }
        if (cartItems.isEmpty()) {
            _posState.update { it.copy(errorMessage = "Pilih minimal 1 menu ke keranjang pesanan") }
            return
        }

        val menuMap = s.menuCatalog.associateBy { it.id }
        val totalBill = cartItems.sumOf { (id, qty) -> (menuMap[id]?.sellingPrice ?: 0.0) * qty }
        val payAmt = s.paymentAmount.toDoubleOrNull()
        if (payAmt == null || payAmt < totalBill) {
            _posState.update {
                it.copy(errorMessage = "Nominal bayar kurang dari total tagihan")
            }
            return
        }

        val customerClean = s.customerName.trim().ifEmpty { "Pelanggan Umum" }
        if (customerClean.length > 100) {
            _posState.update { it.copy(errorMessage = "Nama pelanggan maksimal 100 karakter") }
            return
        }

        val request = CreateOrderRequest(
            customerName = customerClean,
            paymentMethod = s.paymentMethod,
            paymentAmount = payAmt,
            items = cartItems.map { OrderCartItemInput(menuId = it.key, quantity = it.value) }
        )

        viewModelScope.launch {
            _posState.update { it.copy(isSubmitting = true, errorMessage = null) }
            orderRepository.create(request)
                .onSuccess { createdOrder ->
                    val savedFile = fileStorageHelper.saveOrderReceipt(createdOrder).getOrNull()
                    _posState.update {
                        it.copy(
                            isSubmitting = false,
                            cart = emptyMap(),
                            customerName = "",
                            paymentAmount = "",
                            completedOrder = createdOrder,
                            savedReceiptFileName = savedFile?.name
                        )
                    }
                    loadPosCatalog()
                }
                .onFailure { err ->
                    _posState.update {
                        it.copy(isSubmitting = false, errorMessage = err.message ?: "Gagal memproses pesanan")
                    }
                }
        }
    }

    fun dismissCompletedOrder() {
        _posState.update { it.copy(completedOrder = null, savedReceiptFileName = null) }
    }

    fun fetchOrders(query: String = _historySearch.value) {
        viewModelScope.launch {
            _historyState.value = OrderHistoryUiState.Loading
            orderRepository.getAll(query)
                .onSuccess { res ->
                    _historyState.value = OrderHistoryUiState.Success(res.summary, res.data)
                }
                .onFailure { err ->
                    _historyState.value = OrderHistoryUiState.Error(
                        err.message ?: "Gagal memuat riwayat transaksi"
                    )
                }
        }
    }

    fun onHistorySearchChange(query: String) {
        _historySearch.value = query
        fetchOrders(query)
    }

    fun selectOrderDetail(order: OrderDto) {
        _selectedOrder.value = order
    }

    fun dismissOrderDetail() {
        _selectedOrder.value = null
    }

    fun updateOrderInfo(id: String, customerName: String, paymentMethod: String, paymentAmount: Double) {
        val cleanName = customerName.trim().ifEmpty { "Pelanggan Umum" }
        if (cleanName.length > 100) {
            _actionMessage.value = "Nama pelanggan maksimal 100 karakter"
            return
        }
        viewModelScope.launch {
            orderRepository.update(
                id,
                UpdateOrderRequest(
                    customerName = cleanName,
                    paymentMethod = paymentMethod,
                    paymentAmount = paymentAmount
                )
            ).onSuccess { updatedOrder ->
                val saved = fileStorageHelper.saveOrderReceipt(updatedOrder).getOrNull()
                _actionMessage.value = if (saved != null) {
                    "Nota diperbarui & struk lokal ${saved.name} disinkronkan"
                } else {
                    "Data nota transaksi berhasil diperbarui"
                }
                fetchOrders()
            }.onFailure { err ->
                _actionMessage.value = err.message ?: "Gagal memperbarui nota transaksi"
            }
        }
    }

    fun voidOrder(id: String) {
        viewModelScope.launch {
            orderRepository.delete(id)
                .onSuccess { msg ->
                    _actionMessage.value = msg.ifBlank { "Transaksi dibatalkan & stok bahan dipulihkan" }
                    fetchOrders()
                }
                .onFailure { err ->
                    if (err is ApiException && err.code == 403) {
                        _lockedPeriodMessage.value = err.message
                    } else {
                        _actionMessage.value = err.message ?: "Gagal membatalkan transaksi"
                    }
                }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearLockedPeriodMessage() {
        _lockedPeriodMessage.value = null
    }
}
