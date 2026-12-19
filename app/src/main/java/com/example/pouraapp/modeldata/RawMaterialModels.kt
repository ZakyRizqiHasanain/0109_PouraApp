package com.example.pouraapp.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RawMaterialDto(
    val id: String,
    val code: String,
    val name: String,
    val category: String,
    val unit: String,
    @SerialName("current_stock") val currentStock: Double,
    @SerialName("min_stock_alert") val minStockAlert: Double,
    @SerialName("unit_cost") val unitCost: Double,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("stock_status") val stockStatus: String = "Aman",
    @SerialName("total_valuation") val totalValuation: Double = 0.0,
    @SerialName("used_in_menus_count") val usedInMenusCount: Int = 0
)

@Serializable
data class UsedInMenuDto(
    val id: String,
    val code: String,
    val name: String,
    @SerialName("quantity_needed") val quantityNeeded: Double
)

@Serializable
data class RawMaterialDetailDto(
    val id: String,
    val code: String,
    val name: String,
    val category: String,
    val unit: String,
    @SerialName("current_stock") val currentStock: Double,
    @SerialName("min_stock_alert") val minStockAlert: Double,
    @SerialName("unit_cost") val unitCost: Double,
    @SerialName("updated_at") val updatedAt: String = "",
    @SerialName("stock_status") val stockStatus: String = "Aman",
    @SerialName("total_valuation") val totalValuation: Double = 0.0,
    @SerialName("used_in_menus_count") val usedInMenusCount: Int = 0,
    @SerialName("used_in_menus") val usedInMenus: List<UsedInMenuDto> = emptyList()
)

@Serializable
data class RawMaterialRequest(
    val code: String,
    val name: String,
    val category: String,
    val unit: String,
    @SerialName("current_stock") val currentStock: Double,
    @SerialName("min_stock_alert") val minStockAlert: Double,
    @SerialName("unit_cost") val unitCost: Double? = null,
    @SerialName("total_purchase_price") val totalPurchasePrice: Double? = null
)

@Serializable
data class RawMaterialListResponse(
    val message: String = "",
    val data: List<RawMaterialDto> = emptyList()
)

@Serializable
data class RawMaterialSingleResponse(
    val message: String = "",
    val data: RawMaterialDto
)

@Serializable
data class RawMaterialDetailResponse(
    val message: String = "",
    val data: RawMaterialDetailDto
)
